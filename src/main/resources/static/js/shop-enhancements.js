(() => {
    const escapeHtml = value => String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    })[char]);

    const imageUrl = value => {
        const url = String(value || "").trim();
        return /^(https?:\/\/|\/)/i.test(url) ? url : "https://via.placeholder.com/600x400?text=Product";
    };

    const money = value => `₹${Number(value || 0).toLocaleString("en-IN", {minimumFractionDigits: 2, maximumFractionDigits: 2})}`;
    const quantities = new Map();

    function setQuantity(id, next, max) {
        const quantity = Math.min(Math.max(1, Number(next) || 1), Math.max(1, Number(max) || 1));
        quantities.set(String(id), quantity);
        document.querySelectorAll(`[data-quantity-for="${id}"]`).forEach(node => { node.textContent = quantity; });
        document.querySelectorAll(`[data-add-id="${id}"]`).forEach(button => { button.disabled = Number(max) < 1; });
    }

    function ensureProductDialog() {
        if (document.getElementById("productDialog")) return;
        const dialog = document.createElement("dialog");
        dialog.id = "productDialog";
        dialog.className = "product-dialog";
        dialog.innerHTML = '<button class="dialog-close" type="button" aria-label="Close product details">×</button><div id="productDetails"></div>';
        document.body.appendChild(dialog);
        dialog.querySelector(".dialog-close").addEventListener("click", () => dialog.close());
        dialog.addEventListener("click", event => {
            if (event.target === dialog) dialog.close();
        });
    }

    function showToast(message) {
        let toast = document.getElementById("shopToast");
        if (!toast) {
            toast = document.createElement("div");
            toast.id = "shopToast";
            toast.className = "shop-toast";
            toast.setAttribute("role", "status");
            document.body.appendChild(toast);
        }
        toast.textContent = message;
        toast.classList.add("visible");
        clearTimeout(showToast.timeout);
        showToast.timeout = setTimeout(() => toast.classList.remove("visible"), 2600);
    }

    async function addSelectedToCart(productId, quantity) {
        const current = await loadCurrentUser();
        if (!current) {
            location.href = "/login.html";
            return false;
        }
        if (current.role !== "CUSTOMER") {
            showToast("Admin accounts cannot purchase. Sign in with a customer account to shop.");
            return false;
        }
        const response = await fetch(`/api/cart/${current.id}/add`, {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({productId: Number(productId), quantity: Number(quantity)})
        });
        let data = {};
        try { data = await response.json(); } catch { /* The API may return no body. */ }
        if (!response.ok) {
            showToast(data.message || data.detail || "Could not add product. Check the available stock.");
            return false;
        }
        await updateCartCount();
        showToast("Added to your cart");
        return true;
    }

    window.loadProducts = async function loadProductsEnhanced() {
        const box = document.getElementById("products");
        if (!box) return;
        const search = document.getElementById("search")?.value || "";
        const category = document.getElementById("category")?.value || "";
        box.innerHTML = '<p class="shop-loading">Loading products…</p>';
        try {
            const response = await fetch(`/api/products?search=${encodeURIComponent(search)}&category=${encodeURIComponent(category)}`);
            if (!response.ok) throw new Error("Could not load products. Please try again.");
            const products = await response.json();
            if (!products.length) {
                box.innerHTML = '<div class="shop-empty"><h2>No products found</h2><p>Try a different search or category.</p></div>';
                return;
            }
            box.innerHTML = products.map(product => {
                const id = Number(product.id);
                const stock = Math.max(0, Number(product.stock) || 0);
                setQuantity(id, 1, stock);
                return `<article class="card product-card" data-product-id="${id}" tabindex="0" role="button" aria-label="View ${escapeHtml(product.name)} details">
                    <img class="product-image" src="${escapeHtml(imageUrl(product.imageUrl))}" alt="${escapeHtml(product.name)}" loading="lazy">
                    <div class="card-body">
                        <p class="muted">${escapeHtml(product.category || "Featured product")}</p>
                        <h3>${escapeHtml(product.name)}</h3>
                        <p class="product-price">${money(product.price)}</p>
                        <p class="stock-note ${stock ? "in-stock" : "out-of-stock"}">${stock ? `${stock} in stock` : "Out of stock"}</p>
                        <div class="product-actions" data-no-open>
                            <div class="quantity-picker" aria-label="Choose quantity">
                                <button type="button" data-step="-1" data-id="${id}" data-max="${stock}" aria-label="Decrease quantity" ${stock < 1 ? "disabled" : ""}>−</button>
                                <span data-quantity-for="${id}">1</span>
                                <button type="button" data-step="1" data-id="${id}" data-max="${stock}" aria-label="Increase quantity" ${stock < 1 ? "disabled" : ""}>+</button>
                            </div>
                            <button class="primary-button" type="button" data-add-id="${id}" ${stock < 1 ? "disabled" : ""}>Add to cart</button>
                        </div>
                        <button class="details-link" type="button" data-detail-id="${id}">View product details</button>
                    </div>
                </article>`;
            }).join("");
        } catch (error) {
            box.innerHTML = `<div class="shop-empty"><p>${escapeHtml(error.message || "Could not load products.")}</p></div>`;
        }
    };

    async function openProductDetails(id) {
        ensureProductDialog();
        const dialog = document.getElementById("productDialog");
        const details = document.getElementById("productDetails");
        details.innerHTML = '<p class="shop-loading">Loading product details…</p>';
        dialog.showModal();
        try {
            const response = await fetch(`/api/products/${encodeURIComponent(id)}`);
            if (!response.ok) throw new Error("Product details are unavailable.");
            const product = await response.json();
            const stock = Math.max(0, Number(product.stock) || 0);
            setQuantity(product.id, quantities.get(String(product.id)) || 1, stock);
            details.innerHTML = `<div class="detail-layout">
                <img class="detail-image" src="${escapeHtml(imageUrl(product.imageUrl))}" alt="${escapeHtml(product.name)}">
                <div class="detail-copy">
                    <p class="muted">${escapeHtml(product.category || "Featured product")}</p>
                    <h2>${escapeHtml(product.name)}</h2>
                    <p class="detail-price">${money(product.price)}</p>
                    <p class="detail-description">${escapeHtml(product.description || "No additional description is available for this product.")}</p>
                    <p class="stock-note ${stock ? "in-stock" : "out-of-stock"}">${stock ? `${stock} available` : "Currently out of stock"}</p>
                    <div class="product-actions">
                        <div class="quantity-picker" aria-label="Choose quantity">
                            <button type="button" data-step="-1" data-id="${Number(product.id)}" data-max="${stock}" aria-label="Decrease quantity" ${stock < 1 ? "disabled" : ""}>−</button>
                            <span data-quantity-for="${Number(product.id)}">${quantities.get(String(product.id)) || 1}</span>
                            <button type="button" data-step="1" data-id="${Number(product.id)}" data-max="${stock}" aria-label="Increase quantity" ${stock < 1 ? "disabled" : ""}>+</button>
                        </div>
                        <button class="primary-button" type="button" data-add-id="${Number(product.id)}" ${stock < 1 ? "disabled" : ""}>Add to cart</button>
                    </div>
                    <button class="buy-now-button" type="button" data-buy-id="${Number(product.id)}" ${stock < 1 ? "disabled" : ""}>Buy now</button>
                    <p class="prototype-note">Prototype checkout: review your cart and place your order there. No payment is collected.</p>
                </div>
            </div>`;
        } catch (error) {
            details.innerHTML = `<p class="shop-empty">${escapeHtml(error.message || "Could not load product details.")}</p>`;
        }
    }

    document.addEventListener("click", async event => {
        const step = event.target.closest("[data-step]");
        if (step) {
            event.stopPropagation();
            const id = step.dataset.id;
            setQuantity(id, (quantities.get(String(id)) || 1) + Number(step.dataset.step), Number(step.dataset.max));
            return;
        }
        const add = event.target.closest("[data-add-id]");
        if (add) {
            event.stopPropagation();
            const id = add.dataset.addId;
            await addSelectedToCart(id, quantities.get(String(id)) || 1);
            return;
        }
        const buy = event.target.closest("[data-buy-id]");
        if (buy) {
            event.stopPropagation();
            const id = buy.dataset.buyId;
            if (await addSelectedToCart(id, quantities.get(String(id)) || 1)) location.href = "/cart.html";
            return;
        }
        const detail = event.target.closest("[data-detail-id]");
        const card = event.target.closest(".product-card");
        if (detail || card) {
            openProductDetails((detail || card).dataset.detailId || (detail || card).dataset.productId);
        }
    });

    document.addEventListener("keydown", event => {
        const card = event.target.closest?.(".product-card");
        if (card && (event.key === "Enter" || event.key === " ") && !event.target.closest("button")) {
            event.preventDefault();
            openProductDetails(card.dataset.productId);
        }
    });

    window.loadCart = async function loadCartEnhanced() {
        const current = await loadCurrentUser();
        const box = document.getElementById("cart");
        if (!box) return;
        const checkoutButton = document.getElementById("checkout");
        const totalBox = document.getElementById("cartTotal");
        if (!current) {
            box.innerHTML = '<p>Please <a href="/login.html">login</a> to view your cart.</p>';
            if (checkoutButton) checkoutButton.style.display = "none";
            return;
        }
        if (current.role !== "CUSTOMER") {
            box.textContent = "Admin accounts cannot use the customer cart. Sign in with a customer account to purchase.";
            if (checkoutButton) checkoutButton.style.display = "none";
            return;
        }
        try {
            const response = await fetch(`/api/cart/${current.id}`);
            if (!response.ok) throw new Error("Could not load your cart. Please refresh and try again.");
            const items = await response.json();
            if (!items.length) {
                box.innerHTML = '<div class="shop-empty"><h2>Your cart is empty</h2><p>Browse the store and add something you like.</p><a class="primary-button link-button" href="/">Continue shopping</a></div>';
                if (totalBox) totalBox.textContent = "";
                if (checkoutButton) checkoutButton.style.display = "none";
                return;
            }
            if (checkoutButton) checkoutButton.style.display = "";
            let total = 0;
            box.innerHTML = items.map(item => {
                const product = item.product || {};
                const quantity = Number(item.quantity) || 1;
                const stock = Math.max(1, Number(product.stock) || 1);
                const lineTotal = Number(product.price || 0) * quantity;
                total += lineTotal;
                return `<article class="cart-row enhanced-cart-row">
                    <img class="cart-thumbnail" src="${escapeHtml(imageUrl(product.imageUrl))}" alt="${escapeHtml(product.name || "Product")}">
                    <div class="cart-product-info"><strong>${escapeHtml(product.name || "Product")}</strong><div class="muted">${money(product.price)} each</div>
                        <div class="quantity-picker cart-quantity" aria-label="Cart quantity">
                            <button type="button" data-cart-step="-1" data-item-id="${Number(item.id)}" data-quantity="${quantity}" data-max="${stock}" aria-label="Decrease quantity" ${quantity <= 1 ? "disabled" : ""}>−</button>
                            <span>${quantity}</span>
                            <button type="button" data-cart-step="1" data-item-id="${Number(item.id)}" data-quantity="${quantity}" data-max="${stock}" aria-label="Increase quantity" ${quantity >= stock ? "disabled" : ""}>+</button>
                        </div>
                    </div>
                    <div class="cart-line-total"><strong>${money(lineTotal)}</strong><button class="remove-button" type="button" data-remove-id="${Number(item.id)}">Remove</button></div>
                </article>`;
            }).join("");
            if (totalBox) totalBox.innerHTML = `<div class="cart-summary-line"><span>Subtotal</span><strong>${money(total)}</strong></div><p class="prototype-note">Prototype order placement only — no payment is collected.</p>`;
        } catch (error) {
            box.textContent = error.message || "Could not load your cart.";
        }
    };

    document.addEventListener("click", async event => {
        const step = event.target.closest("[data-cart-step]");
        if (step) {
            const itemId = step.dataset.itemId;
            const quantity = Number(step.dataset.quantity) + Number(step.dataset.cartStep);
            if (quantity < 1) return;
            step.disabled = true;
            try {
                const response = await fetch(`/api/cart/item/${encodeURIComponent(itemId)}`, {
                    method: "PUT", headers: {"Content-Type": "application/json"}, body: JSON.stringify({quantity})
                });
                if (!response.ok) throw new Error("Could not update quantity. Check available stock.");
                await loadCart();
                await updateCartCount();
            } catch (error) {
                showToast(error.message || "Could not update cart quantity.");
                step.disabled = false;
            }
            return;
        }
        const remove = event.target.closest("[data-remove-id]");
        if (remove) {
            await removeCartItem(Number(remove.dataset.removeId));
        }
    });

    ensureProductDialog();
    window.loadProducts();
})();
