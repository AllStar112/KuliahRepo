const state = {
  user: null,
  tree: null,
  view: "materials",
  selectedCourseId: null,
  selectedTopicId: null,
  expandedCourses: new Set(),
  searchQuery: "",
  category: "",
  lbCourseId: null,
  lbTopicId: null,
  authMode: "login",
  creatingNewTopicInUpload: false,
};

const $ = (id) => document.getElementById(id);

function escapeHtml(str) {
  return String(str ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function formatBytes(bytes) {
  if (!bytes) return "0 B";
  const units = ["B", "KB", "MB", "GB"];
  let idx = 0;
  let val = bytes;
  while (val >= 1024 && idx < units.length - 1) {
    val /= 1024;
    idx++;
  }
  return `${val.toFixed(idx === 0 ? 0 : 1)} ${units[idx]}`;
}

function showToast(message) {
  const toast = $("toast");
  toast.textContent = message;
  toast.classList.remove("hidden");
  clearTimeout(showToast._timer);
  showToast._timer = setTimeout(() => toast.classList.add("hidden"), 2600);
}

async function api(url, options = {}) {
  const res = await fetch(url, options);
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data.error || "Permintaan gagal.");
  }
  return data;
}

function openModal(id) {
  $(id).classList.remove("hidden");
}

function closeModal(id) {
  $(id).classList.add("hidden");
}

// -----------------------------------------------------------------------------
// Auth UI
// -----------------------------------------------------------------------------
function renderAuth() {
  const area = $("authArea");
  const addCourseBtn = $("addCourseBtn");
  if (state.user) {
    area.innerHTML = `
      <span class="user-chip">${escapeHtml(state.user.name)}</span>
      <button id="logoutBtn" class="btn btn-ghost">Keluar</button>
    `;
    $("logoutBtn").addEventListener("click", handleLogout);
    addCourseBtn.classList.remove("hidden");
  } else {
    area.innerHTML = `<button id="openLoginBtn" class="btn btn-ghost">Masuk</button>`;
    $("openLoginBtn").addEventListener("click", () => openAuthModal("login"));
    addCourseBtn.classList.add("hidden");
  }
}

function openAuthModal(mode = "login") {
  state.authMode = mode;
  $("authError").classList.add("hidden");
  $("authForm").reset();
  document.querySelectorAll(".auth-tab").forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.authMode === mode);
  });
  const isReg = mode === "register";
  $("authModalTitle").textContent = isReg ? "Daftar Akun" : "Masuk Akun";
  $("authSubmitBtn").textContent = isReg ? "Daftar" : "Masuk";
  $("registerNameRow").classList.toggle("hidden", !isReg);
  $("authName").required = isReg;
  $("authDemoHint").classList.toggle("hidden", isReg);
  openModal("authModal");
}

