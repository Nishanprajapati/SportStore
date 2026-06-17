const API_BASE = '/api';

const PAGES = {
    login: 'login.html',
    signup: 'signup.html',
    products: 'product.html',
    cart: 'cart.html',
    home: 'index.html',
    admin: 'admin.html'
};

async function apiRequest(path, options = {}) {
    const response = await fetch(`${API_BASE}${path}`, {
        credentials: 'include',
        headers: {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        },
        ...options
    });

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
        const message = data.message || Object.values(data)[0] || 'Request failed';
        const error = new Error(message);
        error.status = response.status;
        throw error;
    }

    return data;
}

function formatPrice(amount) {
    return `Rs${Number(amount).toFixed(0)}`;
}

function showMessage(message, isError = false) {
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        container.className = 'toast-container';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = `toast ${isError ? 'error' : 'success'}`;
    toast.textContent = message;
    container.appendChild(toast);

    setTimeout(() => toast.remove(), 3500);
}

function isAuthError(error) {
    return error.status === 401 || (error.message && error.message.toLowerCase().includes('login'));
}

function redirectToLogin(message) {
    showMessage(message || 'Please login to continue', true);
    setTimeout(() => {
        window.location.href = PAGES.login;
    }, 800);
}

function setupNavigation() {
    const currentPage = window.location.pathname.split('/').pop() || 'index.html';

    document.querySelectorAll('nav a[data-page]').forEach(link => {
        if (link.dataset.page === currentPage) {
            link.classList.add('active');
            if (link.classList.contains('nav-cta')) {
                link.classList.remove('nav-cta');
            }
        }
    });
}

async function fetchCurrentUser() {
    try {
        return await apiRequest('/auth/me');
    } catch {
        return null;
    }
}

async function logoutUser() {
    return apiRequest('/auth/logout', { method: 'POST' });
}

async function updateAuthNav() {
    const guestNav = document.querySelector('.nav-auth-guest');
    const userNav = document.querySelector('.nav-auth-user');
    if (!guestNav || !userNav) return;

    const user = await fetchCurrentUser();
    if (user) {
        guestNav.classList.add('hidden');
        userNav.classList.remove('hidden');
    } else {
        guestNav.classList.remove('hidden');
        userNav.classList.add('hidden');
    }
}

function setupLogoutButton() {
    const btn = document.getElementById('nav-logout-btn');
    if (!btn || btn.dataset.bound === 'true') return;

    btn.dataset.bound = 'true';
    btn.addEventListener('click', async () => {
        try {
            await logoutUser();
            showMessage('Logged out successfully');
            window.location.href = PAGES.home;
        } catch (error) {
            showMessage(error.message, true);
        }
    });
}

const PASSWORD_EYE_OPEN = `<svg class="eye-open" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>`;
const PASSWORD_EYE_CLOSED = `<svg class="eye-closed" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94"/><path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19"/><line x1="1" y1="1" x2="23" y2="23"/></svg>`;

function setupPasswordToggles() {
    document.querySelectorAll('input[type="password"]').forEach(input => {
        if (input.closest('.password-field')) return;

        const wrapper = document.createElement('div');
        wrapper.className = 'password-field';
        input.parentNode.insertBefore(wrapper, input);
        wrapper.appendChild(input);

        const toggle = document.createElement('button');
        toggle.type = 'button';
        toggle.className = 'password-toggle';
        toggle.setAttribute('aria-label', 'Show password');
        toggle.innerHTML = PASSWORD_EYE_OPEN + PASSWORD_EYE_CLOSED;

        toggle.addEventListener('click', () => {
            const isHidden = input.type === 'password';
            input.type = isHidden ? 'text' : 'password';
            toggle.classList.toggle('is-visible', isHidden);
            toggle.setAttribute('aria-label', isHidden ? 'Hide password' : 'Show password');
        });

        wrapper.appendChild(toggle);
    });
}

