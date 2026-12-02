const user = () => JSON.parse(localStorage.getItem("user") || "null");

async function loadCurrentUser() {
    const loginLink = document.getElementById("loginLink");
    const adminLink = document.getElementById("adminLink");
    const logoutButton = document.getElementById("logoutButton");
    try {
        const response = await fetch("/api/auth/me");
        if (!response.ok) throw new Error("Not signed in");
        const current = await response.json();
        localStorage.setItem("user", JSON.stringify(current));
        if (loginLink) { loginLink.textContent = current.name || "Account"; loginLink.href = "/orders.html"; }
        if (adminLink) adminLink.hidden = !["ADMIN", "HEAD_ADMIN"].includes(current.role);
        if (logoutButton) logoutButton.hidden = false;
        return current;
    } catch {
        localStorage.removeItem("user");
        if (loginLink) { loginLink.textContent = "Login"; loginLink.href = "/login.html"; }
        if (adminLink) adminLink.hidden = true;
        if (logoutButton) logoutButton.hidden = true;
        return null;
    }
}

async function logout() {
    await fetch("/api/auth/logout", {method:"POST"});
    localStorage.removeItem("user");
    location.href = "/";
}

async function loadProducts() {
    const search = document.getElementById("search")?.value || "";
    const category = document.getElementById("category")?.value || "";
    const response = await fetch(`/api/products?search=${encodeURIComponent(search)}&category=${encodeURIComponent(category)}`);
    const products = await response.json();
    const box = document.getElementById("products");
    if (!box) return;
    box.innerHTML = products.map(p => `<article class="card"><img src="${p.imageUrl || 'https://via.placeholder.com/600x400?text=Product'}" alt="${p.name}"><div class="card-body"><p class="muted">${p.category || 'General'}</p><h3>${p.name}</h3><p class="muted">${p.description || ''}</p><div class="price">₹${Number(p.price).toLocaleString('en-IN')}</div><p class="muted">Stock: ${p.stock}</p><button onclick="addToCart(${p.id})" ${p.stock < 1 ? "disabled" : ""}>${p.stock < 1 ? "Out of stock" : "Add to Cart"}</button></div></article>`).join("");
}

async function addToCart(productId) {
    const current = await loadCurrentUser();
    if (!current) { location.href = "/login.html"; return; }
    if (current.role !== "CUSTOMER") { alert("Admin accounts cannot purchase. Sign in with a customer account to shop."); return; }
    const response = await fetch(`/api/cart/${current.id}/add`, {method:"POST", headers:{"Content-Type":"application/json"}, body:JSON.stringify({productId, quantity:1})});
    const data = await response.json();
    if (!response.ok) { alert(data.message || "Could not add product"); return; }
    alert("Added to cart"); updateCartCount();
}

async function updateCartCount() {
    const current = user(); const count = document.getElementById("cartCount");
    if (!count || !current || current.role !== "CUSTOMER") return;
    const response = await fetch(`/api/cart/${current.id}`); if (!response.ok) return;
    const items = await response.json(); count.textContent = items.reduce((sum, item) => sum + item.quantity, 0);
}

async function loadCart() {
    const current = await loadCurrentUser(); const box = document.getElementById("cart");
    if (!current) { box.innerHTML = '<p>Please <a href="/login.html">login</a> to view your cart.</p>'; document.getElementById("checkout").style.display = "none"; return; }
    if (current.role !== "CUSTOMER") { box.textContent = "Admin accounts cannot use the customer cart. Sign in with a customer account to purchase."; document.getElementById("checkout").style.display = "none"; return; }
    try {
        const response = await fetch(`/api/cart/${current.id}`); if (!response.ok) throw new Error("Could not load your cart. Please refresh and try again.");
        const items = await response.json();
        if (!items.length) { box.innerHTML = "<p>Your cart is empty.</p>"; document.getElementById("cartTotal").textContent = ""; document.getElementById("checkout").style.display = "none"; return; }
        document.getElementById("checkout").style.display = ""; let total = 0;
        box.innerHTML = items.map(item => { const line = item.product.price * item.quantity; total += line; return `<div class="cart-row"><div><strong>${item.product.name}</strong><div class="muted">₹${item.product.price} × ${item.quantity}</div></div><div><strong>₹${line.toLocaleString('en-IN')}</strong><button onclick="removeCartItem(${item.id})">Remove</button></div></div>`; }).join("");
        document.getElementById("cartTotal").textContent = `Total: ₹${total.toLocaleString('en-IN')}`;
    } catch (error) { box.textContent = error.message || "Could not load your cart."; }
}

