const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => Array.from(document.querySelectorAll(selector));

const state = {
  currentStudentId: null
};

function toast(message) {
  const node = $("#toast");
  node.textContent = message;
  node.classList.add("show");
  clearTimeout(node.timer);
  node.timer = setTimeout(() => node.classList.remove("show"), 2800);
}

function pretty(value) {
  return JSON.stringify(value, null, 2);
}

function formParams(form) {
  const data = new FormData(form);
  return new URLSearchParams(data).toString();
}

async function api(path, options = {}) {
  const response = await fetch(path, {
    headers: { "Content-Type": "application/json" },
    ...options
  });
  const text = await response.text();
  const payload = text ? JSON.parse(text) : {};
  if (!response.ok) {
    throw new Error(payload.error || response.statusText);
  }
  return payload;
}

function bindTabs() {
  $$(".tab").forEach((button) => {
    button.addEventListener("click", () => {
      $$(".tab").forEach((tab) => tab.classList.remove("active"));
      $$(".panel").forEach((panel) => panel.classList.remove("active"));
      button.classList.add("active");
      $("#" + button.dataset.target).classList.add("active");
    });
  });
}

async function refreshSummary() {
  const data = await api("/api/summary");
  $("#db-name").textContent = data.database;
  const counts = data.counts || {};
  ["students", "courses", "scores", "orders", "logs"].forEach((name) => {
    $("#count-" + name).textContent = counts[name] ?? 0;
  });
  return data;
}

async function checkHealth() {
  try {
    const data = await api("/api/health");
    $("#db-status").textContent = data.ok ? "MongoDB 已连接" : "MongoDB 状态异常";
    await refreshSummary();
  } catch (error) {
    $("#db-status").textContent = "MongoDB 未连接";
    toast(error.message);
  }
}

async function seedData(event) {
  event.preventDefault();
  const output = $("#seed-output");
  output.textContent = "正在重建样例库...";
  try {
    const data = await api("/api/seed?" + formParams(event.currentTarget), { method: "POST" });
    output.textContent = pretty(data);
    await refreshSummary();
    await loadStudents();
    toast("样例数据已初始化");
  } catch (error) {
    output.textContent = error.message;
    toast(error.message);
  }
}

async function loadStudents(event) {
  if (event) {
    event.preventDefault();
  }
  const query = formParams($("#student-filter"));
  try {
    const data = await api("/api/students?" + query);
    renderStudents(data.items || []);
    $("#student-total").textContent = `${data.total ?? 0} 条，当前第 ${data.page} 页`;
  } catch (error) {
    toast(error.message);
  }
}

function renderStudents(items) {
  const body = $("#students-body");
  body.innerHTML = "";
  for (const item of items) {
    const row = document.createElement("tr");
    const id = item._id;
    row.innerHTML = `
      <td>${safe(id)}</td>
      <td>${safe(item.name)}</td>
      <td>${safe(item.major)}</td>
      <td>${safe(item.className)}</td>
      <td>${safe(item.contact?.city || "")}</td>
      <td>${safe(item.status)}</td>
      <td>${safe(item.points)}</td>
      <td><button type="button" data-id="${safeAttr(id)}">编辑</button></td>
    `;
    row.querySelector("button").addEventListener("click", () => loadStudent(id));
    body.appendChild(row);
  }
}

function safe(value) {
  return String(value ?? "").replace(/[&<>"']/g, (char) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    "\"": "&quot;",
    "'": "&#039;"
  })[char]);
}