async function registerUser(formData) {
    return apiRequest('/auth/register', {
        method: 'POST',
        body: JSON.stringify(formData)
    });
}

async function loginUser(formData) {
    return apiRequest('/auth/login', {
        method: 'POST',
        body: JSON.stringify(formData)
    });
}

async function fetchFeaturedProducts() {
    return apiRequest('/products?featured=true');
}

async function fetchAllProducts(categoryId) {
    const query = categoryId ? `?categoryId=${categoryId}` : '';
    return apiRequest(`/products${query}`);
}

async function fetchCategories() {
    return apiRequest('/categories');
}

async function addToCart(productId, quantity = 1) {
    return apiRequest('/cart', {
        method: 'POST',
        body: JSON.stringify({ productId, quantity })
    });
}

async function fetchCart() {
    return apiRequest('/cart');
}

async function updateCartItem(cartItemId, quantity) {
    return apiRequest(`/cart/${cartItemId}`, {
        method: 'PUT',
        body: JSON.stringify({ quantity })
    });
}

async function removeCartItem(cartItemId) {
    return apiRequest(`/cart/${cartItemId}`, {
        method: 'DELETE'
    });
}

async function checkout(paymentMethod) {
    return apiRequest('/orders/checkout', {
        method: 'POST',
        body: JSON.stringify({ paymentMethod })
    });
}

const PAYMENT_METHODS = [
    { id: 'khalti', name: 'Khalti', desc: 'Pay securely with your Khalti wallet', badge: 'Wallet', color: '#5c2d91' }
];

const DEFAULT_PAYMENT_METHOD = 'khalti';

let activeCartSummary = null;
let selectedPaymentMethod = null;

function getPaymentMethodLabel(id) {
    const method = PAYMENT_METHODS.find(item => item.id === id);
    return method ? method.name : 'Khalti';
}

function closePaymentModal() {
    const modal = document.getElementById('payment-modal');
    if (!modal) return;
    modal.classList.add('hidden');
    modal.setAttribute('aria-hidden', 'true');
    selectedPaymentMethod = null;
}

function renderPaymentConfirmStep(methodId) {
    const body = document.getElementById('payment-modal-body');
    const method = PAYMENT_METHODS.find(item => item.id === methodId);
    if (!body || !activeCartSummary || !method) return;

    body.innerHTML = `
        <div class="payment-modal-header">
            <p class="payment-step-label">Khalti Payment</p>
            <h2 id="payment-modal-title">Confirm & Pay</h2>
            <p class="payment-modal-subtitle">Review your order and pay with Khalti</p>
        </div>
        <div class="payment-selected-method">
            <span class="payment-method-icon" style="background:${method.color}">${method.name.charAt(0)}</span>
            <div>
                <strong>${method.name}</strong>
                <small>${method.desc}</small>
            </div>
        </div>
        <div class="payment-summary-box">
            <div class="payment-summary-row"><span>Subtotal</span><span>${formatPrice(activeCartSummary.subtotal)}</span></div>
            <div class="payment-summary-row"><span>Delivery</span><span>${formatPrice(activeCartSummary.deliveryFee)}</span></div>
            <div class="payment-summary-row payment-summary-total"><span>Amount to Pay</span><strong>${formatPrice(activeCartSummary.total)}</strong></div>
        </div>
        <button type="button" class="payment-pay-btn" id="payment-pay-btn">Pay ${formatPrice(activeCartSummary.total)} with Khalti</button>
        <p class="payment-secure-note">By clicking Pay, you confirm your order and Khalti payment.</p>
    `;

    document.getElementById('payment-pay-btn').addEventListener('click', async () => {
        const payBtn = document.getElementById('payment-pay-btn');
        payBtn.disabled = true;
        payBtn.textContent = 'Processing...';

        try {
            const order = await checkout(methodId);
            closePaymentModal();
            showMessage(`Payment successful! Order #${order.id} placed via ${getPaymentMethodLabel(methodId)}.`);
            setTimeout(() => loadCart(), 900);
        } catch (error) {
            payBtn.disabled = false;
            payBtn.textContent = `Pay ${formatPrice(activeCartSummary.total)} with Khalti`;
            if (isAuthError(error)) {
                closePaymentModal();
                redirectToLogin('Login required to complete payment');
                return;
            }
            showMessage(error.message, true);
        }
    });
}

