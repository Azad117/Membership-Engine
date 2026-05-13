const API = "http://localhost:8080";

// Create axios instance
const api = axios.create({
    baseURL: API
});

api.interceptors.request.use(config => {
    const token = localStorage.getItem("token");
    if (token && config.url && !config.url.includes("/login") && !config.url.includes("/register")) {
        config.headers.Authorization = "Bearer " + token;
    }
    return config;
});

api.interceptors.response.use(
    response => response,
    error => {
        if (error.response && error.response.status === 401) {
            localStorage.removeItem("token");
            window.location.href = "login.html";
        }
        return Promise.reject(error);
    }
);

// --- UI TOAST SYSTEM ---
function showToast(message, type = 'success') {
    const container = document.getElementById("toast-container");
    if (!container) return;

    const toast = document.createElement("div");
    toast.className = `toast ${type}`;

    // Add icon based on type
    const icon = type === 'success' ? '✓' : '⚠️';
    toast.innerHTML = `<span>${icon}</span> <div>${message}</div>`;

    container.appendChild(toast);

    setTimeout(() => {
        toast.style.animation = "slideInRight 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275) reverse forwards";
        setTimeout(() => toast.remove(), 300);
    }, 3500);
}

// ---------------- AUTHENTICATION (Login / Registration) ----------------

let isLoginMode = true;

function toggleAuthMode() {
    isLoginMode = !isLoginMode;
    document.getElementById("authTitle").innerText = isLoginMode ? "Welcome Back" : "Create Account";
    document.getElementById("authSubtitle").innerText = isLoginMode ? "Enter your credentials to access your account" : "Sign up for a new membership plan";
    document.getElementById("submitBtn").innerText = isLoginMode ? "Sign In" : "Create Account";
    document.getElementById("toggleMessage").innerText = isLoginMode ? "Don't have an account?" : "Already have an account?";
    document.getElementById("toggleAction").innerText = isLoginMode ? "Sign Up" : "Sign In";
}

function handleAuth() {
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;
    const btn = document.getElementById("submitBtn");

    if (!email || !password) {
        showToast("Please fill in all fields", "error");
        return;
    }

    btn.disabled = true;
    const originalText = btn.innerText;
    btn.innerHTML = `<span class="spinner" style="display:inline-block; width:16px; height:16px; border:2px solid rgba(255,255,255,0.3); border-radius:50%; border-top-color:#fff; animation:spin 1s ease-in-out infinite; margin-right:8px;"></span> Processing...`;

    // Add CSS for spinner dynamically if not present
    if (!document.getElementById('spinner-style')) {
        document.head.insertAdjacentHTML("beforeend", `<style id="spinner-style">@keyframes spin { to { transform: rotate(360deg); } }</style>`);
    }

    const endpoint = isLoginMode ? "/login" : "/register";

    api.post(endpoint, { email, password })
        .then(res => {
            if (isLoginMode) {
                localStorage.setItem("token", res.data.token);
                showToast("Logged in successfully! Redirecting...");
                setTimeout(() => window.location.href = "dashboard.html", 1000);
            } else {
                showToast("Account created successfully! Please sign in.");
                toggleAuthMode();
                document.getElementById("password").value = "";
            }
        })
        .catch(error => {
            console.error(error);
            const msg = error.response?.data || (isLoginMode ? "Invalid credentials" : "Registration failed");
            if (typeof msg === 'object') {
                showToast("Invalid inputs provided", "error");
            } else {
                showToast(msg, "error");
            }
        })
        .finally(() => {
            btn.disabled = false;
            btn.innerText = originalText;
        });
}

function logout() {
    localStorage.removeItem("token");
    window.location.href = "login.html";
}

// ---------------- DASHBOARD & UPGRADE LOGIC ----------------
function goToUpgrade() {
    window.location.href = "upgrade.html";
}

function loadDashboard() {
    loadUserInfo();
    loadSubscriptionStatus();
}

function loadUserInfo() {
    api.get('/me')
        .then(res => {
            const name = res.data.email.split('@')[0];
            const navLabel = document.getElementById('userNameLabel');
            const welcomeLabel = document.getElementById('welcomeNameLabel');
            if (navLabel) navLabel.innerText = name;
            if (welcomeLabel) welcomeLabel.innerText = name;
        })
        .catch(() => {
            const navLabel = document.getElementById('userNameLabel');
            const welcomeLabel = document.getElementById('welcomeNameLabel');
            if (navLabel) navLabel.innerText = 'User';
            if (welcomeLabel) welcomeLabel.innerText = 'User';
        });
}

