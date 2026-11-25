// message display function
function showMsg(text, type) {
    const registerMsg = document.getElementById("registerMsg");
    registerMsg.textContent = text;
    registerMsg.className = "registerMsg show " + type;
    // auto hide after 2 seconds
    setTimeout(() => {
        registerMsg.textContent = "";
        registerMsg.className = "registerMsg";
    }, 2000);
}

// register submit
async function submitRegister() {
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value.trim();
    const securityQuestion = document.getElementById("securityQuestion").value;
    const securityAnswer = document.getElementById("securityAnswer").value.trim();

    if (!email || !password || !securityAnswer) {
        showToast("Please fill all required fields", "error");
        return;
    }

    const res = await fetch("/api/user/register", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            email: email,
            password: password,
            securityQuestion: securityQuestion,
            securityAnswer: securityAnswer
        })
    });
    const data = await res.json();
    if (data.success) {
        showToast("Register success, go to login", "success");
        // redirect to login page after 1s
        setTimeout(() => {
            window.location.href = "/auth/login.html";
        }, 1000);
    } else {
        showToast(data.msg, "error");
    }
}

document.getElementById("registerBtn").addEventListener("click", submitRegister);