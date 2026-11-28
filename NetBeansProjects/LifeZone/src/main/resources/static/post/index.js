/------ Basic Setup ----/
const apiBase = "http://localhost:8080/api/post";
const postListDom = document.getElementById("postList");
let allPosts = []; // save posts for search

/------ Login Help ----/
// check if user is logged in
function isLogin() {
    const token = localStorage.getItem("token");
    return token && token.trim() !== "";
}

// remove token and go to login
function logout() {
    localStorage.removeItem("token");
    initNav();
}

/------ Text Help ----/
// cut long text to fit the card
function truncateText(text, maxChar = 45) {
    if (!text) return "";
    if (text.length <= maxChar) return text;
    return text.slice(0, maxChar) + "...";
}

/------ Load and Search ----/
// get posts from backend
async function loadPosts() {
    const res = await requestWithToken(apiBase, { method: "GET" });
    allPosts = await res.json();
    renderPosts(filterPosts());
}

// filter posts by search bar and dropdowns
function filterPosts() {
    const keyword = document.getElementById("searchInput").value.trim().toLowerCase();
    const category = document.getElementById("categoryFilter").value;
    const timeTag = document.getElementById("timeTagFilter").value;

    return allPosts.filter(post => {
        const matchKeyword = !keyword
            || (post.title + " " + post.description).toLowerCase().includes(keyword);
        // ignore upper/lower case
        const matchCategory = !category
            || (post.category || "").toLowerCase() === category.toLowerCase();
        const matchTag = !timeTag
            || (post.timeTag || "") === timeTag;
        return matchKeyword && matchCategory && matchTag;
    });
}

/------ Show on Page ----/
// draw post cards on the page
function renderPosts(posts) {
    postListDom.innerHTML = "";

    if (posts.length === 0) {
        postListDom.innerHTML = `<p class="text-muted">No posts found.</p>`;
        return;
    }

    posts.forEach(post => {      
        let imgSrc = post.imageUrl 
            ? post.imageUrl.split(",")[0] 
            : "https://via.placeholder.com/300x180?text=No+Image";

        const shortDesc = truncateText(post.description, 45);

        // check price (null means free)
        let priceHtml;
        if (post.price != null) {
            priceHtml = `<p class="fw-bold text-success fs-5 mb-1">€${Number(post.price).toFixed(2)}</p>`;
        } else {
            priceHtml = `<p class="fw-bold text-success fs-5 mb-1">Free</p>`;
        }

        postListDom.innerHTML += `
            <div class="col-lg-3 col-md-4 col-sm-6 col-12 d-flex">
                <a href="detail.html?id=${post.id}" class="text-decoration-none text-dark w-100">
                    <div class="post-card bg-white p-3 rounded-3 shadow-sm h-100 d-flex flex-column">
                        <img src="${imgSrc}" class="w-100 rounded-2" style="height:180px;object-fit:cover;">
                        ${priceHtml}
                        <h3 class="mt-3 fs-6 fw-bold">${post.title}</h3>
                        <p class="text-muted small desc-clamp flex-grow-1">${shortDesc}</p>
                        <p class="small text-secondary mb-1">By ${post.username}</p>
                        <span class="badge bg-success-subtle text-success">${post.timeTag}</span>  
                    </div>
                </a>
            </div>
        `;
    });
}

/------ Click Events ----/
// do search when typing
function searchPosts() {
    renderPosts(filterPosts());
}

// do search when changing dropdowns
document.getElementById("categoryFilter").onchange = searchPosts;
document.getElementById("timeTagFilter").onchange = searchPosts;

/------ Top Menu ----/
// show or hide buttons based on login status
function initNav() {
    const loginLink = document.getElementById("loginLink");
    const registerLink = document.getElementById("registerLink");
    const publishLink = document.getElementById("publishLink");
    const profileLink = document.getElementById("profileLink");
    const logoutBtn = document.getElementById("logoutBtn");

    if (isLogin()) {
        loginLink.classList.add("d-none");
        registerLink.classList.add("d-none");
        publishLink.classList.remove("d-none");
        profileLink.classList.remove("d-none"); // show profile
        logoutBtn.classList.remove("d-none");
        logoutBtn.onclick = logout;
    } else {
        loginLink.classList.remove("d-none");
        registerLink.classList.remove("d-none");
        publishLink.classList.add("d-none");
        profileLink.classList.add("d-none"); // hide profile
        logoutBtn.classList.add("d-none");
    }
}

/------ Start ----/
window.addEventListener("load", () => {
    initNav();
    loadPosts();
});