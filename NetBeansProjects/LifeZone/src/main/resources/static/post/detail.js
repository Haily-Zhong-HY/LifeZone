const apiBase = "http://localhost:8080/api/post";
const favoriteBase = "http://localhost:8080/api/favorite";
let currentPost = null; // store current post data after load
let allImageList = [];
let activeImgIndex = 0;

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
        const payload = JSON.parse(atob(token.split(".")[1])); // decode middle part of JWT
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
    if (token) headers["Authorization"] = "Bearer " + token; // send token so backend knows who is asking

    const res = await fetch(`${apiBase}/${postId}`, { headers });
    currentPost = await res.json();

    renderDetail(currentPost);
}

// make image src usable: handle relative upload path and empty value
function resolveImageSrc(imageUrl) {
    if (!imageUrl) return "https://via.placeholder.com/600x400?text=No+Image";
    // relative path from uploads folder -> add backend host
    if (imageUrl.startsWith("uploads/") || imageUrl.startsWith("/uploads/")) {
        const path = imageUrl.startsWith("/") ? imageUrl : "/" + imageUrl;
        return "http://localhost:8080" + path;
    }
    return imageUrl;
}

// switch to selected image
function switchImage(index) {
    activeImgIndex = index;
    document.getElementById("postImage").src = resolveImageSrc(allImageList[activeImgIndex]);
    renderThumbnails();
}

// render thumbnail list
function renderThumbnails() {
    const thumbBox = document.getElementById("thumbList");
    thumbBox.innerHTML = "";
    allImageList.forEach((imgUrl, idx) => {
        const thumb = document.createElement("img");
        thumb.src = resolveImageSrc(imgUrl);
        thumb.className = idx === activeImgIndex ? "thumb active" : "thumb";
        thumb.onclick = () => switchImage(idx);
        thumbBox.appendChild(thumb);
    })
}

// fill page inputs and text with post data
function renderDetail(post) {
    // split all images
    allImageList = post.imageUrl ? post.imageUrl.split(",") : [];
    activeImgIndex = 0;
    if (allImageList.length > 0) {
        document.getElementById("postImage").src = resolveImageSrc(allImageList[0]);
    } else {
        document.getElementById("postImage").src = resolveImageSrc("");
    }
    renderThumbnails();

    document.getElementById("postTitle").textContent = post.title;
    document.getElementById("postDescription").textContent = post.description;
    document.getElementById("postCategory").textContent = post.category;
    document.getElementById("postTimeTag").textContent = post.timeTag;
    document.getElementById("sellerName").textContent = post.sellerName || "Unknown";
    document.getElementById("postType").textContent = getPostTypeLabel(post.postType);

    if (post.price == null) {
        document.getElementById("postPrice").textContent = "Free"; // no price = giveaway
    } else {
        document.getElementById("postPrice").textContent = "€" + post.price;
    }

    if (post.createdAt) {
        document.getElementById("createdAt").textContent = "Posted: " + post.createdAt.split("T")[0]; // keep date only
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
        editBtn.classList.remove("d-none");   // owner can edit
        deleteBtn.classList.remove("d-none"); // owner can delete
    }

    if (loginUserId != null) {
        favoriteBtn.classList.remove("d-none"); // logged in can favorite
        aiBtn.classList.remove("d-none");       // logged in can use AI assess
        updateFavoriteBtn(post.isFavorited);
    } else {
        visitorHint.classList.remove("d-none"); // not logged in -> show hint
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
        await requestWithToken(`${favoriteBase}/${postId}`, { method: "DELETE" }); // unfavorite
        currentPost.isFavorited = false;
    } else {
        await requestWithToken(`${favoriteBase}/${postId}`, { method: "POST" });   // favorite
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
    try {
        const res = await requestWithToken(`http://localhost:8080/api/ai/assess/${currentPost.postId}`, {
            method: "POST"
        });
        if (!res.ok) throw new Error("AI assess failed");
        const result = await res.text();
        aiResultText.textContent = result;
        aiResultCard.classList.remove("d-none");
    } catch (err) {
        console.error(err);
        showCustomAlert("AI price estimate failed");
    } finally {
        aiBtn.disabled = false;
        aiBtn.textContent = "🤖 AI Price Estimate";
    }
}

// ---------- custom delete popup ----------
const deleteModal = document.getElementById("deleteModal");

function openDeleteModal() {
    deleteModal.classList.remove("d-none");
}

function closeDeleteModal() {
    deleteModal.classList.add("d-none");
}

function showCustomAlert(text) {
    const overlay = document.getElementById("customAlertModal");
    const txt = document.getElementById("alertText");
    const okBtn = document.getElementById("alertOkBtn");
    txt.textContent = text;
    overlay.classList.add("show");

    okBtn.onclick = () => {
        overlay.classList.remove("show");
    }
}


async function confirmDelete() {
    await requestWithToken(`${apiBase}/${currentPost.postId}`, { method: "DELETE" });
    closeDeleteModal();
    showCustomAlert("Post deleted");
    window.location.href = "index.html"; // back to list after delete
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
    // popup buttons
    document.getElementById("cancelDeleteBtn").onclick = closeDeleteModal;
    document.getElementById("confirmDeleteBtn").onclick = confirmDelete;
    // click on backdrop closes popup
    deleteModal.onclick = (e) => {
        if (e.target === deleteModal) closeDeleteModal();
    }
}

// init page
window.addEventListener("load", () => {
    bindEvents();
    loadDetail();
});