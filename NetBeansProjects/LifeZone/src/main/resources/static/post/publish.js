/------ Global Variables & Config ----/
const apiBase = "http://localhost:8080/api/post";
const uploadApi = "http://localhost:8080/api/upload";
const msgDom = document.getElementById("msg");
const form = document.getElementById("publishForm");
const postTypeSelect = document.getElementById("postType");
const priceInput = document.getElementById("price");
const imageFileInput = document.getElementById("imageFileInput");
const previewBox = document.getElementById("previewBox");
const submitBtn = form.querySelector("button[type=submit]");

let uploadedImageList = []; // store image objects: {url, msg}
let oldImageUrl = "";       // saved image urls, used in edit mode

/------ Auth & Request Utilities ----/
// read editId from url
function getEditId() {
    const params = new URLSearchParams(window.location.search);
    const idStr = params.get("editId");
    return idStr ? Number(idStr) : null;
}
const editId = getEditId();

// check login status
function isLogin() {
    const token = localStorage.getItem("token");
    return token && token.trim() !== "";
}

// send request with bearer token
async function requestWithToken(url, options = {}) {
    const token = localStorage.getItem("token");
    const headers = { ...options.headers };

    // don't set json content-type if body is FormData
    if (!options.body || !(options.body instanceof FormData)) {
        headers["Content-Type"] = "application/json";
    }

    if (token) {
        headers["Authorization"] = "Bearer " + token;
    }

    const res = await fetch(url, { ...options, headers });
    return res;
}

// show message box
function showMsg(text, type) {
    msgDom.textContent = text;
    msgDom.className = "publish-msg " + type;
    setTimeout(() => {
        msgDom.className = "publish-msg";
    }, 2200);
}

// redirect unlogged user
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

/------ Page Initialization ----/
// switch page text by edit mode
function initEditModeText() {
    const headingEl = document.getElementById("formHeading");
    if (editId) {
        submitBtn.textContent = "Update";
        headingEl.textContent = "Edit Item";
    } else {
        submitBtn.textContent = "Publish";
        headingEl.textContent = "Publish Item";
    }
}

/------ Image Preview & Drag-and-Drop ----/
let dragIndex = null;

// render preview + bind drag & drop, remove events
function renderPreview(imageList) {
    const container = document.getElementById("previewBox");
    container.innerHTML = "";

    imageList.forEach((item, index) => {
        const card = document.createElement("div");
        card.className = "preview-card";
        card.draggable = true;
        card.dataset.index = index;

        // Always force display the image url, no matter what the message is
        card.innerHTML = `
            <img src="${item.url}" alt="preview" onerror="this.src='https://via.placeholder.com/100?text=Load+Error'">
            <button class="remove-btn" data-index="${index}">×</button>
        `;

        bindDragEvents(card);

        // remove button click
        card.querySelector(".remove-btn").onclick = (e) => {
            e.stopPropagation(); // prevent drag trigger
            uploadedImageList.splice(index, 1);
            renderPreview(uploadedImageList);
        };

        container.appendChild(card);
    });
}

// drag & drop logic for sorting
function bindDragEvents(card) {
    card.addEventListener("dragstart", (e) => {
        dragIndex = Number(card.dataset.index);
        card.classList.add("dragging");
        e.dataTransfer.effectAllowed = "move";
        // MUST setData to allow drag in Chrome/Firefox
        e.dataTransfer.setData("text/plain", dragIndex); 
    });
    
    card.addEventListener("dragover", (e) => {
        e.preventDefault(); // MUST preventDefault to allow drop
        card.classList.add("drag-over");
    });
    
    card.addEventListener("dragleave", () => {
        card.classList.remove("drag-over");
    });
    
    card.addEventListener("drop", (e) => {
        e.preventDefault();
        card.classList.remove("drag-over");
        const dropIndex = Number(card.dataset.index);
        if (dragIndex === null || dragIndex === dropIndex) return;

        // swap array positions
        const moved = uploadedImageList[dragIndex];
        uploadedImageList.splice(dragIndex, 1);
        uploadedImageList.splice(dropIndex, 0, moved);

        renderPreview(uploadedImageList);
    });
    
    card.addEventListener("dragend", () => {
        card.classList.remove("dragging");
        dragIndex = null;
    });
}

// convert array to comma-separated string for backend
function getImageUrlString(list) {
    return list.map(x => x.url).join(",");
}

