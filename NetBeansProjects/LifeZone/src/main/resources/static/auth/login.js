// message display function
function showMsg(text, type) {
    const loginMsg = document.getElementById("loginMsg");
    loginMsg.textContent = text;
    loginMsg.className = "login-msg show " + type;
    // auto hide after 2 seconds
    setTimeout(() => {
        loginMsg.textContent = "";
        loginMsg.className = "login-msg";
    }, 2000);
}

// login submit
async function submitLogin() {
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value.trim();

    if (!email || !password) {
        showMsg("Please fill email and password", "error");
        return;
    }

    const res = await fetch("/api/user/login", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            email: email,
            password: password
        })
    });
    const data = await res.json();
    console.log("login response data:", data);
    if (data.success) {
        // save jwt token to local storage
        localStorage.setItem("token", data.data);
        showMsg("Login success", "success");
        // redirect to home page after 1s
        setTimeout(() => {
            window.location.href = "/post/index.html";
        }, 1000);
    } else {
        showMsg(data.msg, "error");
    }
}

document.getElementById("loginBtn").addEventListener("click", submitLogin);