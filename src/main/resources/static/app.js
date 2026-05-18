const api = {
    users: "/api/users",
    categories: "/api/categories",
    reports: "/api/reports",
    claims: "/api/claims",
    messages: "/api/messages",
    notifications: "/api/notifications"
};

let users = [];
let categories = [];
let reports = [];
let claims = [];

const $ = (selector) => document.querySelector(selector);

function formData(form) {
    return Object.fromEntries(new FormData(form).entries());
}

function toast(message, isError = false) {
    const box = $("#toast");
    box.textContent = message;
    box.style.background = isError ? "#991b1b" : "#111827";
    box.classList.add("show");
    setTimeout(() => box.classList.remove("show"), 2800);
}

async function request(url, options = {}) {
    const response = await fetch(url, {
        headers: { "Content-Type": "application/json" },
        ...options
    });
    if (!response.ok) {
        const body = await response.json().catch(() => ({}));
        throw new Error(body.error || `Request failed with status ${response.status}`);
    }
    if (response.status === 204) {
        return null;
    }
    return response.json();
}

function option(label, value) {
    const item = document.createElement("option");
    item.value = value;
    item.textContent = label;
    return item;
}

function fillSelect(selector, items, labelFactory, placeholder) {
    const select = $(selector);
    select.replaceChildren();
    select.appendChild(option(placeholder, ""));
    items.forEach((item) => select.appendChild(option(labelFactory(item), item.id)));
}

function syncSelects() {
    const userLabel = (user) => `${user.fullName} (${user.role})`;
    const reportLabel = (report) => `#${report.id} ${report.itemName} - ${report.reportType}`;
    fillSelect("#reporterSelect", users, userLabel, "Select reporter");
    fillSelect("#claimantSelect", users, userLabel, "Select claimant");
    fillSelect("#verifierSelect", users.filter((user) => user.role === "ADMIN"), userLabel, "Select admin");
    fillSelect("#senderSelect", users, userLabel, "Select sender");
    fillSelect("#recipientSelect", users, userLabel, "Select recipient");
    fillSelect("#notificationUserSelect", users, userLabel, "Select user");
    fillSelect("#categorySelect", categories, (category) => category.name, "Select category");
    fillSelect("#claimReportSelect", reports, reportLabel, "Select report");
    fillSelect("#messageReportSelect", reports, reportLabel, "Select report");
    fillSelect("#claimSelect", claims, (claim) => `#${claim.id} ${claim.itemReport?.itemName || "Claim"} - ${claim.status}`, "Select claim");
}

function statusClass(status) {
    return `status-${String(status || "").toLowerCase()}`;
}

function renderReports() {
    const list = $("#reportsList");
    list.replaceChildren();
    if (!reports.length) {
        list.innerHTML = `<p class="muted">No reports found.</p>`;
        return;
    }
    reports.forEach((report) => {
        const card = document.createElement("article");
        card.className = "card";
        card.innerHTML = `
            <h3>${report.itemName}</h3>
            <p class="muted">${report.description}</p>
            <div class="meta">
                <span class="pill">${report.reportType}</span>
                <span class="pill ${statusClass(report.status)}">${report.status}</span>
                <span class="pill">${report.category?.name || "No category"}</span>
            </div>
            <p><strong>Location:</strong> ${report.location}</p>
            <p><strong>Reporter:</strong> ${report.reportedBy?.fullName || "Unknown"}</p>
            <p class="muted">Report ID: ${report.id}${report.eventDate ? ` | Date: ${report.eventDate}` : ""}</p>
        `;
        list.appendChild(card);
    });
}

async function loadData() {
    [users, categories, reports, claims] = await Promise.all([
        request(api.users),
        request(api.categories),
        request(api.reports),
        request(api.claims)
    ]);
    syncSelects();
    renderReports();
}

$("#refreshBtn").addEventListener("click", async () => {
    try {
        await loadData();
        toast("Data refreshed");
    } catch (error) {
        toast(error.message, true);
    }
});

$("#userForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
        await request(api.users, {
            method: "POST",
            body: JSON.stringify(formData(event.target))
        });
        event.target.reset();
        await loadData();
        toast("User saved");
    } catch (error) {
        toast(error.message, true);
    }
});

$("#categoryForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    try {
        await request(api.categories, {
            method: "POST",
            body: JSON.stringify(formData(event.target))
        });
        event.target.reset();
        await loadData();
        toast("Category saved");
    } catch (error) {
        toast(error.message, true);
    }
});

$("#reportForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const data = formData(event.target);
    const reporterId = data.reporterId;
    const categoryId = data.categoryId;
    delete data.reporterId;
    delete data.categoryId;
    if (!data.eventDate) {
        delete data.eventDate;
    }
    try {
        await request(`${api.reports}?reporterId=${reporterId}&categoryId=${categoryId}`, {
            method: "POST",
            body: JSON.stringify(data)
        });
        event.target.reset();
        await loadData();
        toast("Report submitted");
    } catch (error) {
        toast(error.message, true);
    }
});

$("#searchForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const data = formData(event.target);
    const params = new URLSearchParams();
    Object.entries(data).forEach(([key, value]) => {
        if (value) params.set(key, value);
    });
    try {
        reports = await request(`${api.reports}?${params.toString()}`);
        syncSelects();
        renderReports();
    } catch (error) {
        toast(error.message, true);
    }
});

$("#claimForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const data = formData(event.target);
    try {
        await request(`${api.claims}?reportId=${data.reportId}&claimantId=${data.claimantId}`, {
            method: "POST",
            body: JSON.stringify({ ownershipProof: data.ownershipProof })
        });
        event.target.reset();
        await loadData();
        toast("Claim submitted");
    } catch (error) {
        toast(error.message, true);
    }
});

$("#verifyClaimForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const data = formData(event.target);
    const params = new URLSearchParams({
        status: data.status,
        verifierId: data.verifierId
    });
    if (data.adminRemarks) {
        params.set("adminRemarks", data.adminRemarks);
    }
    try {
        await request(`${api.claims}/${data.claimId}/verify?${params.toString()}`, { method: "PATCH" });
        event.target.reset();
        await loadData();
        toast("Claim updated");
    } catch (error) {
        toast(error.message, true);
    }
});

$("#messageForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const data = formData(event.target);
    try {
        await request(`${api.messages}?reportId=${data.reportId}&senderId=${data.senderId}&recipientId=${data.recipientId}`, {
            method: "POST",
            body: JSON.stringify({ message: data.message })
        });
        event.target.reset();
        toast("Message sent");
    } catch (error) {
        toast(error.message, true);
    }
});

$("#loadNotificationsBtn").addEventListener("click", async () => {
    const userId = $("#notificationUserSelect").value;
    if (!userId) {
        toast("Select a user first", true);
        return;
    }
    try {
        const notifications = await request(`${api.notifications}/recipient/${userId}`);
        const list = $("#notificationsList");
        list.replaceChildren();
        if (!notifications.length) {
            list.innerHTML = `<p class="muted">No notifications.</p>`;
            return;
        }
        notifications.forEach((notification) => {
            const item = document.createElement("div");
            item.className = "feed-item";
            item.innerHTML = `
                <strong>${notification.title}</strong>
                <p>${notification.message}</p>
                <p class="muted">${notification.status} | ${notification.createdAt || ""}</p>
            `;
            list.appendChild(item);
        });
    } catch (error) {
        toast(error.message, true);
    }
});

loadData().catch((error) => toast(error.message, true));