async function handleAuthSubmit(e) {
  e.preventDefault();
  const errEl = $("authError");
  errEl.classList.add("hidden");
  const endpoint = state.authMode === "register" ? "/api/auth/register" : "/api/auth/login";
  const payload = {
    username: $("authUsername").value.trim(),
    password: $("authPassword").value,
  };
  if (state.authMode === "register") {
    payload.name = $("authName").value.trim();
  }
  try {
    const data = await api(endpoint, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
    state.user = data.user;
    closeModal("authModal");
    renderAuth();
    renderTree();
    await loadMaterials();
    showToast(state.authMode === "register" ? "Akun berhasil dibuat." : "Berhasil masuk.");
  } catch (err) {
    errEl.textContent = err.message;
    errEl.classList.remove("hidden");
  }
}

async function handleLogout() {
  await api("/api/auth/logout", { method: "POST" });
  state.user = null;
  renderAuth();
  renderTree();
  await loadMaterials();
  showToast("Berhasil keluar.");
}

// -----------------------------------------------------------------------------
// Tree: Informatika > Mata Kuliah > Topik
// -----------------------------------------------------------------------------
async function loadTree() {
  state.tree = await api("/api/tree");
  if (state.expandedCourses.size === 0 && state.tree.courses.length > 0) {
    state.tree.courses.forEach((c) => state.expandedCourses.add(c.id));
  }
  renderTree();
  syncLeaderboardFilters();
}

function renderTree() {
  const container = $("treeContainer");
  if (!state.tree) return;

  const isRootActive = state.selectedCourseId === null && state.selectedTopicId === null;
  let html = `
    <div class="tree-root ${isRootActive ? "active" : ""}" data-select-root="1">
      <span class="tree-label">${escapeHtml(state.tree.root)}</span>
      <span class="tree-badge">${state.tree.total_materials}</span>
    </div>
  `;

  for (const course of state.tree.courses) {
    const expanded = state.expandedCourses.has(course.id);
    const courseActive = state.selectedCourseId === course.id && state.selectedTopicId === null;

    html += `
      <div class="tree-course">
        <div class="tree-course-row ${courseActive ? "active" : ""}" data-course-id="${course.id}">
          <div class="tree-course-left">
            <span class="tree-caret" data-toggle-course="${course.id}">${expanded ? "&#9662;" : "&#9656;"}</span>
            <span class="tree-label" title="${escapeHtml(course.name)}">${escapeHtml(course.name)}</span>
          </div>
          <span class="tree-badge">${course.material_count}</span>
        </div>
    `;

    if (expanded) {
      html += `<div class="tree-topics">`;
      for (const topic of course.topics) {
        const topicActive = state.selectedTopicId === topic.id;
        html += `
          <div class="tree-topic ${topicActive ? "active" : ""}" data-topic-id="${topic.id}" data-parent-course="${course.id}">
            <span class="tree-label" title="${escapeHtml(topic.name)}">${escapeHtml(topic.name)}</span>
            <span class="tree-badge">${topic.material_count}</span>
          </div>
        `;
      }
      if (state.user) {
        html += `<div class="tree-add-topic" data-add-topic-course="${course.id}">+ Tambah topik</div>`;
      }
      html += `</div>`;
    }

    html += `</div>`;
  }

  container.innerHTML = html;
}

function handleTreeClick(e) {
  const toggleBtn = e.target.closest("[data-toggle-course]");
  if (toggleBtn) {
    const cid = Number(toggleBtn.dataset.toggleCourse);
    if (state.expandedCourses.has(cid)) {
      state.expandedCourses.delete(cid);
    } else {
      state.expandedCourses.add(cid);
    }
    renderTree();
    return;
  }

  const addTopicBtn = e.target.closest("[data-add-topic-course]");
  if (addTopicBtn) {
    openTopicModal(Number(addTopicBtn.dataset.addTopicCourse));
    return;
  }

  const rootEl = e.target.closest("[data-select-root]");
  if (rootEl) {
    selectNode(null, null);
    return;
  }

  const topicEl = e.target.closest("[data-topic-id]");
  if (topicEl) {
    selectNode(Number(topicEl.dataset.parentCourse), Number(topicEl.dataset.topicId));
    return;
  }

  const courseEl = e.target.closest("[data-course-id]");
  if (courseEl) {
    const cid = Number(courseEl.dataset.courseId);
    state.expandedCourses.add(cid);
    selectNode(cid, null);
  }
}

async function selectNode(courseId, topicId) {
  state.selectedCourseId = courseId;
  state.selectedTopicId = topicId;
  $("sidebar").classList.remove("open");

  if (state.view === "leaderboard") {
    state.lbCourseId = courseId;
    state.lbTopicId = topicId;
    syncLeaderboardFilters();
    renderTree();
    await loadLeaderboard();
  } else {
    renderTree();
    await loadMaterials();
  }
}

function updateBreadcrumb() {
  const parts = ["Informatika"];
  if (state.tree && state.selectedCourseId) {
    const course = state.tree.courses.find((c) => c.id === state.selectedCourseId);
    if (course) {
      parts.push(course.name);
      if (state.selectedTopicId) {
        const topic = course.topics.find((t) => t.id === state.selectedTopicId);
        if (topic) parts.push(topic.name);
      }
    }
  }
  $("breadcrumb").innerHTML = parts.map(escapeHtml).join(" &rsaquo; ");
}

// -----------------------------------------------------------------------------
// Materials
// -----------------------------------------------------------------------------
async function loadMaterials() {
  updateBreadcrumb();
  const params = new URLSearchParams();
  if (state.selectedCourseId) params.set("course_id", state.selectedCourseId);
  if (state.selectedTopicId) params.set("topic_id", state.selectedTopicId);
  if (state.searchQuery) params.set("q", state.searchQuery);
  if (state.category) params.set("category", state.category);

  const data = await api(`/api/materials?${params.toString()}`);
  const items = data.items || [];
  $("materialCount").textContent = `${items.length} materi`;
  renderMaterials(items);
}

function renderMaterials(items) {
  const list = $("materialsList");
  if (!items.length) {
    list.innerHTML = `<div class="empty-state">Belum ada materi pada filter ini.</div>`;
    return;
  }

  list.innerHTML = items
    .map((m) => {
      const canDelete = state.user && (state.user.id === m.user_id || state.user.role === "admin");
      return `
        <article class="material-card">
          <div class="material-top">
            <span class="material-path">${escapeHtml(m.course_name)} &rsaquo; ${escapeHtml(m.topic_name)}</span>
            <span class="category-badge">${escapeHtml(m.category)}</span>
          </div>
          <h3 class="material-title">${escapeHtml(m.title)}</h3>
          ${m.description ? `<p class="material-desc">${escapeHtml(m.description)}</p>` : `<p class="material-desc"></p>`}
          <div class="material-meta">
            <span>${escapeHtml(m.original_filename)} (${formatBytes(m.file_size)})</span>
            <span>&middot;</span>
            <span>${escapeHtml(m.uploader_name)}</span>
          </div>
          <div class="material-actions">
            <div class="action-group">
              <button class="btn btn-ghost btn-xs upvote-btn ${m.upvoted ? "upvoted" : ""}" data-upvote="${m.id}">
                &#9650; ${m.upvotes}
              </button>
              <a class="btn btn-primary btn-xs" href="/api/materials/${m.id}/download" data-download="${m.id}">
                Unduh (${m.downloads})
              </a>
            </div>
            ${canDelete ? `<button class="btn btn-danger btn-xs" data-delete="${m.id}">Hapus</button>` : ""}
          </div>
        </article>
      `;
    })
    .join("");
}

async function handleMaterialAction(e) {
  const upvoteBtn = e.target.closest("[data-upvote]");
  if (upvoteBtn) {
    if (!state.user) {
      openAuthModal("login");
      return;
    }
    try {
      await api(`/api/materials/${upvoteBtn.dataset.upvote}/upvote`, { method: "POST" });
      await loadMaterials();
    } catch (err) {
      showToast(err.message);
    }
    return;
  }

  const delBtn = e.target.closest("[data-delete]");
  if (delBtn) {
    if (!confirm("Hapus materi ini secara permanen?")) return;
    try {
      await api(`/api/materials/${delBtn.dataset.delete}`, { method: "DELETE" });
      await loadTree();
      await loadMaterials();
      showToast("Materi dihapus.");
    } catch (err) {
      showToast(err.message);
    }
    return;
  }

  const dlLink = e.target.closest("[data-download]");
  if (dlLink) {
    setTimeout(() => loadMaterials(), 500);
  }
}

// -----------------------------------------------------------------------------
// Upload Materi (mengikuti tree Informatika > Mata Kuliah > Topik)
// -----------------------------------------------------------------------------
function populateUploadCourses() {
  const courseSelect = $("uploadCourse");
  const courses = state.tree?.courses || [];
  courseSelect.innerHTML = courses
    .map((c) => `<option value="${c.id}">${escapeHtml(c.name)}</option>`)
    .join("");

  if (state.selectedCourseId && courses.some((c) => c.id === state.selectedCourseId)) {
    courseSelect.value = String(state.selectedCourseId);
  }
  populateUploadTopics();
}

function populateUploadTopics() {
  const courseId = Number($("uploadCourse").value);
  const course = state.tree?.courses.find((c) => c.id === courseId);
  const topics = course ? course.topics : [];
  const topicSelect = $("uploadTopic");

  if (topics.length === 0) {
    topicSelect.innerHTML = `<option value="">-- Belum ada topik, buat baru --</option>`;
    setUploadNewTopicMode(true);
    return;
  }

  topicSelect.innerHTML = topics
    .map((t) => `<option value="${t.id}">${escapeHtml(t.name)}</option>`)
    .join("");

  if (state.selectedTopicId && topics.some((t) => t.id === state.selectedTopicId)) {
    topicSelect.value = String(state.selectedTopicId);
  }
  setUploadNewTopicMode(false);
}

function setUploadNewTopicMode(enabled) {
  state.creatingNewTopicInUpload = enabled;
  $("uploadTopic").classList.toggle("hidden", enabled);
  $("uploadNewTopic").classList.toggle("hidden", !enabled);
  $("uploadNewTopic").required = enabled;
  $("uploadTopic").required = !enabled;
  $("toggleNewTopicBtn").textContent = enabled ? "Pilih topik yang ada" : "+ Topik baru";
  if (enabled) $("uploadNewTopic").focus();
}

function openUploadModal() {
  if (!state.user) {
    openAuthModal("login");
    return;
  }
  if (!state.tree || state.tree.courses.length === 0) {
    showToast("Tambahkan mata kuliah terlebih dahulu.");
    openCourseModal();
    return;
  }
  $("uploadForm").reset();
  $("uploadError").classList.add("hidden");
  populateUploadCourses();
  openModal("uploadModal");
}

async function handleUploadSubmit(e) {
  e.preventDefault();
  const errEl = $("uploadError");
  errEl.classList.add("hidden");
  const submitBtn = $("uploadSubmitBtn");
  submitBtn.disabled = true;

  try {
    const fd = new FormData();
    fd.append("course_id", $("uploadCourse").value);
    if (state.creatingNewTopicInUpload) {
      fd.append("new_topic_name", $("uploadNewTopic").value.trim());
    } else {
      fd.append("topic_id", $("uploadTopic").value);
    }
    fd.append("title", $("uploadTitle").value.trim());
    fd.append("category", $("uploadCategory").value);
    fd.append("description", $("uploadDesc").value.trim());
    const file = $("uploadFile").files[0];
    if (!file) throw new Error("Pilih file materi.");
    fd.append("file", file);

    const data = await api("/api/materials", { method: "POST", body: fd });
    closeModal("uploadModal");
    await loadTree();
    if (data.material) {
      state.selectedCourseId = data.material.course_id;
      state.selectedTopicId = data.material.topic_id;
      state.expandedCourses.add(data.material.course_id);
      renderTree();
    }
    if (state.view === "leaderboard") {
      await loadLeaderboard();
    } else {
      await loadMaterials();
    }
    showToast("Materi berhasil diunggah.");
  } catch (err) {
    errEl.textContent = err.message;
    errEl.classList.remove("hidden");
  } finally {
    submitBtn.disabled = false;
  }
}

// -----------------------------------------------------------------------------
// Course & Topic Creation
// -----------------------------------------------------------------------------
function openCourseModal() {
  if (!state.user) {
    openAuthModal("login");
    return;
  }
  $("courseForm").reset();
  $("courseError").classList.add("hidden");
  openModal("courseModal");
}

async function handleCourseSubmit(e) {
  e.preventDefault();
  const errEl = $("courseError");
  errEl.classList.add("hidden");
  try {
    const data = await api("/api/courses", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        code: $("courseCode").value.trim(),
        name: $("courseName").value.trim(),
      }),
    });
    closeModal("courseModal");
    state.expandedCourses.add(data.course.id);
    await loadTree();
    showToast("Mata kuliah ditambahkan.");
  } catch (err) {
    errEl.textContent = err.message;
    errEl.classList.remove("hidden");
  }
}

