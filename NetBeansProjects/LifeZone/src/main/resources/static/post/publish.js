const apiBase = "http://localhost:8080/api/post";
const uploadApi = "http://localhost:8080/api/upload";
const msgDom = document.getElementById("msg");
const form = document.getElementById("publishForm");
const postTypeSelect = document.getElementById("postType");
const priceInput = document.getElementById("price");
const imageFileInput = document.getElementById("imageFileInput");
const previewBox = document.getElementById("previewBox");
const imgPreview = document.getElementById("imgPreview");
const submitBtn = form.querySelector("button[type=submit]");

// read editId from url, e.g. publish.html?editId=9
function getEditId() {
    const params = new URLSearchParams(window.location.search);
    const idStr = params.get("editId");
    return idStr ? Number(idStr) : null;
}
const editId = getEditId();

let uploadedImageUrl = ""; // image url after new file upload
let oldImageUrl = "";       // saved image url, used in edit mode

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

    const res = await fetch(url, { ...options, headers });
    return res;
}

// show message
function showMsg(text, type) {
    msgDom.textContent = text;
    msgDom.className = "publish-msg " + type;
    setTimeout(() => {
        msgDom.className = "publish-msg";
    }, 2200);
}

// redirect unlogged user to login page
if (!isLogin()) {
    showMsg("Please login first", "error");
    setTimeout(() => {
        window.location.href = "../auth/login.html";
    }, 1200);
    throw new Error("not login");
}

document.getElementById("backBtn").onclick = () => {
    window.location.href = "index.html";
};

// switch page text by edit mode
function initEditModeText() {
    const headingEl = document.getElementById("formHeading");
    if (editId) {
        submitBtn.textContent = "Update";
        headingEl.textContent = "Edit Second-hand Item";
    } else {
        submitBtn.textContent = "Publish";
        headingEl.textContent = "Publish Second-hand Item";
    }
}

// load post data and fill form for edit mode
async function loadPostForEdit(postId) {
    try {
        const res = await requestWithToken(`${apiBase}/${postId}`);
        const post = await res.json();

        document.getElementById("title").value = post.title;
        document.getElementById("description").value = post.description;
        postTypeSelect.value = post.postType;
        document.getElementById("category").value = post.category;
        document.getElementById("timeTag").value = post.timeTag;

        if (post.price != null) {
            priceInput.value = post.price;
            priceInput.disabled = false;
        } else {
            priceInput.value = "";
            priceInput.disabled = true;
        }

        oldImageUrl = post.imageUrl || "";
        uploadedImageUrl = oldImageUrl;
        if (oldImageUrl) {
            previewBox.style.display = "block";
            imgPreview.src = oldImageUrl;
        }
    } catch (err) {
        showMsg("Fail to load post", "error");
        console.error(err);
    }
}

// disable price input for giveaway
postTypeSelect.addEventListener("change", () => {
    if (postTypeSelect.value === "GIVEAWAY") {
        priceInput.value = "";
        priceInput.disabled = true;
    } else {
        priceInput.disabled = false;
    }
});

// handle image upload
imageFileInput.addEventListener("change", async (e) => {
    const file = e.target.files[0];

    // no file selected, keep old image in edit mode
    if (!file) {
        uploadedImageUrl = oldImageUrl;
        if (oldImageUrl) {
            previewBox.style.display = "block";
            imgPreview.src = oldImageUrl;
        } else {
            previewBox.style.display = "none";
        }
        return;
    }

    const reader = new FileReader();
    reader.onload = (ev) => {
        imgPreview.src = ev.target.result;
        previewBox.style.display = "block";
    };
    reader.readAsDataURL(file);

    const formData = new FormData();
    formData.append("file", file);
    try {
        const res = await requestWithToken(uploadApi, {
            method: "POST",
            body: formData
        });
        let data;
        try {
            data = await res.json();
        } catch {
            data = {};
        }
        if (res.ok) {
            uploadedImageUrl = data.url;
            showMsg("Image uploaded successfully", "success");
        } else {
            showMsg("Image upload failed", "error");
            console.log("upload fail status:", res.status);
        }
    } catch (err) {
        showMsg("Upload request error", "error");
        console.error(err);
    }
});

// handle form submit
form.addEventListener("submit", async (e) => {
    e.preventDefault();
    msgDom.textContent = "";
    submitBtn.disabled = true;

    const payload = {
        title: document.getElementById("title").value.trim(),
        description: document.getElementById("description").value.trim(),
        postType: postTypeSelect.value,
        category: document.getElementById("category").value,
        price: priceInput.value ? Number(priceInput.value) : null,
        timeTag: document.getElementById("timeTag").value,
        imageUrl: uploadedImageUrl
    };

    try {
        let res;
        if (editId) {
            res = await requestWithToken(`${apiBase}/${editId}`, {
                method: "PUT",
                body: JSON.stringify(payload)
            });
        } else {
            res = await requestWithToken(apiBase, {
                method: "POST",
                body: JSON.stringify(payload)
            });
        }

        let data;
        try {
            data = await res.json();
        } catch {
            data = {};
        }

        if (res.ok) {
            showMsg(editId ? "Post updated!" : "Post published!", "success");
            form.reset();
            uploadedImageUrl = "";
            oldImageUrl = "";
            previewBox.style.display = "none";
            setTimeout(() => window.location.href = "index.html", 1500);
        } else {
            showMsg(data.message || data.msg || "Save failed", "error");
            console.log("save fail status:", res.status);
        }
    } catch (err) {
        showMsg("Network error", "error");
        console.error(err);
    } finally {
        submitBtn.disabled = false;
    }
});

// init
window.addEventListener("load", async () => {
    initEditModeText();
    if (editId) {
        await loadPostForEdit(editId);
    }
});