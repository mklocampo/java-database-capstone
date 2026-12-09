// util.js
function setRole(role) {
  localStorage.setItem("userRole", role);
}

function getRole() {
  return localStorage.getItem("userRole");
}

function clearRole() {
  localStorage.removeItem("userRole");
}

function showLoading(message = "Loading...", containerId = "content") {
  const container = document.getElementById(containerId);
  if (container) {
    container.innerHTML = `
      <div class="loading-container">
        <div class="spinner"></div>
        <p>${message}</p>
      </div>
    `;
  }
}

function setupViewToggle(containerId = "content") {
  const contentDiv = document.getElementById(containerId);
  const cardBtn = document.getElementById("cardViewBtn");
  const tableBtn = document.getElementById("tableViewBtn");
  if (!contentDiv || !cardBtn || !tableBtn) return;

  const ensureHeader = () => {
    if (!contentDiv.querySelector(".table-header") && contentDiv.querySelector(".doctor-card")) {
      contentDiv.insertAdjacentHTML("afterbegin", `
        <div class="table-header">
          <span>Doctor</span><span>Specialty</span><span>Email</span><span>Available Times</span><span style="text-align:center">Action</span>
        </div>`);
    }
  };

  new MutationObserver(ensureHeader).observe(contentDiv, { childList: true });

  const setView = (mode) => {
    const isTable = mode === "table";
    contentDiv.classList.toggle("table-view", isTable);
    tableBtn.classList.toggle("active", isTable);
    cardBtn.classList.toggle("active", !isTable);
    localStorage.setItem("doctorViewMode", mode);
    if (isTable) ensureHeader();
  };

  setView(localStorage.getItem("doctorViewMode") || "cards");
  cardBtn.onclick = () => setView("cards");
  tableBtn.onclick = () => setView("table");
}
