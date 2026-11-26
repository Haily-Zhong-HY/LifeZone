// check login status
function isLogin() {
    const token = localStorage.getItem("token");
    return token && token.trim() !== "";
}

// clear token and redirect to login page
function logout() {
    localStorage.removeItem("token");
    window.location.href = "/auth/login.html";
}

// send request with bearer token
async function requestWithToken(url, options = {}) {
    const token = localStorage.getItem("token");
    const headers = { ...options.headers };

    // set json header only if body is not FormData
    if (!options.body || !(options.body instanceof FormData)) {
        headers["Content-Type"] = "application/json";
    }

    if (token) {
        headers["Authorization"] = "Bearer " + token;
    }

    const res = await fetch(url, {
        ...options,
        headers
    });
    return res;
}

// render navigation bar
function renderNav() {
    const token = localStorage.getItem("token");

    const loginLink = document.getElementById("loginLink");
    const registerLink = document.getElementById("registerLink");
    const publishLink = document.getElementById("publishLink");
    const profileLink = document.getElementById("profileLink");
    const logoutBtn = document.getElementById("logoutBtn");

    if (token) {
        // 已登录：隐藏登录注册，显示发布、profile、退出
        loginLink.classList.add("d-none");
        registerLink.classList.add("d-none");
        publishLink.classList.remove("d-none");
        profileLink.classList.remove("d-none");
        logoutBtn.classList.remove("d-none");
    } else {
        // 游客：显示登录注册，隐藏发布、profile、退出
        loginLink.classList.remove("d-none");
        registerLink.classList.remove("d-none");
        publishLink.classList.add("d-none");
        profileLink.classList.add("d-none");
        logoutBtn.classList.add("d-none");
    }
}