function safeAttr(value) {
  return safe(value).replace(/`/g, "&#096;");
}

async function loadStudent(id) {
  try {
    const data = await api("/api/students/" + encodeURIComponent(id));
    fillStudentForm(data.item);
    toast("已载入 " + id);
  } catch (error) {
    toast(error.message);
  }
}

function fillStudentForm(item) {
  const form = $("#student-form");
  field(form, "id").value = item._id || "";
  field(form, "name").value = item.name || "";
  field(form, "age").value = item.age || 20;
  field(form, "major").value = item.major || "";
  field(form, "className").value = item.className || "";
  field(form, "phone").value = item.contact?.phone || "";
  field(form, "city").value = item.contact?.city || "";
  field(form, "tags").value = Array.isArray(item.tags) ? item.tags.join(",") : "";
  field(form, "status").value = item.status || "active";
  state.currentStudentId = item._id;
}

function field(form, name) {
  return form.elements[name];
}

function studentPayload() {
  const form = $("#student-form");
  return {
    id: field(form, "id").value.trim(),
    name: field(form, "name").value.trim(),
    age: Number(field(form, "age").value || 20),
    major: field(form, "major").value.trim(),
    className: field(form, "className").value.trim(),
    phone: field(form, "phone").value.trim(),
    city: field(form, "city").value.trim(),
    tags: field(form, "tags").value.split(",").map((tag) => tag.trim()).filter(Boolean),
    status: field(form, "status").value.trim() || "active"
  };
}

async function createStudent() {
  try {
    const payload = studentPayload();
    await api("/api/students", { method: "POST", body: JSON.stringify(payload) });
    state.currentStudentId = payload.id;
    toast("学生已新增");
    await loadStudents();
    await refreshSummary();
  } catch (error) {
    toast(error.message);
  }
}

async function updateStudent() {
  try {
    const payload = studentPayload();
    await api("/api/students/" + encodeURIComponent(payload.id), { method: "PUT", body: JSON.stringify(payload) });
    state.currentStudentId = payload.id;
    toast("学生已更新");
    await loadStudents();
  } catch (error) {
    toast(error.message);
  }
}

async function deleteStudent() {
  try {
    const form = $("#student-form");
    const id = field(form, "id").value.trim();
    await api("/api/students/" + encodeURIComponent(id), { method: "DELETE" });
    toast("学生已删除");
    await loadStudents();
    await refreshSummary();
  } catch (error) {
    toast(error.message);
  }
}

async function completePractice() {
  try {
    const form = $("#student-form");
    const id = field(form, "id").value.trim();
    await api("/api/students/" + encodeURIComponent(id) + "/practice", {
      method: "POST",
      body: JSON.stringify({ tag: "MongoDB实验", points: 5 })
    });
    toast("实验状态已更新");
    await loadStudent(id);
    await loadStudents();
  } catch (error) {
    toast(error.message);
  }
}

async function ensureIndexes() {
  try {
    const data = await api("/api/indexes/ensure", { method: "POST" });
    $("#index-output").textContent = pretty(data);
    toast("教学索引已创建");
  } catch (error) {
    $("#index-output").textContent = error.message;
  }
}

async function listIndexes() {
  const collection = $("#index-collection").value;
  try {
    const data = await api("/api/indexes/" + encodeURIComponent(collection));
    $("#index-output").textContent = pretty(data.items);
  } catch (error) {
    $("#index-output").textContent = error.message;
  }
}

async function dropIndex() {
  const collection = $("#index-collection").value;
  const name = $("#drop-index-name").value.trim();
  try {
    const data = await api(`/api/indexes/${encodeURIComponent(collection)}/${encodeURIComponent(name)}`, { method: "DELETE" });
    $("#index-output").textContent = pretty(data);
    await listIndexes();
    toast("索引已删除");
  } catch (error) {
    $("#index-output").textContent = error.message;
  }
}

async function hintIndex(explain = false) {
  const major = encodeURIComponent($("#hint-major").value.trim() || "大数据技术");
  const endpoint = explain ? "/api/indexes/explain?major=" : "/api/indexes/hint?major=";
  try {
    const data = await api(endpoint + major);
    $("#index-output").textContent = pretty(data.item || data.items);
  } catch (error) {
    $("#index-output").textContent = error.message;
  }
}

async function runReport(name) {
  const examBatch = encodeURIComponent($("#report-exam").value.trim() || "2026期末");
  const studentId = encodeURIComponent($("#report-student").value.trim() || "S2026001");
  let url = `/api/reports/${name}?examBatch=${examBatch}`;
  if (name === "top-students") {
    url += "&limit=20";
  }
  if (name === "transcript") {
    url += `&studentId=${studentId}`;
  }
  try {
    const data = await api(url);
    $("#report-output").textContent = pretty(data.items);
  } catch (error) {
    $("#report-output").textContent = error.message;
  }
}

async function runCommand(name) {
  let url = "/api/commands/" + name;
  if (name === "coll-stats") {
    url += "?collection=" + encodeURIComponent($("#command-collection").value);
  }
  if (name === "find-students") {
    url += "?major=" + encodeURIComponent($("#command-major").value.trim() || "大数据技术");
  }
  try {
    const data = await api(url);
    $("#command-output").textContent = pretty(data.item);
  } catch (error) {
    $("#command-output").textContent = error.message;
  }
}

function bindActions() {
  $("#refresh-summary").addEventListener("click", () => refreshSummary().catch((error) => toast(error.message)));
  $("#load-students").addEventListener("click", () => loadStudents());
  $("#seed-form").addEventListener("submit", seedData);
  $("#student-filter").addEventListener("submit", loadStudents);
  $("#create-student").addEventListener("click", createStudent);
  $("#update-student").addEventListener("click", updateStudent);
  $("#delete-student").addEventListener("click", deleteStudent);
  $("#practice-student").addEventListener("click", completePractice);
  $("#ensure-indexes").addEventListener("click", ensureIndexes);
  $("#list-indexes").addEventListener("click", listIndexes);
  $("#drop-index").addEventListener("click", dropIndex);
  $("#hint-index").addEventListener("click", () => hintIndex(false));
  $("#explain-index").addEventListener("click", () => hintIndex(true));
  $$("[data-report]").forEach((button) => button.addEventListener("click", () => runReport(button.dataset.report)));
  $$("[data-command]").forEach((button) => button.addEventListener("click", () => runCommand(button.dataset.command)));
}

bindTabs();
bindActions();
checkHealth();
