const apiBase = "http://localhost:8080/api/post";
const favoriteBase = "http://localhost:8080/api/favorite";
let currentPost = null; // store current post data after load

// get post id from url, e.g. detail.html?id=9
function getPostIdFromUrl() {
    const params = new URLSearchParams(window.location.search);
    return params.get("id");
}

// read login user id from jwt token saved in localStorage
function getCurrentUserId() {
    const token = localStorage.getItem("token");
    if (!token) return null;
    try {
        const payload = JSON.parse(atob(token.split(".")[1]));
        return payload.userId;
    } catch (e) {
        return null;
    }
}

// map post type enum to friendly label shown on page
function getPostTypeLabel(type) {
    if (type === "GIVEAWAY") return "Free Gift";
    if (type === "BUNDLE_SALE") return "Bundle Sale";
    if (type === "SINGLE_SALE") return "Single Sale";
    return type;
}

// load post detail from backend
async function loadDetail() {
    const postId = getPostIdFromUrl();
    if (!postId) {
        alert("Post id missing");
        return;
    }

    const token = localStorage.getItem("token");
    const headers = {};
    if (token) headers["Authorization"] = "Bearer " + token;

    const res = await fetch(`${apiBase}/${postId}`, { headers });
    currentPost = await res.json();

    renderDetail(currentPost);
}

// fill page inputs and text with post data
function renderDetail(post) {
    document.getElementById("postImage").src = post.imageUrl
        || "https://via.placeholder.com/600x400?text=No+Image";
    document.getElementById("postTitle").textContent = post.title;
    document.getElementById("postDescription").textContent = post.description;
    document.getElementById("postCategory").textContent = post.category;
    document.getElementById("postTimeTag").textContent = post.timeTag;
    document.getElementById("sellerName").textContent = post.sellerName || "Unknown";
    document.getElementById("postType").textContent = getPostTypeLabel(post.postType);

    if (post.price == null) {
        document.getElementById("postPrice").textContent = "Free";
    } else {
        document.getElementById("postPrice").textContent = "€" + post.price;
    }

    if (post.createdAt) {
        document.getElementById("createdAt").textContent = "Posted: " + post.createdAt.split("T")[0];
    }

    setupButtons(post);
}

// show or hide buttons by login status and ownership
function setupButtons(post) {
    const loginUserId = getCurrentUserId();
    const isOwner = loginUserId != null && loginUserId === post.sellerId;

    const editBtn = document.getElementById("editBtn");
    const deleteBtn = document.getElementById("deleteBtn");
    const favoriteBtn = document.getElementById("favoriteBtn");
    const aiBtn = document.getElementById("aiBtn");
    const visitorHint = document.getElementById("visitorHint");

    if (isOwner) {
        editBtn.classList.remove("d-none");
        deleteBtn.classList.remove("d-none");
    }

    if (loginUserId != null) {
        favoriteBtn.classList.remove("d-none");
        aiBtn.classList.remove("d-none");
        updateFavoriteBtn(post.isFavorited);
    } else {
        visitorHint.classList.remove("d-none");
    }
}

// refresh favorite button text and color
function updateFavoriteBtn(isFavorited) {
    const favoriteBtn = document.getElementById("favoriteBtn");
    if (isFavorited) {
        favoriteBtn.textContent = "♥ Favorited";
        favoriteBtn.classList.remove("btn-outline-primary");
        favoriteBtn.classList.add("btn-primary");
    } else {
        favoriteBtn.textContent = "♡ Favorite";
        favoriteBtn.classList.remove("btn-primary");
        favoriteBtn.classList.add("btn-outline-primary");
    }
}

// favorite or cancel favorite current post
async function toggleFavorite() {
    const postId = currentPost.postId;

    if (currentPost.isFavorited) {
        await requestWithToken(`${favoriteBase}/${postId}`, { method: "DELETE" });
        currentPost.isFavorited = false;
    } else {
        await requestWithToken(`${favoriteBase}/${postId}`, { method: "POST" });
        currentPost.isFavorited = true;
    }
    updateFavoriteBtn(currentPost.isFavorited);
}

// call ai assess mock interface, show result in card
async function runAiAssess() {
    const aiBtn = document.getElementById("aiBtn");
    const aiResultCard = document.getElementById("aiResultCard");
    const aiResultText = document.getElementById("aiResultText");

    aiBtn.disabled = true;
    aiBtn.textContent = "Evaluating...";

    const res = await requestWithToken(`${apiBase}/${currentPost.postId}/ai-assess`, { method: "POST" });
    const result = await res.text();

    aiResultText.textContent = result;
    aiResultCard.classList.remove("d-none");

    aiBtn.disabled = false;
    aiBtn.textContent = "🤖 AI Price Estimate";
}

// ---------- 自定义弹窗新增代码 ----------
const deleteModal = document.getElementById("deleteModal");

function openDeleteModal() {
    deleteModal.classList.remove("d-none");
}

function closeDeleteModal() {
    deleteModal.classList.add("d-none");
}

async function confirmDelete() {
    await requestWithToken(`${apiBase}/${currentPost.postId}`, { method: "DELETE" });
    closeDeleteModal();
    alert("Post deleted");
    window.location.href = "index.html";
}
// ---------------------------------------

// jump to publish page in edit mode
function goToEdit() {
    window.location.href = `publish.html?editId=${currentPost.postId}`;
}

// bind click events to buttons
function bindEvents() {
    document.getElementById("editBtn").onclick = goToEdit;
    document.getElementById("deleteBtn").onclick = openDeleteModal;
    document.getElementById("favoriteBtn").onclick = toggleFavorite;
    document.getElementById("aiBtn").onclick = runAiAssess;
    // 弹窗两个按钮绑定
    document.getElementById("cancelDeleteBtn").onclick = closeDeleteModal;
    document.getElementById("confirmDeleteBtn").onclick = confirmDelete;
    // 点击遮罩关闭弹窗
    deleteModal.onclick = (e) => {
        if (e.target === deleteModal) closeDeleteModal();
    }
}

// init page
window.addEventListener("load", () => {
    bindEvents();
    loadDetail();
});