function openPaymentModal(cart) {
    activeCartSummary = cart;
    selectedPaymentMethod = DEFAULT_PAYMENT_METHOD;
    const modal = document.getElementById('payment-modal');
    if (!modal) return;
    modal.classList.remove('hidden');
    modal.setAttribute('aria-hidden', 'false');
    renderPaymentConfirmStep(DEFAULT_PAYMENT_METHOD);
}

function setupPaymentModal() {
    const modal = document.getElementById('payment-modal');
    if (!modal) return;

    document.getElementById('payment-modal-close')?.addEventListener('click', closePaymentModal);
    document.getElementById('payment-modal-backdrop')?.addEventListener('click', closePaymentModal);

    document.addEventListener('keydown', (event) => {
        if (event.key === 'Escape' && !modal.classList.contains('hidden')) {
            closePaymentModal();
        }
    });
}

async function sendContactMessage(formData) {
    return apiRequest('/contact', {
        method: 'POST',
        body: JSON.stringify(formData)
    });
}

function renderEmptyState(message, buttonText, buttonUrl) {
    const empty = document.createElement('div');
    empty.className = 'empty-state';
    empty.innerHTML = `
        <p>${message}</p>
        <a href="${buttonUrl}" class="btn">${buttonText}</a>
    `;
    return empty;
}

const FALLBACK_IMAGE = 'https://images.unsplash.com/photo-1517649763962-0c623066013b?auto=format&fit=crop&w=800&q=80';

function getStockInfo(stock) {
    const quantity = Number(stock ?? 0);

    if (quantity <= 0) {
        return {
            text: 'Out of Stock',
            className: 'product-stock out-of-stock',
            available: false
        };
    }

    if (quantity <= 5) {
        return {
            text: `Only ${quantity} left in stock`,
            className: 'product-stock low-stock',
            available: true
        };
    }

    return {
        text: `${quantity} in stock`,
        className: 'product-stock in-stock',
        available: true
    };
}

function renderProductCard(product, containerClass) {
    const isFeatured = containerClass === 'product-card';
    const stockInfo = getStockInfo(product.stock);
    const card = document.createElement('div');
    card.className = isFeatured ? 'product-card' : 'product-item';
    if (!stockInfo.available) {
        card.classList.add('is-out-of-stock');
    }

    const imageWrap = document.createElement('div');
    imageWrap.className = 'product-image-wrap';

    const img = document.createElement('img');
    img.src = product.imageUrl || FALLBACK_IMAGE;
    img.alt = product.name;
    img.loading = 'lazy';
    img.onerror = () => {
        img.src = FALLBACK_IMAGE;
    };
    imageWrap.appendChild(img);

    if (!stockInfo.available) {
        const overlay = document.createElement('span');
        overlay.className = 'stock-overlay-badge';
        overlay.textContent = 'Out of Stock';
        imageWrap.appendChild(overlay);
    }

    card.appendChild(imageWrap);

    const body = document.createElement('div');
    body.className = isFeatured ? 'product-card-body' : 'product-item-body';

    if (product.categoryName) {
        const badge = document.createElement('span');
        badge.className = 'category-badge';
        badge.textContent = product.categoryName;
        body.appendChild(badge);
    }

    const title = document.createElement('h3');
    title.textContent = product.name;
    body.appendChild(title);

    if (!isFeatured && product.description) {
        const desc = document.createElement('p');
        desc.className = 'product-desc';
        desc.textContent = product.description;
        body.appendChild(desc);
    }

    const price = document.createElement('p');
    price.className = 'price';
    price.textContent = formatPrice(product.price);
    body.appendChild(price);

    const stock = document.createElement('p');
    stock.className = stockInfo.className;
    stock.textContent = stockInfo.text;
    body.appendChild(stock);

    const actions = document.createElement('div');
    actions.className = 'card-actions';

    const addBtn = document.createElement('button');
    addBtn.textContent = stockInfo.available ? 'Add to Cart' : 'Unavailable';
    addBtn.disabled = !stockInfo.available;
    if (stockInfo.available) {
        addBtn.addEventListener('click', async () => {
            try {
                await addToCart(product.id, 1);
                showMessage(`${product.name} added to cart`);
            } catch (error) {
                if (isAuthError(error)) {
                    redirectToLogin('Login required to add items to cart');
                    return;
                }
                showMessage(error.message, true);
            }
        });
    }

    actions.appendChild(addBtn);

    if (isFeatured) {
        const viewLink = document.createElement('a');
        viewLink.className = 'btn-link';
        viewLink.href = PAGES.products;
        viewLink.textContent = 'View All';
        actions.appendChild(viewLink);
    }

    body.appendChild(actions);
    card.appendChild(body);

    return card;
}

