from __future__ import annotations
import json
import mimetypes
import os
import re
import sys
import uuid
from http import cookies
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import parse_qs, unquote, urlparse

sys.path.insert(0, str(Path(__file__).resolve().parent))
import db

BASE_DIR = Path(__file__).resolve().parent
WEB_DIR = BASE_DIR / "web"
UPLOAD_DIR = BASE_DIR / "uploads"
MAX_UPLOAD_BYTES = 25 * 1024 * 1024  # 25 MB
SESSION_COOKIE = "kuliahrepo_sid"


def parse_int(value: str | None) -> int | None:
    if value is None or value == "":
        return None
    try:
        return int(value)
    except ValueError:
        return None


def sanitize_filename(filename: str) -> str:
    name = os.path.basename(filename or "file")
    name = re.sub(r"[^A-Za-z0-9._\- ]+", "_", name).strip()
    return name[:140] if name else "file"


def parse_multipart(content_type: str, body: bytes) -> tuple[dict[str, str], dict[str, dict]]:
    """Parser multipart/form-data murni tanpa modul cgi (kompatibel Python 3.8 - 3.14+)."""
    match = re.search(r'boundary=(?:"([^"]+)"|([^;\s]+))', content_type or "")
    if not match:
        raise ValueError("Header multipart boundary tidak valid.")
    boundary = (match.group(1) or match.group(2)).encode("latin-1")
    delimiter = b"--" + boundary

    fields: dict[str, str] = {}
    files: dict[str, dict] = {}

    parts = body.split(delimiter)
    for part in parts[1:]:
        if part.startswith(b"--"):
            break
        if part.startswith(b"\r\n"):
            part = part[2:]
        if part.endswith(b"\r\n"):
            part = part[:-2]

        sep_idx = part.find(b"\r\n\r\n")
        if sep_idx == -1:
            continue
        raw_headers = part[:sep_idx].decode("utf-8", errors="replace")
        payload = part[sep_idx + 4 :]

        disp_match = re.search(r'Content-Disposition:[^\r\n]*', raw_headers, re.IGNORECASE)
        if not disp_match:
            continue
        disp = disp_match.group(0)
        name_match = re.search(r'name="([^"]+)"', disp)
        if not name_match:
            continue
        field_name = name_match.group(1)
        filename_match = re.search(r'filename="([^"]*)"', disp)

        if filename_match:
            files[field_name] = {
                "filename": sanitize_filename(filename_match.group(1)),
                "data": payload,
            }
        else:
            fields[field_name] = payload.decode("utf-8", errors="replace")

    return fields, files