function openTopicModal(courseId) {
  if (!state.user) {
    openAuthModal("login");
    return;
  }
  $("topicForm").reset();
  $("topicError").classList.add("hidden");
  const select = $("topicCourseSelect");
  select.innerHTML = (state.tree?.courses || [])
    .map((c) => `<option value="${c.id}">${escapeHtml(c.name)}</option>`)
    .join("");
  if (courseId) select.value = String(courseId);
  openModal("topicModal");
}

async function handleTopicSubmit(e) {
  e.preventDefault();
  const errEl = $("topicError");
  errEl.classList.add("hidden");
  try {
    const courseId = Number($("topicCourseSelect").value);
    await api("/api/topics", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        course_id: courseId,
        name: $("topicNameInput").value.trim(),
      }),
    });
    closeModal("topicModal");
    state.expandedCourses.add(courseId);
    await loadTree();
    showToast("Topik ditambahkan.");
  } catch (err) {
    errEl.textContent = err.message;
    errEl.classList.remove("hidden");
  }
}

// -----------------------------------------------------------------------------
// Leaderboard (mengikuti tree Informatika > Mata Kuliah > Topik)
// -----------------------------------------------------------------------------
function syncLeaderboardFilters() {
  const courseSel = $("lbCourseFilter");
  const topicSel = $("lbTopicFilter");
  const courses = state.tree?.courses || [];

  courseSel.innerHTML =
    `<option value="">Semua Mata Kuliah</option>` +
    courses.map((c) => `<option value="${c.id}">${escapeHtml(c.name)}</option>`).join("");

  courseSel.value = state.lbCourseId ? String(state.lbCourseId) : "";

  const selectedCourse = courses.find((c) => c.id === state.lbCourseId);
  if (selectedCourse) {
    topicSel.disabled = false;
    topicSel.innerHTML =
      `<option value="">Semua Topik</option>` +
      selectedCourse.topics.map((t) => `<option value="${t.id}">${escapeHtml(t.name)}</option>`).join("");
    topicSel.value = state.lbTopicId ? String(state.lbTopicId) : "";
  } else {
    topicSel.disabled = true;
    topicSel.innerHTML = `<option value="">Semua Topik</option>`;
    state.lbTopicId = null;
  }

  const labels = ["Informatika"];
  if (selectedCourse) {
    labels.push(selectedCourse.name);
    const selectedTopic = selectedCourse.topics.find((t) => t.id === state.lbTopicId);
    if (selectedTopic) labels.push(selectedTopic.name);
  }
  $("lbScopeLabel").textContent = labels.join(" › ");
}