/------ Edit Mode: Load Existing Post Data ----/
async function loadPostForEdit(postId) {
    try {
        const res = await requestWithToken(`${apiBase}/${postId}`);
        const post = await res.json();

        document.getElementById("title").value = post.title;

        // extract auto-appended location and contact from description
        let rawDesc = post.description || "";
        let cleanDesc = rawDesc;
        let location = "";
        let contact = "";

        const locMatch = rawDesc.match(/\n\nPickup Location: (.*)/);
        if (locMatch) {
            location = locMatch[1].split('\n')[0];
            cleanDesc = cleanDesc.replace(/\n\nPickup Location: (.*)/, "");
        }
        const conMatch = rawDesc.match(/\nContact Info: (.*)/);
        if (conMatch) {
            contact = conMatch[1].split('\n')[0];
            cleanDesc = cleanDesc.replace(/\nContact Info: (.*)/, "");
        }

        document.getElementById("description").value = cleanDesc;
        document.getElementById("pickupLocation").value = location;
        document.getElementById("contactInfo").value = contact;

        postTypeSelect.value = post.postType;
        document.getElementById("category").value = post.category;
        document.getElementById("timeTag").value = post.timeTag;

        priceInput.disabled = post.postType === "GIVEAWAY";
        priceInput.value = post.price != null ? post.price : "";

        oldImageUrl = post.imageUrl || "";
        // old images don't have backend msg, mark as normal
        uploadedImageList = oldImageUrl.split(",").filter(u => u.trim() !== "").map(url => ({ url, msg: "success" }));
        renderPreview(uploadedImageList);
    } catch (err) {
        showMsg("Fail to load post", "error");
        console.error(err);
    }
}

/------ Form Interactions & Upload ----/
// disable price input if giveaway
postTypeSelect.addEventListener("change", () => {
    if (postTypeSelect.value === "GIVEAWAY") {
        priceInput.value = "";
        priceInput.disabled = true;
    } else {
        priceInput.disabled = false;
    }
});

// upload images one by one
imageFileInput.addEventListener("change", async (e) => {
    let files = Array.from(e.target.files);
    if (files.length === 0) return;

    imageFileInput.disabled = true;
    document.getElementById("file-name").textContent = "Uploading... please wait";

    let successCount = 0;
    let failCount = 0;
    const newImageItems = [];

    for (const file of files) {
        const formData = new FormData();
        formData.append("file", file);

        try {
            const res = await requestWithToken(uploadApi, {
                method: "POST",
                body: formData
            });

            if (!res.ok) throw new Error(`Status ${res.status}`);

            let data;
            try { data = await res.json(); } catch (e) { throw new Error("Invalid JSON"); }

            if (data.url) {
                // add host prefix if path is relative
                let finalUrl = data.url;
                if (!finalUrl.startsWith("http")) {
                    finalUrl = "http://localhost:8080" + (finalUrl.startsWith("/") ? "" : "/") + finalUrl;
                }
                newImageItems.push({ url: finalUrl, msg: data.message });
                successCount++;
            } else {
                failCount++;
            }
        } catch (err) {
            failCount++;
            console.error("Upload error detail:", err);
        }
    }

    // combine existing list + newly uploaded
    uploadedImageList = [...uploadedImageList, ...newImageItems];
    renderPreview(uploadedImageList);

    if (failCount > 0) {
        showMsg(`Uploaded ${successCount}, failed ${failCount}`, "error");
    } else {
        showMsg(`Added ${successCount} image(s)`, "success");
    }

    imageFileInput.disabled = false;
    imageFileInput.value = ""; // clear to allow re-select
});

/------ Form Submit ----/
form.addEventListener("submit", async (e) => {
    e.preventDefault();
    msgDom.textContent = "";
    submitBtn.disabled = true;

    const rawDesc = document.getElementById("description").value.trim();
    const locationVal = document.getElementById("pickupLocation").value.trim();
    const contactVal = document.getElementById("contactInfo").value.trim();

    // append location and contact to description
    let finalDesc = rawDesc + `\n\nPickup Location: ${locationVal}\nContact Info: ${contactVal}`;

    const payload = {
        title: document.getElementById("title").value.trim(),
        description: finalDesc,
        postType: postTypeSelect.value,
        category: document.getElementById("category").value,
        price: priceInput.value ? Number(priceInput.value) : null,
        timeTag: document.getElementById("timeTag").value,
        imageUrl: getImageUrlString(uploadedImageList)
    };

    try {
        let res = await requestWithToken(editId ? `${apiBase}/${editId}` : apiBase, {
            method: editId ? "PUT" : "POST",
            body: JSON.stringify(payload)
        });

        let data = {};
        try { data = await res.json(); } catch {}

        if (res.ok) {
            showMsg(editId ? "Post updated!" : "Post published!", "success");
            form.reset();
            uploadedImageList = [];
            oldImageUrl = "";
            renderPreview(uploadedImageList);
            setTimeout(() => window.location.href = "index.html", 1500);
        } else {
            showMsg(data.message || data.msg || "Save failed", "error");
        }
    } catch (err) {
        showMsg("Network error", "error");
        console.error(err);
    } finally {
        submitBtn.disabled = false;
    }
});

/------ Page Load ----/
window.addEventListener("load", async () => {
    initEditModeText();
    if (editId) await loadPostForEdit(editId);
});