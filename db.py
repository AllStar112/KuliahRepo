from __future__ import annotations
import hashlib
import os
import secrets
import sqlite3
from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent
DATA_DIR = BASE_DIR / "data"
UPLOAD_DIR = BASE_DIR / "uploads"
DB_PATH = DATA_DIR / "kuliahrepo.db"


def get_conn() -> sqlite3.Connection:
    DATA_DIR.mkdir(parents=True, exist_ok=True)
    UPLOAD_DIR.mkdir(parents=True, exist_ok=True)
    conn = sqlite3.connect(str(DB_PATH), timeout=15)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON")
    conn.execute("PRAGMA journal_mode = WAL")
    return conn


def hash_password(password: str, salt: str | None = None) -> str:
    if salt is None:
        salt = secrets.token_hex(16)
    dk = hashlib.pbkdf2_hmac("sha256", password.encode("utf-8"), salt.encode("utf-8"), 120_000)
    return f"{salt}${dk.hex()}"


def verify_password(password: str, stored: str) -> bool:
    try:
        salt, digest = stored.split("$", 1)
    except ValueError:
        return False
    return secrets.compare_digest(hash_password(password, salt), stored)


def init_db() -> None:
    with get_conn() as conn:
        conn.executescript(
            """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE COLLATE NOCASE,
                name TEXT NOT NULL,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL DEFAULT 'mahasiswa',
                created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))
            );

            CREATE TABLE IF NOT EXISTS sessions (
                token TEXT PRIMARY KEY,
                user_id INTEGER NOT NULL,
                created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            );

            CREATE TABLE IF NOT EXISTS courses (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                code TEXT NOT NULL DEFAULT '',
                name TEXT NOT NULL UNIQUE COLLATE NOCASE,
                created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))
            );

            CREATE TABLE IF NOT EXISTS topics (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                course_id INTEGER NOT NULL,
                name TEXT NOT NULL COLLATE NOCASE,
                created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                UNIQUE (course_id, name),
                FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
            );

            CREATE TABLE IF NOT EXISTS materials (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                topic_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                category TEXT NOT NULL DEFAULT 'Catatan',
                description TEXT NOT NULL DEFAULT '',
                original_filename TEXT NOT NULL,
                stored_filename TEXT NOT NULL,
                file_size INTEGER NOT NULL DEFAULT 0,
                downloads INTEGER NOT NULL DEFAULT 0,
                created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            );

            CREATE TABLE IF NOT EXISTS upvotes (
                material_id INTEGER NOT NULL,
                user_id INTEGER NOT NULL,
                created_at TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
                PRIMARY KEY (material_id, user_id),
                FOREIGN KEY (material_id) REFERENCES materials(id) ON DELETE CASCADE,
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
            );

            CREATE INDEX IF NOT EXISTS idx_topics_course ON topics(course_id);
            CREATE INDEX IF NOT EXISTS idx_materials_topic ON materials(topic_id);
            CREATE INDEX IF NOT EXISTS idx_materials_user ON materials(user_id);
            """
        )

        # Seed data awal jika database masih kosong
        course_count = conn.execute("SELECT COUNT(*) FROM courses").fetchone()[0]
        if course_count == 0:
            _seed_data(conn)