class RepoHandler(BaseHTTPRequestHandler):
    server_version = "KuliahRepoInformatika/2.0"

    def log_message(self, format: str, *args) -> None:
        sys.stdout.write(f"[{self.log_date_time_string()}] {format % args}\n")
        sys.stdout.flush()

    def _send_json(self, status: int, payload: dict | list, extra_headers: list[tuple[str, str]] | None = None) -> None:
        raw = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(raw)))
        self.send_header("Cache-Control", "no-store")
        if extra_headers:
            for k, v in extra_headers:
                self.send_header(k, v)
        self.end_headers()
        self.wfile.write(raw)

    def _read_body(self, max_bytes: int = MAX_UPLOAD_BYTES) -> bytes:
        length = int(self.headers.get("Content-Length", "0") or "0")
        if length < 0:
            raise ValueError("Content-Length tidak valid.")
        if length > max_bytes:
            raise OverflowError(f"Ukuran data melebihi batas {max_bytes // (1024 * 1024)} MB.")
        return self.rfile.read(length) if length else b""

    def _read_json(self) -> dict:
        body = self._read_body(max_bytes=1024 * 1024)
        if not body:
            return {}
        try:
            data = json.loads(body.decode("utf-8"))
        except json.JSONDecodeError as exc:
            raise ValueError("Format JSON tidak valid.") from exc
        if not isinstance(data, dict):
            raise ValueError("Payload JSON harus berupa objek.")
        return data

    def _session_token(self) -> str | None:
        raw_cookie = self.headers.get("Cookie")
        if not raw_cookie:
            return None
        jar = cookies.SimpleCookie()
        try:
            jar.load(raw_cookie)
        except cookies.CookieError:
            return None
        morsel = jar.get(SESSION_COOKIE)
        return morsel.value if morsel else None

    def _current_user(self) -> dict | None:
        return db.get_user_by_session(self._session_token())

    def _require_user(self) -> dict | None:
        user = self._current_user()
        if not user:
            self._send_json(401, {"error": "Silakan masuk terlebih dahulu."})
            return None
        return user

    def _serve_static(self, rel_path: str) -> None:
        rel_path = rel_path.lstrip("/") or "index.html"
        target = (WEB_DIR / rel_path).resolve()
        if not str(target).startswith(str(WEB_DIR.resolve())) or not target.is_file():
            self._send_json(404, {"error": "Halaman tidak ditemukan."})
            return
        mime, _ = mimetypes.guess_type(str(target))
        content = target.read_bytes()
        self.send_response(200)
        self.send_header("Content-Type", f"{mime or 'application/octet-stream'}; charset=utf-8")
        self.send_header("Content-Length", str(len(content)))
        self.end_headers()
        self.wfile.write(content)

    # -------------------------------------------------------------------------
    # GET
    # -------------------------------------------------------------------------
    def do_GET(self) -> None:
        parsed = urlparse(self.path)
        path = unquote(parsed.path)
        qs = parse_qs(parsed.query)

        if path == "/api/me":
            self._send_json(200, {"user": self._current_user()})
            return

        if path == "/api/tree":
            self._send_json(200, db.get_tree())
            return

        if path == "/api/materials":
            user = self._current_user()
            items = db.list_materials(
                course_id=parse_int(qs.get("course_id", [None])[0]),
                topic_id=parse_int(qs.get("topic_id", [None])[0]),
                q=qs.get("q", [None])[0],
                category=qs.get("category", [None])[0],
                current_user_id=user["id"] if user else None,
            )
            self._send_json(200, {"items": items})
            return

        if path == "/api/leaderboard":
            data = db.get_leaderboard(
                course_id=parse_int(qs.get("course_id", [None])[0]),
                topic_id=parse_int(qs.get("topic_id", [None])[0]),
            )
            self._send_json(200, data)
            return

        dl_match = re.fullmatch(r"/api/materials/(\d+)/download", path)
        if dl_match:
            mat_id = int(dl_match.group(1))
            meta = db.get_material_file(mat_id, increment_download=True)
            if not meta:
                self._send_json(404, {"error": "Materi tidak ditemukan."})
                return
            file_path = UPLOAD_DIR / meta["stored_filename"]
            if not file_path.is_file():
                self._send_json(404, {"error": "File fisik tidak ditemukan di server."})
                return
            data = file_path.read_bytes()
            mime, _ = mimetypes.guess_type(meta["original_filename"])
            safe_name = sanitize_filename(meta["original_filename"])
            self.send_response(200)
            self.send_header("Content-Type", mime or "application/octet-stream")
            self.send_header("Content-Disposition", f'attachment; filename="{safe_name}"')
            self.send_header("Content-Length", str(len(data)))
            self.end_headers()
            self.wfile.write(data)
            return

        if path == "/" or path in ("/index.html", "/style.css", "/app.js"):
            self._serve_static("index.html" if path == "/" else path)
            return

        self._send_json(404, {"error": "Endpoint tidak ditemukan."})

    # -------------------------------------------------------------------------
    # POST
    # -------------------------------------------------------------------------
    def do_POST(self) -> None:
        parsed = urlparse(self.path)
        path = unquote(parsed.path)

        try:
            if path == "/api/auth/register":
                data = self._read_json()
                user = db.create_user(
                    data.get("username", ""),
                    data.get("name", ""),
                    data.get("password", ""),
                )
                token = db.create_session(user["id"])
                cookie_hdr = f"{SESSION_COOKIE}={token}; Path=/; HttpOnly; SameSite=Lax"
                self._send_json(201, {"user": user}, [("Set-Cookie", cookie_hdr)])
                return

            if path == "/api/auth/login":
                data = self._read_json()
                user = db.authenticate_user(data.get("username", ""), data.get("password", ""))
                if not user:
                    self._send_json(401, {"error": "Username atau password salah."})
                    return
                token = db.create_session(user["id"])
                cookie_hdr = f"{SESSION_COOKIE}={token}; Path=/; HttpOnly; SameSite=Lax"
                self._send_json(200, {"user": user}, [("Set-Cookie", cookie_hdr)])
                return

            if path == "/api/auth/logout":
                db.delete_session(self._session_token())
                cookie_hdr = f"{SESSION_COOKIE}=; Path=/; Max-Age=0; HttpOnly; SameSite=Lax"
                self._send_json(200, {"ok": True}, [("Set-Cookie", cookie_hdr)])
                return

            if path == "/api/courses":
                if not self._require_user():
                    return
                data = self._read_json()
                course = db.create_course(data.get("name", ""), data.get("code", ""))
                self._send_json(201, {"course": course})
                return

            if path == "/api/topics":
                if not self._require_user():
                    return
                data = self._read_json()
                course_id = parse_int(str(data.get("course_id", "")))
                if not course_id:
                    raise ValueError("Mata kuliah wajib dipilih.")
                topic = db.create_topic(course_id, data.get("name", ""))
                self._send_json(201, {"topic": topic})
                return

            if path == "/api/materials":
                user = self._require_user()
                if not user:
                    return
                raw_body = self._read_body(max_bytes=MAX_UPLOAD_BYTES)
                fields, files = parse_multipart(self.headers.get("Content-Type", ""), raw_body)

                course_id = parse_int(fields.get("course_id"))
                topic_id = parse_int(fields.get("topic_id"))
                new_topic_name = (fields.get("new_topic_name") or "").strip()

                if new_topic_name:
                    if not course_id:
                        raise ValueError("Pilih mata kuliah sebelum membuat topik baru.")
                    topic = db.get_or_create_topic(course_id, new_topic_name)
                    topic_id = topic["id"]

                if not topic_id:
                    raise ValueError("Topik wajib dipilih atau diisi.")

                upload = files.get("file")
                if not upload or not upload["data"]:
                    raise ValueError("File materi wajib dilampirkan.")

                orig_name = upload["filename"]
                ext = Path(orig_name).suffix.lower()[:12]
                stored_name = f"{uuid.uuid4().hex}{ext}"
                UPLOAD_DIR.mkdir(parents=True, exist_ok=True)
                (UPLOAD_DIR / stored_name).write_bytes(upload["data"])

                try:
                    material = db.create_material(
                        topic_id=topic_id,
                        user_id=user["id"],
                        title=fields.get("title", ""),
                        category=fields.get("category", "Catatan"),
                        description=fields.get("description", ""),
                        original_filename=orig_name,
                        stored_filename=stored_name,
                        file_size=len(upload["data"]),
                    )
                except Exception:
                    # Hapus file jika insert DB gagal
                    try:
                        os.remove(UPLOAD_DIR / stored_name)
                    except OSError:
                        pass
                    raise

                self._send_json(201, {"material": material})
                return

            upvote_match = re.fullmatch(r"/api/materials/(\d+)/upvote", path)
            if upvote_match:
                user = self._require_user()
                if not user:
                    return
                res = db.toggle_upvote(int(upvote_match.group(1)), user["id"])
                if not res:
                    self._send_json(404, {"error": "Materi tidak ditemukan."})
                    return
                self._send_json(200, res)
                return

            self._send_json(404, {"error": "Endpoint tidak ditemukan."})
        except OverflowError as exc:
            self._send_json(413, {"error": str(exc)})
        except ValueError as exc:
            self._send_json(400, {"error": str(exc)})
        except Exception as exc:
            self._send_json(500, {"error": f"Terjadi kesalahan server: {exc}"})

    # -------------------------------------------------------------------------
    # DELETE
    # -------------------------------------------------------------------------
    def do_DELETE(self) -> None:
        parsed = urlparse(self.path)
        path = unquote(parsed.path)

        del_match = re.fullmatch(r"/api/materials/(\d+)", path)
        if del_match:
            user = self._require_user()
            if not user:
                return
            ok, msg = db.delete_material(int(del_match.group(1)), user)
            if not ok:
                status = 404 if "tidak ditemukan" in msg else 403
                self._send_json(status, {"error": msg})
                return
            self._send_json(200, {"ok": True, "message": msg})
            return

        self._send_json(404, {"error": "Endpoint tidak ditemukan."})


def run_server(host: str = "0.0.0.0", port: int = 8080) -> None:
    db.init_db()
    server = ThreadingHTTPServer((host, port), RepoHandler)
    print("====================================================")
    print("  KuliahRepo Informatika")
    print(f"  Berjalan di: http://localhost:{port}")
    print("  Tekan Ctrl+C untuk berhenti")
    print("====================================================")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("\nServer dihentikan.")
    finally:
        server.server_close()


if __name__ == "__main__":
    port = int(os.environ.get("PORT", sys.argv[1] if len(sys.argv) > 1 else "8080"))
    run_server(port=port)