function loadSubscriptionStatus() {
    api.get('/api/subscription/status')
        .then(res => {
            const badge = document.getElementById('tierBadge');
            const info = document.getElementById('subscriptionInfo');

            if (badge) badge.innerText = res.data.tier;
            if (info) info.innerText = res.data.tier;

            if (res.data.status === 'EXPIRED') {
                if (badge) badge.classList.add('expired');
                if (info) {
                    info.innerText = 'Expired';
                    info.style.color = 'var(--error)';
                }
            }

            // Lock UI elements based on tier
            const tier = res.data.tier;
            const articlesCardElem = document.getElementById('articlesCard');
            const supportCardElem = document.getElementById('supportCard');
            const mentorshipCardElem = document.getElementById('mentorshipCard');

            function lockCard(elem) {
                if (!elem) return;
                elem.classList.add('locked');
                elem.style.opacity = '0.6';
                elem.onclick = () => window.location.href = 'upgrade.html';
                const p = elem.querySelector('p');
                if (p) p.innerHTML = '<span style="color:var(--error);font-weight:bold;">🔒 Locked.</span> Upgrade required.';
            }

            if (tier === 'FREE' || tier === 'STARTER') {
                lockCard(articlesCardElem);
                lockCard(supportCardElem);
                lockCard(mentorshipCardElem);
            } else if (tier === 'PREMIUM') {
                lockCard(mentorshipCardElem);
            }
        })
        .catch(() => {
            const badge = document.getElementById('tierBadge');
            const info = document.getElementById('subscriptionInfo');
            const grid = document.getElementById('featuresGrid');
            if (badge) badge.innerText = 'Free';
            if (info) info.innerText = 'Starter Plan';
            if (grid) grid.innerHTML = '<p>Could not load features.</p>';
        });
}

function checkAccess(minTierRequired) {
    api.get('/api/subscription/status')
        .then(res => {
            const tier = res.data.tier;
            if (minTierRequired === 'ENTERPRISE' && tier !== 'ENTERPRISE') {
                window.location.href = 'upgrade.html';
            } else if (minTierRequired === 'PREMIUM' && (tier === 'FREE' || tier === 'STARTER')) {
                window.location.href = 'upgrade.html';
            }
        })
        .catch(() => window.location.href = 'login.html');
}

function accessFeature(name, unlocked) {
    if (!unlocked) {
        window.location.href = 'upgrade.html';
        return;
    }

    // Call API to verify access before routing (extra security layer on frontend)
    api.get('/feature/' + name)
        .then(() => {
            // Route based on dynamic feature name
            if (name.includes('PREMIUM_STREAMING')) window.location.href = 'premium-articles.html';
            else if (name.includes('Support')) window.location.href = 'support-portal.html';
            else if (name.includes('Mentor')) window.location.href = 'mentorship.html';
            else showToast('Accessing ' + name); // fallback if unrecognized
        })
        .catch(() => showToast('Access Denied', 'error'));
}

// UPGRADE LOGIC START
function loadUpgradePage() {
    api.get('/api/subscription/status')
        .then(res => {
            const tier = res.data.tier;
            const freeBtn = document.getElementById('freeBtn');
            const premiumBtn = document.getElementById('premiumBtn');
            const enterpriseBtn = document.getElementById('enterpriseBtn');

            if (tier === 'FREE') { freeBtn.innerText = 'Current Plan'; freeBtn.disabled = true; }
            if (tier === 'PREMIUM') { premiumBtn.innerText = 'Current Plan'; premiumBtn.disabled = true; }
            if (tier === 'ENTERPRISE') { enterpriseBtn.innerText = 'Current Plan'; enterpriseBtn.disabled = true; }
        });
}

function upgrade(tierName) {
    api.post('/api/subscription/upgrade/' + tierName)
        .then(() => {
            showToast('Upgraded Successfully!');
            setTimeout(() => window.location.href = 'dashboard.html', 1500);
        })
        .catch(() => {
            showToast('Upgrade failed. Please check your payment method.', 'error');
        });
}

function downgrade(tierName) {
    api.post('/api/subscription/downgrade/' + tierName)
        .then(() => {
            showToast('Downgraded Successfully!');
            setTimeout(() => window.location.href = 'dashboard.html', 1500);
        })
        .catch(() => {
            showToast('Downgrade failed. Please try again.', 'error');
        });
}
