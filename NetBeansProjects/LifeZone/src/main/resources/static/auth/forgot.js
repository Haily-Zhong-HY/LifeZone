// base url of backend
const baseUrl = "http://localhost:8080/api/user";

// message display function
function showMsg(text, type) {
    const resetMsg = document.getElementById("resetMsg");
    resetMsg.textContent = text;
    resetMsg.className = "resetMsg show " + type;
    // auto hide after 2 seconds
    setTimeout(() => {
        resetMsg.textContent = "";
        resetMsg.className = "resetMsg";
    }, 2000);
}

// step1: get security question by email
function getQuestion(){
    const email = document.getElementById("email").value.trim();
    if(!email){
        showMsg("please input email", "error");
        return;
    }
    fetch(baseUrl + "/getQuestion", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({email: email})
    })
    .then(res => res.json())
    .then(data => {
        console.log("backend return:", data);
        if(data.success === true){
            document.getElementById("questionText").innerText = data.data;
            document.getElementById("step1").classList.add("hidden");
            document.getElementById("step2").classList.remove("hidden");
        }else{
            showMsg(data.msg, "error");
        }
    })
    .catch(err => {
        showMsg("request error, check server", "error");
        console.error(err);
    })
}

// step2: submit answer and reset password
function resetPassword(){
    const email = document.getElementById("email").value.trim();
    const answer = document.getElementById("answer").value.trim();
    const newPwd = document.getElementById("newPwd").value.trim();

    if(!answer || !newPwd){
        showMsg("fill answer and new password", "error");
        return;
    }

    fetch(baseUrl + "/reset-password", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            email: email,
            securityQuestion: document.getElementById("questionText").innerText,
            securityAnswer: answer,
            newPassword: newPwd
        })
    })
    .then(res => res.json())
    .then(data => {
        console.log("backend return:", data);
        if(data.success === true){
            showMsg("Password reset successful! Please login.", "success");
            setTimeout(() => {
                window.location.href = "/auth/login.html";
            }, 1000);
        }else{
            showMsg(data.msg, "error");
        }
    })
    .catch(err => {
        showMsg("request error, check server", "error");
        console.error(err);
    });
}