async function removeCartItem(id) {
    const response = await fetch(`/api/cart/item/${id}`, {method:"DELETE"});
    if (!response.ok) { alert("Could not remove this item. Please try again."); return; }
    await loadCart(); updateCartCount();
}

async function checkout() {
    const current = await loadCurrentUser();
    if (!current) { location.href = "/login.html"; return; }
    if (current.role !== "CUSTOMER") { alert("Admin accounts cannot place customer orders."); return; }
    const button = document.getElementById("checkout");
    if (button) { if (button.disabled) return; button.disabled = true; button.textContent = "Placing order…"; }
    try {
        const response = await fetch(`/api/orders/checkout/${current.id}`, {method:"POST"});
        const body = await response.text(); let data = {};
        if (body) { try { data = JSON.parse(body); } catch { data = {message:body}; } }
        if (!response.ok) throw new Error(data.message || data.detail || "Checkout failed. Please check your cart and try again.");
        alert(`Order #${data.id} placed successfully!`); location.href = "/orders.html";
    } catch (error) { alert(error.message || "Could not place your order. Please try again."); if (button) { button.disabled = false; button.textContent = "Place Order"; } }
}

async function loadOrders() {
    const current = await loadCurrentUser(); const box = document.getElementById("orders");
    if (!current) { box.innerHTML = '<p>Please <a href="/login.html">login</a> to view orders.</p>'; return; }
    const response = await fetch(`/api/orders/user/${current.id}`);
    if (!response.ok) { box.textContent = "Could not load orders."; return; }
    const orders = await response.json();
    if (!orders.length) { box.innerHTML = "<p>No orders yet.</p>"; return; }
    box.innerHTML = orders.map(order => `<div class="order"><div><strong>Order #${order.id}</strong><p class="muted">${new Date(order.createdAt).toLocaleString()}</p></div><div><strong>₹${Number(order.totalAmount).toLocaleString('en-IN')}</strong><span class="status">${order.status}</span></div></div>`).join("");
}

async function checkAdminAccess() {
    const current = await loadCurrentUser();
    const allowed = current && ["ADMIN", "HEAD_ADMIN"].includes(current.role);
    const content = document.getElementById("adminContent"); const denied = document.getElementById("accessDenied");
    if (content) content.hidden = !allowed; if (denied) denied.hidden = !!allowed;
    if (!allowed) return;
    const isHead = current.role === "HEAD_ADMIN";
    document.getElementById("headAdminDashboard").hidden = !isHead;
    document.getElementById("headAdminTools").hidden = !isHead;
    document.getElementById("dashboardTitle").textContent = isHead ? "Head-admin dashboard" : "Seller workspace";
    await loadAdminProducts();
    if (isHead) {
        const dateInput = document.getElementById("reportDate");
        dateInput.value = new Date().toISOString().slice(0, 10);
        dateInput.addEventListener("change", loadHeadDashboard);
        await loadHeadDashboard();
    }
}

