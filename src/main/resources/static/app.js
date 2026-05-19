const SESSION_KEY = "mycaller.session";

const state = {
    blockedCount: 0,
    session: loadSession(),
};

const elements = {
    apiDot: document.getElementById("apiDot"),
    apiStatus: document.getElementById("apiStatus"),
    sessionLabel: document.getElementById("sessionLabel"),
    sessionMetric: document.getElementById("sessionMetric"),
    userId: document.getElementById("userId"),
    openLoginButton: document.getElementById("openLoginButton"),
    logoutButton: document.getElementById("logoutButton"),
    loginPanel: document.getElementById("loginPanel"),
    loginForm: document.getElementById("loginForm"),
    loginPhone: document.getElementById("loginPhone"),
    loginOtp: document.getElementById("loginOtp"),
    requestOtpButton: document.getElementById("requestOtpButton"),
    loginStatus: document.getElementById("loginStatus"),
    lookupForm: document.getElementById("lookupForm"),
    lookupNumber: document.getElementById("lookupNumber"),
    callerName: document.getElementById("callerName"),
    businessName: document.getElementById("businessName"),
    spamScore: document.getElementById("spamScore"),
    recommendation: document.getElementById("recommendation"),
    riskMetric: document.getElementById("riskMetric"),
    blockedMetric: document.getElementById("blockedMetric"),
    consentMetric: document.getElementById("consentMetric"),
    contributionMetric: document.getElementById("contributionMetric"),
    reportForm: document.getElementById("reportForm"),
    reportNumber: document.getElementById("reportNumber"),
    reportCategory: document.getElementById("reportCategory"),
    reportNotes: document.getElementById("reportNotes"),
    securityStatus: document.getElementById("securityStatus"),
    blockButton: document.getElementById("blockButton"),
    grantConsentButton: document.getElementById("grantConsentButton"),
    revokeConsentButton: document.getElementById("revokeConsentButton"),
    refreshContactsButton: document.getElementById("refreshContactsButton"),
    contactForm: document.getElementById("contactForm"),
    contactPhone: document.getElementById("contactPhone"),
    contactLabel: document.getElementById("contactLabel"),
    contactStatus: document.getElementById("contactStatus"),
    refreshAdminButton: document.getElementById("refreshAdminButton"),
    spamTable: document.getElementById("spamTable"),
    activityLog: document.getElementById("activityLog"),
    clearLogButton: document.getElementById("clearLogButton"),
};

function loadSession() {
    try {
        return JSON.parse(localStorage.getItem(SESSION_KEY)) || null;
    } catch {
        return null;
    }
}

function saveSession(session) {
    state.session = session;
    if (session) {
        localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    } else {
        localStorage.removeItem(SESSION_KEY);
    }
    renderSession();
}

function activeUserId() {
    return state.session?.userId || "demo-user";
}

function log(message, payload) {
    const time = new Date().toLocaleTimeString();
    const detail = payload ? `\n${JSON.stringify(payload, null, 2)}` : "";
    elements.activityLog.textContent = `[${time}] ${message}${detail}\n\n${elements.activityLog.textContent}`;
}

async function api(path, options = {}) {
    const headers = {
        "Content-Type": "application/json",
        "X-User-Id": activeUserId(),
        ...(state.session?.token ? { Authorization: `Bearer ${state.session.token}` } : {}),
        ...(options.headers || {}),
    };
    Object.keys(headers).forEach((key) => {
        if (headers[key] === undefined) {
            delete headers[key];
        }
    });

    const response = await fetch(path, {
        ...options,
        headers,
    });

    const text = await response.text();
    const payload = text ? JSON.parse(text) : null;
    if (!response.ok) {
        throw new Error(payload?.error || `Request failed with ${response.status}`);
    }
    return payload;
}

function setApiStatus(ok, text) {
    elements.apiDot.className = `dot ${ok ? "ok" : "error"}`;
    elements.apiStatus.textContent = text;
}

function renderSession() {
    const signedIn = Boolean(state.session);
    elements.userId.value = activeUserId();
    elements.sessionLabel.textContent = signedIn ? state.session.phoneNumber : "Guest demo";
    elements.sessionMetric.textContent = signedIn ? "Signed in" : "Guest";
    elements.openLoginButton.textContent = signedIn ? "Switch" : "Login";
    elements.logoutButton.disabled = !signedIn;
    elements.loginPanel.classList.toggle("collapsed", signedIn);
}

