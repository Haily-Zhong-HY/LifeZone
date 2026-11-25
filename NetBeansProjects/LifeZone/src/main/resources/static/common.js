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