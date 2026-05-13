const API = "http://localhost:8080";

// Create axios instance
const api = axios.create({
    baseURL: API
});

api.interceptors.request.use(config => {

    const token = localStorage.getItem("token");

    if (token && config.url && !config.url.includes("/login")) {
        config.headers.Authorization = "Bearer " + token;
    }

    return config;
});

api.interceptors.response.use(
    response => response,
    error => {
        if (error.response && error.response.status === 401) {
            localStorage.removeitem("token");
            window.location.href = "login.html";
        }
        return Promise.reject(error);
    }
)

function goToUpgrade() {
    window.location.href = "upgrade.html";
}

// ---------------- LOGIN ----------------

function login() {

    console.log("Login button clicked");
    api.post("/login", {
        email: document.getElementById("email").value,
        password: document.getElementById("password").value
    })
        .then(res => {
            console.log(res.data);
            console.log(res.data.token);
            const token = res.data.token;
            localStorage.setItem("token", token);
            window.location.href = "dashboard.html";
        })
        .catch(error => {
            console.log(error);
            document.getElementById("error").innerText = "Login failed";
        });
}

function loadDashboard() {
    loadUserInfo();
    loadSubscriptionStatus();
    loadFeatures();
}

function loadUserInfo() {
    api.get("/me")
        .then(res => {
            document.getElementById("heroSubText").innerText = "You are Currently on " + res.data.tier + " Plan";
        });
}

function loadSubscriptionStatus() {

    api.get("/api/subscription/status")
        .then(res => {
            console.log(res.data);
            document.getElementById("subscriptionInfo").innerText = "Plan: " + res.data.tier + " | Expires in " + res.data.daysRemaining + " days";
        });
}

function upgrade(tierName) {

    api.post("/api/subscription/upgrade/" + tierName)
        .then(() => {
            alert("Upgraded Successfully!");
            window.location.href = "dashboard.html";
        })
        .catch(error => {
            console.error(error);
            alert("Upgrade failed");
        });
}

function loadFeatures() {

    api.get("/feature")
        .then(res => {

            const grid = document.getElementById("featuresGrid");
            grid.innerHTML = "";

            res.data.forEach(feature => {

                const card = document.createElement("div");
                card.className = "feature-card";

                if (!feature.unlocked) {
                    card.classList.add("locked");
                }

                card.innerHTML = `
                    <h3>${feature.name}</h3>
                    <p>${feature.description}</p>
                    ${!feature.unlocked ? '<span class="lock-icon">🔒</span>' : ''}
                    <button class="feature-btn ${!feature.unlocked ? 'upgrade-btn' : ''}"
                        onclick="accessFeature('${feature.name}', ${feature.unlocked})">
                        ${feature.unlocked ? 'Open' : 'Upgrade'}
                    </button>
                `;

                grid.appendChild(card);
            });
        });
}

function accessFeature(name, unlocked) {

    if (!unlocked) {
        window.location.href = "upgrade.html";
        return;
    }

    api.get("/feature/" + name)
        .then(() => {
            alert("Accessing " + name);
        })
        .catch(() => {
            alert("Access Denied");
        });
}

function loadUpgradePage() {

    api.get("/api/subscription/status")
        .then(res => {

            console.log(res.data);

            const tier = res.data.tier;

            const freeBtn = document.getElementById("freeBtn");
            const premiumBtn = document.getElementById("premiumBtn");
            const enterpriseBtn = document.getElementById("enterpriseBtn");

            if (tier === "FREE") {

                freeBtn.innerText = "Current Plan";
                freeBtn.disabled = true;

            }

            if (tier === "PREMIUM") {

                premiumBtn.innerText = "Current Plan";
                premiumBtn.disabled = true;

            }

            if (tier === "ENTERPRISE") {

                enterpriseBtn.innerText = "Current Plan";
                enterpriseBtn.disabled = true;

            }

        });

}

function logout() {
    localStorage.removeItem("token");
    window.location.href = "login.html";
}

// ---------------- UPGRADE ----------------

function upgrade() {

    api.post("/subscription/upgrade")
        .then(() => {
            alert("Upgraded Successfully!");
            window.location.href = "dashboard.html";
        })
        .catch(() => {
            alert("Upgrade failed");
        });
}

// ---------------- PREMIUM FEATURE ----------------

if (window.location.pathname.includes("premium.html")) {

    api.get("/api/feature/premium")
        .then(response => {
            document.getElementById("premiumMessage").innerText = response.data;
        })
        .catch(error => {
            document.getElementById("premiumMessage").innerText =
                "Access Denied or Not Authorized";
        });
}