function setupSignupForm() {
    const form = document.querySelector('.auth-section form');
    if (!form || !form.querySelector('input[placeholder="Full Name"]')) return;

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const inputs = form.querySelectorAll('input');

        try {
            const phone = normalizeNepaliPhone(inputs[2].value.trim());

            await registerUser({
                fullName: inputs[0].value.trim(),
                email: inputs[1].value.trim(),
                phone,
                location: inputs[3].value.trim(),
                password: inputs[4].value,
                confirmPassword: inputs[5].value
            });
            showMessage('Account created successfully. Please login.');
            setTimeout(() => {
                window.location.href = PAGES.login;
            }, 900);
        } catch (error) {
            showMessage(error.message, true);
        }
    });
}

function normalizeNepaliPhone(phone) {
    if (!phone) {
        throw new Error('Phone number is required');
    }

    let cleaned = phone.replace(/[\s-]/g, '');

    if (cleaned.startsWith('+977')) {
        cleaned = cleaned.slice(4);
    } else if (cleaned.startsWith('977') && cleaned.length >= 12) {
        cleaned = cleaned.slice(3);
    } else if (cleaned.startsWith('0') && cleaned.length === 11) {
        cleaned = cleaned.slice(1);
    }

    if (!/^9\d{9}$/.test(cleaned)) {
        throw new Error('Enter a valid Nepali mobile number (e.g. 9841234567)');
    }

    return cleaned;
}

function setupLoginForm() {
    const form = document.querySelector('.auth-section form');
    if (!form || document.querySelector('.auth-section input[placeholder="Full Name"]')) return;

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const inputs = form.querySelectorAll('input');

        try {
            const user = await loginUser({
                email: inputs[0].value.trim(),
                password: inputs[1].value
            });
            const isAdmin = user.role === 'ADMIN';
            showMessage(isAdmin ? 'Admin login successful' : 'Login successful');
            setTimeout(() => {
                window.location.href = isAdmin ? PAGES.admin : PAGES.home;
            }, 700);
        } catch (error) {
            showMessage(error.message, true);
        }
    });
}

function setupContactForm() {
    const form = document.querySelector('.contact-section form');
    if (!form) return;

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const inputs = form.querySelectorAll('input, textarea');

        try {
            await sendContactMessage({
                name: inputs[0].value.trim(),
                email: inputs[1].value.trim(),
                subject: inputs[2].value.trim(),
                message: inputs[3].value.trim()
            });
            showMessage('Message sent successfully');
            form.reset();
        } catch (error) {
            showMessage(error.message, true);
        }
    });
}