def _seed_data(conn: sqlite3.Connection) -> None:
    users = [
        ("admin", "Admin Informatika", hash_password("admin123"), "admin"),
        ("budi", "Budi Santoso", hash_password("budi123"), "mahasiswa"),
        ("siti", "Siti Rahma", hash_password("siti123"), "mahasiswa"),
        ("dimas", "Dimas Pratama", hash_password("dimas123"), "mahasiswa"),
    ]
    conn.executemany(
        "INSERT OR IGNORE INTO users (username, name, password_hash, role) VALUES (?, ?, ?, ?)",
        users,
    )
    user_map = {
        row["username"]: row["id"]
        for row in conn.execute("SELECT id, username FROM users").fetchall()
    }

    tree_seed = [
        ("IF201", "Jaringan Komputer", ["Virtual LAN", "Subnetting IPv4", "Routing OSPF"]),
        ("IF102", "Algoritma & Struktur Data", ["Binary Search Tree", "Graph & Dijkstra", "Dynamic Programming"]),
        ("IF204", "Basis Data", ["Normalisasi Database", "SQL Join & Indexing", "Transaksi & ACID"]),
        ("IF205", "Sistem Operasi", ["Penjadwalan CPU", "Deadlock & Sinkronisasi"]),
        ("IF301", "Pemrograman Web", ["REST API & HTTP", "Autentikasi Berbasis Session"]),
    ]

    topic_map: dict[tuple[str, str], int] = {}
    for code, course_name, topics in tree_seed:
        cur = conn.execute("INSERT INTO courses (code, name) VALUES (?, ?)", (code, course_name))
        course_id = cur.lastrowid
        for topic_name in topics:
            t_cur = conn.execute(
                "INSERT INTO topics (course_id, name) VALUES (?, ?)", (course_id, topic_name)
            )
            topic_map[(course_name, topic_name)] = t_cur.lastrowid

    sample_files = [
        (
            "Jaringan Komputer",
            "Virtual LAN",
            "budi",
            "Konsep & Konfigurasi Virtual LAN (IEEE 802.1Q)",
            "Catatan",
            "Ringkasan segmentasi broadcast domain, trunking 802.1Q, dan contoh konfigurasi switch Cisco.",
            "ringkasan-vlan-8021q.md",
            "# Virtual LAN (VLAN) - IEEE 802.1Q\n\n"
            "## Konsep Utama\n"
            "- Memecah satu switch fisik menjadi beberapa broadcast domain logis.\n"
            "- Access Port: membawa trafik satu VLAN ke end-device.\n"
            "- Trunk Port: membawa trafik banyak VLAN antar switch dengan tagging 802.1Q.\n\n"
            "## Contoh Konfigurasi Switch\n"
            "```\nvlan 10\n name LAB_IF\ninterface fa0/1\n switchport mode access\n switchport access vlan 10\n```\n",
            14,
            ["admin", "siti", "dimas"],
        ),
        (
            "Jaringan Komputer",
            "Subnetting IPv4",
            "siti",
            "Cheatsheet Cepat Subnetting CIDR /24 sampai /30",
            "Modul / Latihan",
            "Tabel blok subnet, broadcast address, jumlah host valid, dan 5 soal latihan VLSM.",
            "cheatsheet-subnetting-ipv4.md",
            "# Cheatsheet Subnetting IPv4\n\n"
            "| Prefix | Subnet Mask | Total IP | Host Valid |\n"
            "|--------|-------------|----------|------------|\n"
            "| /24 | 255.255.255.0 | 256 | 254 |\n"
            "| /25 | 255.255.255.128 | 128 | 126 |\n"
            "| /26 | 255.255.255.192 | 64 | 62 |\n"
            "| /27 | 255.255.255.224 | 32 | 30 |\n"
            "| /28 | 255.255.255.240 | 16 | 14 |\n",
            9,
            ["budi", "dimas"],
        ),
        (
            "Algoritma & Struktur Data",
            "Graph & Dijkstra",
            "budi",
            "Implementasi Algoritma Dijkstra dengan Priority Queue",
            "Kode / Lab",
            "Contoh implementasi shortest path berbobot non-negatif beserta analisis kompleksitas O((V+E) log V).",
            "dijkstra-priority-queue.py",
            "import heapq\n\n"
            "def dijkstra(graph, start):\n"
            "    dist = {node: float('inf') for node in graph}\n"
            "    dist[start] = 0\n"
            "    pq = [(0, start)]\n"
            "    while pq:\n"
            "        cur_d, u = heapq.heappop(pq)\n"
            "        if cur_d > dist[u]:\n"
            "            continue\n"
            "        for v, w in graph[u]:\n"
            "            if cur_d + w < dist[v]:\n"
            "                dist[v] = cur_d + w\n"
            "                heapq.heappush(pq, (dist[v], v))\n"
            "    return dist\n",
            11,
            ["siti", "admin"],
        ),
        (
            "Basis Data",
            "Normalisasi Database",
            "dimas",
            "Panduan Normalisasi 1NF, 2NF, 3NF hingga BCNF",
            "Slide",
            "Langkah menghilangkan anomali insert, update, dan delete dengan studi kasus sistem KRS.",
            "panduan-normalisasi-1nf-bcnf.md",
            "# Normalisasi Database\n\n"
            "1. **1NF**: Setiap atribut bernilai atomik (tidak ada multi-value).\n"
            "2. **2NF**: Memenuhi 1NF dan tidak ada partial dependency pada composite key.\n"
            "3. **3NF**: Memenuhi 2NF dan tidak ada transitive dependency antar atribut non-key.\n"
            "4. **BCNF**: Setiap determinan adalah candidate key.\n",
            7,
            ["budi"],
        ),
        (
            "Sistem Operasi",
            "Deadlock & Sinkronisasi",
            "siti",
            "4 Kondisi Coffman & Algoritma Banker",
            "Catatan",
            "Penjelasan mutual exclusion, hold and wait, no preemption, circular wait, dan pencegahan deadlock.",
            "deadlock-coffman-banker.md",
            "# Deadlock & Sinkronisasi\n\n"
            "## 4 Syarat Deadlock (Coffman)\n"
            "1. Mutual Exclusion\n"
            "2. Hold and Wait\n"
            "3. No Preemption\n"
            "4. Circular Wait\n",
            6,
            ["admin"],
        ),
    ]

    for (
        course_name,
        topic_name,
        username,
        title,
        category,
        desc,
        orig_name,
        content,
        downloads,
        upvoters,
    ) in sample_files:
        stored_name = f"seed_{orig_name}"
        file_path = UPLOAD_DIR / stored_name
        data_bytes = content.encode("utf-8")
        file_path.write_bytes(data_bytes)

        cur = conn.execute(
            """
            INSERT INTO materials
                (topic_id, user_id, title, category, description, original_filename, stored_filename, file_size, downloads)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            (
                topic_map[(course_name, topic_name)],
                user_map[username],
                title,
                category,
                desc,
                orig_name,
                stored_name,
                len(data_bytes),
                downloads,
            ),
        )
        mat_id = cur.lastrowid
        for upvoter in upvoters:
            if upvoter in user_map:
                conn.execute(
                    "INSERT OR IGNORE INTO upvotes (material_id, user_id) VALUES (?, ?)",
                    (mat_id, user_map[upvoter]),
                )


# -----------------------------------------------------------------------------
# Auth & Session Helpers
# -----------------------------------------------------------------------------
def create_user(username: str, name: str, password: str) -> dict:
    username = username.strip().lower()
    name = name.strip()
    if len(username) < 3 or len(username) > 32:
        raise ValueError("Username harus 3–32 karakter.")
    if not all(c.isalnum() or c in "._-" for c in username):
        raise ValueError("Username hanya boleh huruf, angka, titik, underscore, atau strip.")
    if len(name) < 2 or len(name) > 80:
        raise ValueError("Nama lengkap harus 2–80 karakter.")
    if len(password) < 6:
        raise ValueError("Password minimal 6 karakter.")

    with get_conn() as conn:
        exists = conn.execute("SELECT 1 FROM users WHERE username = ?", (username,)).fetchone()
        if exists:
            raise ValueError("Username sudah terdaftar.")
        cur = conn.execute(
            "INSERT INTO users (username, name, password_hash, role) VALUES (?, ?, ?, 'mahasiswa')",
            (username, name, hash_password(password)),
        )
        row = conn.execute(
            "SELECT id, username, name, role FROM users WHERE id = ?", (cur.lastrowid,)
        ).fetchone()
        return dict(row)


def authenticate_user(username: str, password: str) -> dict | None:
    with get_conn() as conn:
        row = conn.execute(
            "SELECT id, username, name, role, password_hash FROM users WHERE username = ?",
            (username.strip().lower(),),
        ).fetchone()
        if not row or not verify_password(password, row["password_hash"]):
            return None
        return {
            "id": row["id"],
            "username": row["username"],
            "name": row["name"],
            "role": row["role"],
        }


def create_session(user_id: int) -> str:
    token = secrets.token_urlsafe(32)
    with get_conn() as conn:
        conn.execute("INSERT INTO sessions (token, user_id) VALUES (?, ?)", (token, user_id))
    return token


def get_user_by_session(token: str | None) -> dict | None:
    if not token:
        return None
    with get_conn() as conn:
        row = conn.execute(
            """
            SELECT u.id, u.username, u.name, u.role
            FROM sessions s
            JOIN users u ON u.id = s.user_id
            WHERE s.token = ?
            """,
            (token,),
        ).fetchone()
        return dict(row) if row else None


def delete_session(token: str | None) -> None:
    if not token:
        return
    with get_conn() as conn:
        conn.execute("DELETE FROM sessions WHERE token = ?", (token,))


# -----------------------------------------------------------------------------
# Tree: Informatika > Mata Kuliah > Topik
# -----------------------------------------------------------------------------
def get_tree() -> dict:
    with get_conn() as conn:
        courses = conn.execute(
            "SELECT id, code, name FROM courses ORDER BY name ASC"
        ).fetchall()
        topics = conn.execute(
            """
            SELECT t.id, t.course_id, t.name, COUNT(m.id) AS material_count
            FROM topics t
            LEFT JOIN materials m ON m.topic_id = t.id
            GROUP BY t.id
            ORDER BY t.name ASC
            """
        ).fetchall()

    topics_by_course: dict[int, list[dict]] = {}
    for t in topics:
        topics_by_course.setdefault(t["course_id"], []).append(
            {
                "id": t["id"],
                "course_id": t["course_id"],
                "name": t["name"],
                "material_count": t["material_count"],
            }
        )

    course_list = []
    total_materials = 0
    for c in courses:
        c_topics = topics_by_course.get(c["id"], [])
        c_count = sum(t["material_count"] for t in c_topics)
        total_materials += c_count
        course_list.append(
            {
                "id": c["id"],
                "code": c["code"],
                "name": c["name"],
                "material_count": c_count,
                "topics": c_topics,
            }
        )

    return {
        "root": "Informatika",
        "total_materials": total_materials,
        "total_courses": len(course_list),
        "total_topics": len(topics),
        "courses": course_list,
    }


def create_course(name: str, code: str = "") -> dict:
    name = " ".join(name.strip().split())
    code = code.strip().upper()[:20]
    if len(name) < 2 or len(name) > 100:
        raise ValueError("Nama mata kuliah harus 2–100 karakter.")
    with get_conn() as conn:
        exists = conn.execute("SELECT 1 FROM courses WHERE name = ?", (name,)).fetchone()
        if exists:
            raise ValueError("Mata kuliah sudah ada.")
        cur = conn.execute("INSERT INTO courses (code, name) VALUES (?, ?)", (code, name))
        row = conn.execute(
            "SELECT id, code, name FROM courses WHERE id = ?", (cur.lastrowid,)
        ).fetchone()
        return dict(row)


def get_or_create_topic(course_id: int, name: str) -> dict:
    name = " ".join(name.strip().split())
    if len(name) < 2 or len(name) > 120:
        raise ValueError("Nama topik harus 2–120 karakter.")
    with get_conn() as conn:
        course = conn.execute("SELECT id FROM courses WHERE id = ?", (course_id,)).fetchone()
        if not course:
            raise ValueError("Mata kuliah tidak ditemukan.")
        existing = conn.execute(
            "SELECT id, course_id, name FROM topics WHERE course_id = ? AND name = ?",
            (course_id, name),
        ).fetchone()
        if existing:
            return dict(existing)
        cur = conn.execute(
            "INSERT INTO topics (course_id, name) VALUES (?, ?)", (course_id, name)
        )
        row = conn.execute(
            "SELECT id, course_id, name FROM topics WHERE id = ?", (cur.lastrowid,)
        ).fetchone()
        return dict(row)


def create_topic(course_id: int, name: str) -> dict:
    name = " ".join(name.strip().split())
    if len(name) < 2 or len(name) > 120:
        raise ValueError("Nama topik harus 2–120 karakter.")
    with get_conn() as conn:
        course = conn.execute("SELECT id FROM courses WHERE id = ?", (course_id,)).fetchone()
        if not course:
            raise ValueError("Mata kuliah tidak ditemukan.")
        existing = conn.execute(
            "SELECT 1 FROM topics WHERE course_id = ? AND name = ?", (course_id, name)
        ).fetchone()
        if existing:
            raise ValueError("Topik sudah ada di mata kuliah ini.")
        cur = conn.execute(
            "INSERT INTO topics (course_id, name) VALUES (?, ?)", (course_id, name)
        )
        row = conn.execute(
            "SELECT id, course_id, name FROM topics WHERE id = ?", (cur.lastrowid,)
        ).fetchone()
        return dict(row)


# -----------------------------------------------------------------------------
# Materials
# -----------------------------------------------------------------------------
def list_materials(
    course_id: int | None = None,
    topic_id: int | None = None,
    q: str | None = None,
    category: str | None = None,
    current_user_id: int | None = None,
) -> list[dict]:
    conditions = []
    params: list = []

    if course_id is not None:
        conditions.append("c.id = ?")
        params.append(course_id)
    if topic_id is not None:
        conditions.append("t.id = ?")
        params.append(topic_id)
    if category:
        conditions.append("m.category = ?")
        params.append(category)
    if q:
        like = f"%{q.strip()}%"
        conditions.append(
            "(m.title LIKE ? OR m.description LIKE ? OR t.name LIKE ? OR c.name LIKE ? OR u.name LIKE ?)"
        )
        params.extend([like, like, like, like, like])

    where_sql = f"WHERE {' AND '.join(conditions)}" if conditions else ""
    uid = current_user_id or -1

    sql = f"""
        SELECT
            m.id,
            m.title,
            m.category,
            m.description,
            m.original_filename,
            m.file_size,
            m.downloads,
            m.created_at,
            m.user_id,
            u.username AS uploader_username,
            u.name AS uploader_name,
            t.id AS topic_id,
            t.name AS topic_name,
            c.id AS course_id,
            c.code AS course_code,
            c.name AS course_name,
            (SELECT COUNT(*) FROM upvotes uv WHERE uv.material_id = m.id) AS upvotes,
            EXISTS(SELECT 1 FROM upvotes uv WHERE uv.material_id = m.id AND uv.user_id = ?) AS upvoted
        FROM materials m
        JOIN topics t ON t.id = m.topic_id
        JOIN courses c ON c.id = t.course_id
        JOIN users u ON u.id = m.user_id
        {where_sql}
        ORDER BY m.created_at DESC, m.id DESC
    """
    with get_conn() as conn:
        rows = conn.execute(sql, [uid, *params]).fetchall()
        result = []
        for r in rows:
            item = dict(r)
            item["upvoted"] = bool(item["upvoted"])
            result.append(item)
        return result


def create_material(
    topic_id: int,
    user_id: int,
    title: str,
    category: str,
    description: str,
    original_filename: str,
    stored_filename: str,
    file_size: int,
) -> dict:
    title = title.strip()
    description = description.strip()
    if len(title) < 3 or len(title) > 160:
        raise ValueError("Judul materi harus 3–160 karakter.")
    valid_categories = {"Slide", "Catatan", "Modul / Latihan", "Kode / Lab", "Referensi"}
    if category not in valid_categories:
        category = "Catatan"

    with get_conn() as conn:
        topic = conn.execute("SELECT id FROM topics WHERE id = ?", (topic_id,)).fetchone()
        if not topic:
            raise ValueError("Topik tidak ditemukan.")
        cur = conn.execute(
            """
            INSERT INTO materials
                (topic_id, user_id, title, category, description, original_filename, stored_filename, file_size)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """,
            (topic_id, user_id, title, category, description, original_filename, stored_filename, file_size),
        )
        new_id = cur.lastrowid

    items = list_materials(current_user_id=user_id)
    for item in items:
        if item["id"] == new_id:
            return item
    return {"id": new_id}


def get_material_file(material_id: int, increment_download: bool = False) -> dict | None:
    with get_conn() as conn:
        row = conn.execute(
            "SELECT id, original_filename, stored_filename, user_id FROM materials WHERE id = ?",
            (material_id,),
        ).fetchone()
        if not row:
            return None
        if increment_download:
            conn.execute("UPDATE materials SET downloads = downloads + 1 WHERE id = ?", (material_id,))
        return dict(row)


def toggle_upvote(material_id: int, user_id: int) -> dict | None:
    with get_conn() as conn:
        exists = conn.execute("SELECT 1 FROM materials WHERE id = ?", (material_id,)).fetchone()
        if not exists:
            return None
        voted = conn.execute(
            "SELECT 1 FROM upvotes WHERE material_id = ? AND user_id = ?",
            (material_id, user_id),
        ).fetchone()
        if voted:
            conn.execute(
                "DELETE FROM upvotes WHERE material_id = ? AND user_id = ?",
                (material_id, user_id),
            )
            upvoted = False
        else:
            conn.execute(
                "INSERT INTO upvotes (material_id, user_id) VALUES (?, ?)",
                (material_id, user_id),
            )
            upvoted = True
        count = conn.execute(
            "SELECT COUNT(*) FROM upvotes WHERE material_id = ?", (material_id,)
        ).fetchone()[0]
        return {"material_id": material_id, "upvoted": upvoted, "upvotes": count}


def delete_material(material_id: int, user: dict) -> tuple[bool, str]:
    with get_conn() as conn:
        row = conn.execute(
            "SELECT id, user_id, stored_filename FROM materials WHERE id = ?", (material_id,)
        ).fetchone()
        if not row:
            return False, "Materi tidak ditemukan."
        if row["user_id"] != user["id"] and user.get("role") != "admin":
            return False, "Anda tidak memiliki izin untuk menghapus materi ini."
        stored_filename = row["stored_filename"]
        conn.execute("DELETE FROM materials WHERE id = ?", (material_id,))

    file_path = UPLOAD_DIR / stored_filename
    if file_path.is_file():
        try:
            os.remove(file_path)
        except OSError:
            pass
    return True, "Materi berhasil dihapus."


# -----------------------------------------------------------------------------
# Leaderboard (mengikuti tree Informatika > Mata Kuliah > Topik)
# -----------------------------------------------------------------------------
def get_leaderboard(course_id: int | None = None, topic_id: int | None = None) -> dict:
    conditions = []
    params: list = []
    if course_id is not None:
        conditions.append("c.id = ?")
        params.append(course_id)
    if topic_id is not None:
        conditions.append("t.id = ?")
        params.append(topic_id)

    where_sql = f"WHERE {' AND '.join(conditions)}" if conditions else ""

    with get_conn() as conn:
        contributors = conn.execute(
            f"""
            SELECT
                u.id,
                u.username,
                u.name,
                COUNT(DISTINCT m.id) AS uploads,
                COALESCE(SUM(m.downloads), 0) AS downloads,
                COALESCE(SUM(uv_counts.cnt), 0) AS upvotes,
                (COUNT(DISTINCT m.id) * 10
                 + COALESCE(SUM(uv_counts.cnt), 0) * 2
                 + COALESCE(SUM(m.downloads), 0)) AS points
            FROM materials m
            JOIN users u ON u.id = m.user_id
            JOIN topics t ON t.id = m.topic_id
            JOIN courses c ON c.id = t.course_id
            LEFT JOIN (
                SELECT material_id, COUNT(*) AS cnt
                FROM upvotes
                GROUP BY material_id
            ) uv_counts ON uv_counts.material_id = m.id
            {where_sql}
            GROUP BY u.id
            ORDER BY points DESC, uploads DESC, downloads DESC, u.name ASC
            """,
            params,
        ).fetchall()

        topic_stats = conn.execute(
            f"""
            SELECT
                c.id AS course_id,
                c.name AS course_name,
                t.id AS topic_id,
                t.name AS topic_name,
                COUNT(m.id) AS material_count,
                COALESCE(SUM(m.downloads), 0) AS total_downloads
            FROM topics t
            JOIN courses c ON c.id = t.course_id
            LEFT JOIN materials m ON m.topic_id = t.id
            {where_sql}
            GROUP BY t.id
            HAVING COUNT(m.id) > 0
            ORDER BY material_count DESC, total_downloads DESC, t.name ASC
            LIMIT 10
            """,
            params,
        ).fetchall()

    ranked = []
    for idx, row in enumerate(contributors, start=1):
        entry = dict(row)
        entry["rank"] = idx
        ranked.append(entry)

    return {
        "scope": {
            "root": "Informatika",
            "course_id": course_id,
            "topic_id": topic_id,
        },
        "contributors": ranked,
        "top_topics": [dict(r) for r in topic_stats],
    }
