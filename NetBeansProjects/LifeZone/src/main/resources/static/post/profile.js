const postListDom = document.getElementById("profilePostList");
let currentTab = "myposts";

// message
function showMsg(text, type) {
    const msgDom = document.getElementById("profileMsg");
    msgDom.textContent = text;
    msgDom.className = type;
    setTimeout(() => {
        msgDom.textContent = "";
        msgDom.className = "";
    }, 2200);
}

// truncate text (same as index)
function truncateText(text, maxChar = 45) {
    if (!text) return "";
    if (text.length <= maxChar) return text;
    return text.slice(0, maxChar) + "...";
}

// render post cards 
function renderPostList(posts) {
    postListDom.innerHTML = "";
    if (posts.length === 0) {
        postListDom.innerHTML = `<p class="text-muted">No posts found.</p>`;
        return;
    }
    posts.forEach(post => {
        let imgSrc = post.imageUrl ? post.imageUrl.split(",")[0] : "https://via.placeholder.com/300x180?text=No+Image";
        const shortDesc = truncateText(post.description, 45);
        postListDom.innerHTML += `
            <div class="col-lg-3 col-md-4 col-sm-6 col-12 d-flex">
                <a href="detail.html?id=${post.id}" class="text-decoration-none text-dark w-100">
                    <div class="post-card bg-white p-3 rounded-3 shadow-sm h-100 d-flex flex-column">
                        <img src="${imgSrc}" class="w-100 rounded-2" style="height:180px;object-fit:cover;">
                        <h3 class="mt-3 fs-6 fw-bold">${post.title}</h3>
                        <p class="text-muted small desc-clamp flex-grow-1">${shortDesc}</p>
                        <p class="small text-secondary mb-1">By ${post.username}</p>
                        <span class="badge bg-success-subtle text-success">${post.timeTag || ""}</span>
                    </div>
                </a>
            </div>
        `;
    });
}

// load tab data
async function loadTabData(tabName) {
    let url;
    if (tabName === "myposts") {
        url = "/api/post/my";
    } else {
        url = "/api/favorite";
    }
    const res = await requestWithToken(url, { method: "GET" });
    const data = await res.json();
    renderPostList(data);
}

// load user info from /api/user/me
async function loadUserInfo() {
    const res = await requestWithToken("/api/user/me", { method: "GET" });
    const data = await res.json();
    if (!data.success) {
        showMsg("Please login first", "error");
        setTimeout(() => window.location.href = "./login.html", 1200);
        return;
    }
    document.getElementById("displayUsername").textContent = data.data.username;
    document.getElementById("displayEmail").textContent = data.data.email;
}

// edit name toggle
const editNameBtn = document.getElementById("editNameBtn");
const editNameForm = document.getElementById("editNameForm");
const newNameInput = document.getElementById("newNameInput");
const saveNameBtn = document.getElementById("saveNameBtn");
const cancelEditBtn = document.getElementById("cancelEditBtn");

editNameBtn.addEventListener("click", () => {
    editNameForm.classList.remove("d-none");
    newNameInput.value = document.getElementById("displayUsername").textContent;
    newNameInput.focus();
});

cancelEditBtn.addEventListener("click", () => {
    editNameForm.classList.add("d-none");
});

// press Enter to save
newNameInput.addEventListener("keydown", (e) => {
    if (e.key === "Enter") {
        saveNameBtn.click();
    }
});

saveNameBtn.addEventListener("click", async () => {
    const newName = newNameInput.value.trim();
    if (!newName) {
        showMsg("Name cannot be empty", "error");
        return;
    }
    const res = await requestWithToken("/api/user/update-name", {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name: newName })
    });
    const data = await res.json();
    if (data.success) {
        document.getElementById("displayUsername").textContent = newName;
        localStorage.setItem("username", newName);
        editNameForm.classList.add("d-none");
        showMsg("Name updated successfully!", "success");
    } else {
        showMsg(data.message, "error");
    }
});

// tab switch
document.querySelectorAll(".tab-btn").forEach(btn => {
    btn.addEventListener("click", () => {
        document.querySelectorAll(".tab-btn").forEach(b => b.classList.remove("active"));
        btn.classList.add("active");
        currentTab = btn.dataset.tab;
        loadTabData(currentTab);
    });
});

// page init
window.onload = async () => {
    await loadUserInfo();
    await loadTabData("myposts");
};