async function loadLeaderboard() {
  syncLeaderboardFilters();
  const params = new URLSearchParams();
  if (state.lbCourseId) params.set("course_id", state.lbCourseId);
  if (state.lbTopicId) params.set("topic_id", state.lbTopicId);

  const data = await api(`/api/leaderboard?${params.toString()}`);
  const tbody = $("leaderboardBody");
  const contributors = data.contributors || [];

  if (!contributors.length) {
    tbody.innerHTML = `<tr><td colspan="6" class="muted" style="text-align:center;padding:24px;">Belum ada kontribusi pada filter ini.</td></tr>`;
  } else {
    tbody.innerHTML = contributors
      .map((c) => {
        const rankClass = c.rank <= 3 ? `rank-${c.rank}` : "";
        return `
          <tr>
            <td><span class="rank-badge ${rankClass}">${c.rank}</span></td>
            <td>
              <strong>${escapeHtml(c.name)}</strong>
              <div class="muted">@${escapeHtml(c.username)}</div>
            </td>
            <td class="num">${c.uploads}</td>
            <td class="num">${c.upvotes}</td>
            <td class="num">${c.downloads}</td>
            <td class="num"><strong>${c.points}</strong></td>
          </tr>
        `;
      })
      .join("");
  }

  const topTopicsEl = $("topTopicsList");
  const topTopics = data.top_topics || [];
  if (!topTopics.length) {
    topTopicsEl.innerHTML = `<div class="muted">Belum ada topik dengan materi.</div>`;
  } else {
    topTopicsEl.innerHTML = topTopics
      .map(
        (t) => `
          <div class="topic-stat-item" data-jump-course="${t.course_id}" data-jump-topic="${t.topic_id}">
            <div>
              <strong>${escapeHtml(t.topic_name)}</strong>
              <div class="muted">${escapeHtml(t.course_name)}</div>
            </div>
            <span class="tree-badge">${t.material_count} materi</span>
          </div>
        `
      )
      .join("");
  }
}