async function loadFeaturedProducts() {
    const container = document.querySelector('.product-container');
    if (!container) return;

    try {
        const products = await fetchFeaturedProducts();
        container.innerHTML = '';

        if (products.length === 0) {
            container.appendChild(renderEmptyState(
                'No featured products available right now.',
                'Browse All Products',
                PAGES.products
            ));
            return;
        }

        products.forEach(product => {
            container.appendChild(renderProductCard(product, 'product-card'));
        });
    } catch (error) {
        container.innerHTML = '';
        container.appendChild(renderEmptyState(
            'Could not load products. Please try again.',
            'Go to Products',
            PAGES.products
        ));
    }
}

async function loadAllProducts() {
    const container = document.querySelector('.product-grid');
    if (!container) return;

    const params = new URLSearchParams(window.location.search);
    const categoryId = params.get('categoryId');
    const subtitle = document.getElementById('products-subtitle');

    try {
        if (categoryId && subtitle) {
            const categories = await fetchCategories();
            const category = categories.find(c => String(c.id) === categoryId);
            if (category) {
                subtitle.textContent = `Showing products in ${category.name}`;
            }
        }

        const products = await fetchAllProducts(categoryId);
        container.innerHTML = '';

        if (products.length === 0) {
            container.appendChild(renderEmptyState(
                'No products found in this category.',
                'View All Products',
                PAGES.products
            ));
            return;
        }

        products.forEach(product => {
            container.appendChild(renderProductCard(product, 'card'));
        });

        const countEl = document.getElementById('product-count');
        if (countEl) {
            countEl.textContent = `${products.length} product${products.length === 1 ? '' : 's'} available`;
        }
    } catch (error) {
        container.innerHTML = '';
        container.appendChild(renderEmptyState(
            'Could not load products.',
            'Back to Home',
            PAGES.home
        ));
    }
}

const CATEGORY_ICONS = {
    'Football': '⚽',
    'Cricket': '🏏',
    'Basketball': '🏀',
    'Tennis': '🎾',
    'Gym Equipment': '🏋️',
    'Running Gear': '👟'
};

async function loadCategories() {
    const container = document.querySelector('.cat-grid');
    if (!container) return;

    try {
        const categories = await fetchCategories();
        container.innerHTML = '';

        categories.forEach(category => {
            const card = document.createElement('a');
            card.className = 'cat-card';
            card.href = `${PAGES.products}?categoryId=${category.id}`;

            const icon = document.createElement('span');
            icon.className = 'cat-icon';
            icon.textContent = CATEGORY_ICONS[category.name] || '🏅';

            const label = document.createElement('span');
            label.textContent = category.name;

            card.appendChild(icon);
            card.appendChild(label);
            container.appendChild(card);
        });

        const allCard = document.createElement('a');
        allCard.className = 'cat-card cat-all';
        allCard.href = PAGES.products;

        const allIcon = document.createElement('span');
        allIcon.className = 'cat-icon';
        allIcon.textContent = '🛍️';

        const allLabel = document.createElement('span');
        allLabel.textContent = 'View All Products';

        allCard.appendChild(allIcon);
        allCard.appendChild(allLabel);
        container.appendChild(allCard);
    } catch (error) {
        showMessage(error.message, true);
    }
}

