const tokenKey = "authToken";
const defaultApiBase = "http://localhost:8080";
const configuredApiBase = window.AUTH_API_BASE || defaultApiBase;
const apiBase = configuredApiBase.replace(/\/$/, "");

function apiUrl(path) {
    if (/^https?:\/\//i.test(path)) {
        return path;
    }
    return `${apiBase}${path.startsWith("/") ? path : `/${path}`}`;
}

async function requestJson(url, options = {}) {
    const response = await fetch(apiUrl(url), {
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        },
        ...options
    });

    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
        throw new Error(data.error || data.message || "Request failed");
    }
    return data;
}

function showMessage(text, isError = false) {
    const message = document.getElementById("message");
    if (!message) {
        return;
    }
    message.textContent = text;
    message.className = `message ${isError ? "error" : "success"}`;
}

const registerForm = document.getElementById("registerForm");
if (registerForm) {
    registerForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const formData = new FormData(registerForm);

        try {
            await requestJson("/api/auth/register", {
                method: "POST",
                body: JSON.stringify({
                    name: formData.get("name"),
                    email: formData.get("email"),
                    password: formData.get("password")
                })
            });
            showMessage("Registration successful. Redirecting to login...");
            setTimeout(() => {
                window.location.href = "./login.html";
            }, 900);
        } catch (error) {
            showMessage(error.message, true);
        }
    });
}

const loginForm = document.getElementById("loginForm");
if (loginForm) {
    loginForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const formData = new FormData(loginForm);

        try {
            const data = await requestJson("/api/auth/login", {
                method: "POST",
                body: JSON.stringify({
                    email: formData.get("email"),
                    password: formData.get("password")
                })
            });
            localStorage.setItem(tokenKey, data.token);
            window.location.href = "./dashboard.html";
        } catch (error) {
            showMessage(error.message, true);
        }
    });
}

async function loadDashboard() {
    const token = localStorage.getItem(tokenKey);
    if (!token) {
        window.location.href = "./login.html";
        return;
    }

    try {
        const data = await requestJson("/api/dashboard", {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        document.getElementById("welcome").textContent = `Welcome, ${data.name}`;
        document.getElementById("email").textContent = data.email;
        showMessage(data.message);
    } catch (error) {
        localStorage.removeItem(tokenKey);
        window.location.href = "./login.html";
    }
}

const logoutButton = document.getElementById("logoutButton");
if (logoutButton) {
    logoutButton.addEventListener("click", () => {
        localStorage.removeItem(tokenKey);
        window.location.href = "./login.html";
    });
    loadDashboard();
}