// -----------------------------------------------------------------------------
// Navigation & Events
// -----------------------------------------------------------------------------
async function switchView(view) {
  state.view = view;
  document.querySelectorAll(".nav-tab").forEach((tab) => {
    tab.classList.toggle("active", tab.dataset.view === view);
  });
  $("materialsView").classList.toggle("hidden", view !== "materials");
  $("leaderboardView").classList.toggle("hidden", view !== "leaderboard");

  if (view === "leaderboard") {
    state.lbCourseId = state.selectedCourseId;
    state.lbTopicId = state.selectedTopicId;
    await loadLeaderboard();
  } else {
    await loadMaterials();
  }
}

function bindEvents() {
  $("brandHome").addEventListener("click", () => {
    state.selectedCourseId = null;
    state.selectedTopicId = null;
    state.searchQuery = "";
    $("searchInput").value = "";
    switchView("materials");
    renderTree();
  });

  $("sidebarToggle").addEventListener("click", () => {
    $("sidebar").classList.toggle("open");
  });

  document.querySelectorAll(".nav-tab").forEach((tab) => {
    tab.addEventListener("click", () => switchView(tab.dataset.view));
  });

  let searchTimer;
  $("searchInput").addEventListener("input", (e) => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(() => {
      state.searchQuery = e.target.value.trim();
      if (state.view !== "materials") switchView("materials");
      else loadMaterials();
    }, 200);
  });

  $("categoryFilter").addEventListener("change", (e) => {
    state.category = e.target.value;
    loadMaterials();
  });

  $("treeContainer").addEventListener("click", handleTreeClick);
  $("materialsList").addEventListener("click", handleMaterialAction);

  $("openUploadBtn").addEventListener("click", openUploadModal);
  $("uploadCourse").addEventListener("change", populateUploadTopics);
  $("toggleNewTopicBtn").addEventListener("click", () => {
    setUploadNewTopicMode(!state.creatingNewTopicInUpload);
  });
  $("uploadForm").addEventListener("submit", handleUploadSubmit);

  $("addCourseBtn").addEventListener("click", openCourseModal);
  $("courseForm").addEventListener("submit", handleCourseSubmit);
  $("topicForm").addEventListener("submit", handleTopicSubmit);

  document.querySelectorAll(".auth-tab").forEach((btn) => {
    btn.addEventListener("click", () => openAuthModal(btn.dataset.authMode));
  });
  $("authForm").addEventListener("submit", handleAuthSubmit);

  $("lbCourseFilter").addEventListener("change", (e) => {
    state.lbCourseId = e.target.value ? Number(e.target.value) : null;
    state.lbTopicId = null;
    loadLeaderboard();
  });

  $("lbTopicFilter").addEventListener("change", (e) => {
    state.lbTopicId = e.target.value ? Number(e.target.value) : null;
    loadLeaderboard();
  });

  $("topTopicsList").addEventListener("click", (e) => {
    const item = e.target.closest("[data-jump-topic]");
    if (!item) return;
    state.selectedCourseId = Number(item.dataset.jumpCourse);
    state.selectedTopicId = Number(item.dataset.jumpTopic);
    state.expandedCourses.add(state.selectedCourseId);
    renderTree();
    switchView("materials");
  });

  document.querySelectorAll("[data-close]").forEach((el) => {
    el.addEventListener("click", () => closeModal(el.dataset.close));
  });

  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") {
      ["uploadModal", "authModal", "courseModal", "topicModal"].forEach(closeModal);
    }
  });
}

async function init() {
  bindEvents();
  const me = await api("/api/me");
  state.user = me.user;
  renderAuth();
  await loadTree();
  await loadMaterials();
}

init().catch((err) => {
  console.error(err);
  showToast("Gagal memuat aplikasi.");
});