async function loadHeadDashboard() {
    const date = document.getElementById("reportDate").value;
    const response = await fetch(`/api/admin/dashboard?date=${encodeURIComponent(date)}`);
    const box = document.getElementById("dashboardStats");
    if (!response.ok) { box.textContent = "Could not load dashboard data."; return; }
    const data = await response.json();
    box.innerHTML = [
        ["Customers", data.customerCount], ["Approved sellers", data.sellerCount],
        ["Products", data.productCount], ["All-time orders", data.orderCount],
        [`Orders on ${data.date}`, data.todayOrderCount],
        ["Revenue on selected day", `₹${Number(data.todayRevenue).toLocaleString('en-IN')}`],
        ["All-time recorded revenue", `₹${Number(data.totalRevenue).toLocaleString('en-IN')}`]
    ].map(([label, value]) => `<article class="card"><div class="card-body"><p class="muted">${label}</p><h2>${value}</h2></div></article>`).join("");

    const sellerList = document.getElementById("sellerList");
    sellerList.innerHTML = data.sellers.length ? data.sellers.map(s => `<div class="cart-row"><div><strong>${s.name}</strong><div class="muted">${s.email}</div></div><div>${s.productCount} products</div></div>`).join("") : "<p>No approved sellers yet.</p>";
    const ordersBox = document.getElementById("dailyOrders");
    ordersBox.innerHTML = data.todayOrders.length ? data.todayOrders.map(order => `<article class="order"><div><strong>Order #${order.id} — ${order.customerName}</strong><p class="muted">${order.customerEmail} · ${new Date(order.createdAt).toLocaleString()}</p><p>${order.items.map(item => `${item.product} × ${item.quantity} (seller: ${item.sellerName}${item.sellerEmail ? `, ${item.sellerEmail}` : ""})`).join("; ")}</p></div><div><strong>₹${Number(order.totalAmount).toLocaleString('en-IN')}</strong><span class="status">${order.status}</span></div></article>`).join("") : "<p>No orders for this date.</p>";
}

async function loadAdminProducts() {
    const box = document.getElementById("adminProducts"); if (!box) return;
    const response = await fetch("/api/products/manage");
    if (!response.ok) { box.textContent = "Could not load your products."; return; }
    const products = await response.json();
    box.innerHTML = products.map(p => `<article class="card"><img src="${p.imageUrl || 'https://via.placeholder.com/600x400?text=Product'}"><div class="card-body"><h3>${p.name}</h3><p>₹${p.price} | Stock: ${p.stock}</p><button onclick="deleteProduct(${p.id})">Delete</button></div></article>`).join("");
}

async function deleteProduct(id) {
    if (!confirm("Delete this product?")) return;
    const response = await fetch(`/api/products/${id}`, {method:"DELETE"});
    if (response.ok) await loadAdminProducts(); else alert("Could not delete product");
}

const productForm = document.getElementById("productForm");
if (productForm) productForm.addEventListener("submit", async event => {
    event.preventDefault();
    const response = await fetch("/api/products", {method:"POST", headers:{"Content-Type":"application/json"}, body:JSON.stringify({name:document.getElementById("pname").value, price:Number(document.getElementById("price").value), stock:Number(document.getElementById("stock").value), category:document.getElementById("category").value, imageUrl:document.getElementById("imageUrl").value, description:document.getElementById("description").value})});
    if (!response.ok) { const data = await response.json(); alert(data.message || "Could not create product"); return; }
    productForm.reset(); await loadAdminProducts(); await loadProducts(); alert("Product added and visible in the store");
});

const sellerForm = document.getElementById("sellerForm");
if (sellerForm) sellerForm.addEventListener("submit", async event => {
    event.preventDefault();
    const response = await fetch("/api/admin/sellers", {method:"POST", headers:{"Content-Type":"application/json"}, body:JSON.stringify({email:document.getElementById("sellerEmail").value})});
    const result = await response.json();
    document.getElementById("adminMessage").textContent = result.message || (response.ok ? "Access granted" : "Could not grant access");
    if (response.ok) { sellerForm.reset(); await loadHeadDashboard(); }
});

loadProducts();
loadCurrentUser().then(updateCartCount);