function setBusy(isBusy) {
    document.querySelectorAll("button").forEach((button) => {
        if (button.id !== "logoutButton") {
            button.disabled = isBusy;
        }
    });
    elements.logoutButton.disabled = isBusy || !state.session;
}

function riskClass(riskLevel) {
    if (riskLevel === "HIGH") return "risk-high";
    if (riskLevel === "MEDIUM") return "risk-medium";
    if (riskLevel === "LOW") return "risk-low";
    return "";
}

async function requestOtp() {
    const payload = await api("/api/auth/otp", {
        method: "POST",
        body: JSON.stringify({ phoneNumber: elements.loginPhone.value }),
    });
    elements.loginOtp.value = payload.devOtp || "";
    elements.loginStatus.textContent = `OTP sent to ${payload.phoneNumber}. Dev OTP: ${payload.devOtp}`;
    log("OTP requested", { phoneNumber: payload.phoneNumber, deliveryStatus: payload.deliveryStatus });
}

async function verifyOtp(event) {
    event.preventDefault();
    const payload = await api("/api/auth/verify", {
        method: "POST",
        body: JSON.stringify({
            phoneNumber: elements.loginPhone.value,
            otp: elements.loginOtp.value,
            deviceId: browserDeviceId(),
        }),
    });
    saveSession({
        userId: payload.userId,
        phoneNumber: payload.phoneNumber,
        deviceId: payload.deviceId,
        token: payload.token,
        signedInAt: new Date().toISOString(),
    });
    elements.loginStatus.textContent = `Signed in as ${payload.phoneNumber}.`;
    log("Login verified", { userId: payload.userId, phoneNumber: payload.phoneNumber });
    await refreshContactSummary();
}

function logout() {
    saveSession(null);
    state.blockedCount = 0;
    elements.blockedMetric.textContent = "0";
    elements.consentMetric.textContent = "Unknown";
    elements.contributionMetric.textContent = "0";
    elements.contactStatus.textContent = "Guest demo session active.";
    elements.loginPanel.classList.remove("collapsed");
    log("Logged out");
}

function browserDeviceId() {
    const existing = localStorage.getItem("mycaller.deviceId");
    if (existing) {
        return existing;
    }
    const deviceId = `web-${crypto.randomUUID()}`;
    localStorage.setItem("mycaller.deviceId", deviceId);
    return deviceId;
}

async function lookupCaller(number = elements.lookupNumber.value) {
    const payload = await api(`/api/callers/lookup?phoneNumber=${encodeURIComponent(number)}`, {
        method: "GET",
        headers: { "Content-Type": undefined },
    });

    elements.callerName.textContent = payload.callerName;
    elements.businessName.textContent = payload.businessName || "-";
    elements.spamScore.textContent = `${payload.spamScore} (${payload.riskLevel})`;
    elements.spamScore.className = riskClass(payload.riskLevel);
    elements.recommendation.textContent = payload.recommendation;
    elements.riskMetric.textContent = payload.riskLevel;
    elements.riskMetric.className = riskClass(payload.riskLevel);
    elements.reportNumber.value = payload.phoneNumber;
    log("Caller lookup", payload);
}

async function reportSpam(event) {
    event.preventDefault();
    const payload = await api("/api/reports", {
        method: "POST",
        body: JSON.stringify({
            phoneNumber: elements.reportNumber.value,
            category: elements.reportCategory.value,
            notes: elements.reportNotes.value,
        }),
    });

    elements.securityStatus.textContent = `Reported ${payload.phoneNumber}. Score is now ${payload.spamScore}.`;
    log("Spam report submitted", payload);
    await refreshAdmin();
    await lookupCaller(payload.phoneNumber);
}

async function blockNumber() {
    const payload = await api("/api/blocks", {
        method: "POST",
        body: JSON.stringify({ phoneNumber: elements.reportNumber.value }),
    });
    if (payload.blocked) {
        state.blockedCount += 1;
        elements.blockedMetric.textContent = String(state.blockedCount);
    }
    elements.securityStatus.textContent = `Blocked ${payload.phoneNumber} for ${payload.userId}.`;
    log("Number blocked", payload);
    await lookupCaller(payload.phoneNumber);
}