async function loadCart() {
    const container = document.querySelector('.cart-container');
    const summary = document.querySelector('.cart-summary');
    if (!container || !summary) return;

    try {
        const cart = await fetchCart();
        container.innerHTML = '';

        if (cart.items.length === 0) {
            container.appendChild(renderEmptyState(
                'Your cart is empty. Start adding your favorite sports gear!',
                'Shop Products',
                PAGES.products
            ));
            summary.innerHTML = `
                <h2>Order Summary</h2>
                <p><span>Subtotal</span><span>${formatPrice(0)}</span></p>
                <p><span>Delivery</span><span>${formatPrice(0)}</span></p>
                <p class="total-row"><strong>Total</strong><strong>${formatPrice(0)}</strong></p>
                <a href="${PAGES.products}" class="btn checkout">Continue Shopping</a>
            `;
            return;
        }

        cart.items.forEach(item => {
            const cartItem = document.createElement('div');
            cartItem.className = 'cart-item';

            if (item.imageUrl) {
                const img = document.createElement('img');
                img.src = item.imageUrl;
                img.alt = item.productName;
                cartItem.appendChild(img);
            }

            const details = document.createElement('div');
            details.className = 'item-details';
            details.innerHTML = `<h3>${item.productName}</h3><p>${formatPrice(item.price)} each</p>`;
            cartItem.appendChild(details);

            const quantity = document.createElement('div');
            quantity.className = 'quantity';

            const minusBtn = document.createElement('button');
            minusBtn.textContent = '-';
            const qtyInput = document.createElement('input');
            qtyInput.type = 'number';
            qtyInput.value = item.quantity;
            qtyInput.min = 1;
            qtyInput.readOnly = true;
            const plusBtn = document.createElement('button');
            plusBtn.textContent = '+';

            minusBtn.addEventListener('click', async () => {
                try {
                    if (item.quantity <= 1) return;
                    await updateCartItem(item.id, item.quantity - 1);
                    loadCart();
                } catch (error) {
                    showMessage(error.message, true);
                }
            });

            plusBtn.addEventListener('click', async () => {
                try {
                    await updateCartItem(item.id, item.quantity + 1);
                    loadCart();
                } catch (error) {
                    showMessage(error.message, true);
                }
            });

            quantity.appendChild(minusBtn);
            quantity.appendChild(qtyInput);
            quantity.appendChild(plusBtn);
            cartItem.appendChild(quantity);

            const removeBtn = document.createElement('button');
            removeBtn.className = 'remove';
            removeBtn.textContent = 'Remove';
            removeBtn.addEventListener('click', async () => {
                try {
                    await removeCartItem(item.id);
                    showMessage('Item removed from cart');
                    loadCart();
                } catch (error) {
                    showMessage(error.message, true);
                }
            });
            cartItem.appendChild(removeBtn);

            container.appendChild(cartItem);
        });

        summary.innerHTML = `
            <h2>Order Summary</h2>
            <p><span>Subtotal</span><span>${formatPrice(cart.subtotal)}</span></p>
            <p><span>Delivery</span><span>${formatPrice(cart.deliveryFee)}</span></p>
            <p class="total-row"><strong>Total</strong><strong>${formatPrice(cart.total)}</strong></p>
            <div class="cart-summary-actions">
                <button type="button" class="checkout payment-trigger">Proceed to Payment</button>
                <a href="${PAGES.products}" class="btn btn-secondary btn-sm cart-continue-btn">Continue Shopping</a>
            </div>
        `;

        const paymentBtn = summary.querySelector('.payment-trigger');
        paymentBtn.addEventListener('click', () => openPaymentModal(cart));
    } catch (error) {
        if (isAuthError(error)) {
            container.innerHTML = '';
            container.appendChild(renderEmptyState(
                'Please login to view your cart.',
                'Login Now',
                PAGES.login
            ));
            summary.innerHTML = `
                <h2>Order Summary</h2>
                <p>Sign in to manage your cart and place orders.</p>
                <a href="${PAGES.login}" class="btn checkout">Login</a>
                <a href="${PAGES.signup}" class="btn btn-secondary btn-sm" style="width:100%;margin-top:10px;">Create Account</a>
            `;
            return;
        }

        container.innerHTML = '';
        container.appendChild(renderEmptyState(
            error.message,
            'Back to Products',
            PAGES.products
        ));
        summary.innerHTML = '';
    }
}

document.addEventListener('DOMContentLoaded', async () => {
    setupNavigation();
    setupLogoutButton();
    setupPasswordToggles();
    setupPaymentModal();
    await updateAuthNav();
    setupSignupForm();
    setupLoginForm();
    setupContactForm();
    loadFeaturedProducts();
    loadAllProducts();
    loadCategories();
    loadCart();
});