async function updateConsent(granted) {
    const payload = await api("/api/contacts/consent", {
        method: "PUT",
        body: JSON.stringify({ granted }),
    });
    elements.consentMetric.textContent = payload.granted ? "Granted" : "Revoked";
    elements.contactStatus.textContent = `Contact contribution consent ${payload.granted ? "granted" : "revoked"}.`;
    log("Contact consent updated", payload);
    await refreshContactSummary();
}

async function refreshContactSummary() {
    const payload = await api("/api/contacts/summary", {
        method: "GET",
        headers: { "Content-Type": undefined },
    });
    elements.consentMetric.textContent = payload.consentGranted ? "Granted" : "Not granted";
    elements.contributionMetric.textContent = String(payload.totalContributed);
    elements.contactStatus.textContent = `${payload.userId}: ${payload.totalContributed} contributed contacts.`;
    log("Contact summary loaded", payload);
}

async function uploadContact(event) {
    event.preventDefault();
    const normalizedPhone = elements.contactPhone.value.replace(/[^\d+]/g, "");
    const phoneHash = await sha256Hex(normalizedPhone);
    const payload = await api("/api/contacts/contributions", {
        method: "POST",
        body: JSON.stringify({
            contacts: [
                {
                    phoneHash,
                    label: elements.contactLabel.value,
                },
            ],
        }),
    });
    elements.contributionMetric.textContent = String(payload.totalContributed);
    elements.contactStatus.textContent = `Uploaded ${payload.accepted} hashed contact label.`;
    log("Hashed contact uploaded", payload);
}

async function refreshAdmin() {
    const payload = await api("/api/admin/spam/top", {
        method: "GET",
        headers: { "Content-Type": undefined },
    });

    if (!payload.length) {
        elements.spamTable.innerHTML = "<tr><td colspan=\"4\">No spam reports yet.</td></tr>";
        return;
    }

    elements.spamTable.innerHTML = payload.map((row) => `
        <tr>
            <td>${escapeHtml(row.phoneNumber)}</td>
            <td>${row.reports}</td>
            <td>${row.spamScore}</td>
            <td class="${riskClass(row.riskLevel)}">${row.riskLevel}</td>
        </tr>
    `).join("");
    log("Admin spam monitor refreshed", payload);
}

async function sha256Hex(value) {
    const bytes = new TextEncoder().encode(value);
    const digest = await crypto.subtle.digest("SHA-256", bytes);
    return Array.from(new Uint8Array(digest))
        .map((byte) => byte.toString(16).padStart(2, "0"))
        .join("");
}

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll("\"", "&quot;")
        .replaceAll("'", "&#039;");
}

function bindEvents() {
    elements.openLoginButton.addEventListener("click", () => {
        elements.loginPanel.classList.toggle("collapsed");
    });
    elements.logoutButton.addEventListener("click", logout);
    elements.requestOtpButton.addEventListener("click", () => run(requestOtp));
    elements.loginForm.addEventListener("submit", (event) => run(() => verifyOtp(event)));
    elements.lookupForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        await run(() => lookupCaller());
    });
    document.querySelectorAll(".quick-lookup").forEach((button) => {
        button.addEventListener("click", () => {
            elements.lookupNumber.value = button.dataset.number;
            run(() => lookupCaller(button.dataset.number));
        });
    });
    elements.reportForm.addEventListener("submit", (event) => run(() => reportSpam(event)));
    elements.blockButton.addEventListener("click", () => run(blockNumber));
    elements.grantConsentButton.addEventListener("click", () => run(() => updateConsent(true)));
    elements.revokeConsentButton.addEventListener("click", () => run(() => updateConsent(false)));
    elements.refreshContactsButton.addEventListener("click", () => run(refreshContactSummary));
    elements.contactForm.addEventListener("submit", (event) => run(() => uploadContact(event)));
    elements.refreshAdminButton.addEventListener("click", () => run(refreshAdmin));
    elements.clearLogButton.addEventListener("click", () => {
        elements.activityLog.textContent = "Ready.";
    });
}

async function run(action) {
    setBusy(true);
    try {
        await action();
        setApiStatus(true, "API connected");
    } catch (error) {
        setApiStatus(false, "API error");
        log(error.message);
    } finally {
        setBusy(false);
    }
}

renderSession();
bindEvents();
run(async () => {
    await lookupCaller();
    await refreshContactSummary();
    await refreshAdmin();
});
