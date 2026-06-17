const API_BASE = '/api';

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

async function apiFormRequest(path, formData) {
    const response = await fetch(`${API_BASE}${path}`, {
        method: 'POST',
        credentials: 'include',
        body: formData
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

function formatPrice(amount) {
    return `Rs${Number(amount).toFixed(0)}`;
}

function formatDate(dateStr) {
    if (!dateStr) return '-';
    return new Date(dateStr).toLocaleString();
}

function escapeHtml(value) {
    return String(value)
        .replace(/&/g, '&amp;')
        .replace(/"/g, '&quot;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;');
}

function formatPaymentMethod(method) {
    if (!method) return '-';
    if (method === 'khalti') return 'Khalti';
    const legacyLabels = {
        esewa: 'eSewa',
        fonepay: 'Fonepay',
        nabil: 'Nabil Bank',
        'nic-asia': 'NIC Asia Bank',
        'global-ime': 'Global IME Bank',
        'connect-ips': 'Connect IPS',
        cod: 'Cash on Delivery'
    };
    return legacyLabels[method] || method;
}

function showLoginPanel() {
    document.getElementById('admin-login-panel').classList.remove('hidden');
    document.getElementById('admin-dashboard').classList.add('hidden');
}

function showDashboard() {
    document.getElementById('admin-login-panel').classList.add('hidden');
    document.getElementById('admin-dashboard').classList.remove('hidden');
}

async function checkAdminSession() {
    try {
        await apiRequest('/admin/me');
        showDashboard();
        await loadDashboardData();
    } catch {
        showLoginPanel();
    }
}

async function adminLogin(email, password) {
    return apiRequest('/admin/login', {
        method: 'POST',
        body: JSON.stringify({ email, password })
    });
}

async function adminLogout() {
    await apiRequest('/admin/logout', { method: 'POST' });
    showLoginPanel();
    showMessage('Admin logged out');
}

async function loadOrders() {
    const orders = await apiRequest('/admin/orders');
    const wrap = document.getElementById('orders-table-wrap');

    if (orders.length === 0) {
        wrap.innerHTML = '<p class="empty-text">No orders yet.</p>';
        return;
    }

    let html = `<table class="admin-table">
        <thead><tr>
            <th>Order #</th><th>Customer</th><th>Email</th><th>Phone</th><th>Location</th><th>Payment</th><th>Total</th><th>Status</th><th>Date</th><th>Items</th>
        </tr></thead><tbody>`;

    orders.forEach(order => {
        const items = order.items.map(i => `${i.productName} x${i.quantity}`).join(', ');
        html += `<tr>
            <td>#${order.id}</td>
            <td>${escapeHtml(order.customerName)}</td>
            <td>${escapeHtml(order.customerEmail)}</td>
            <td>${escapeHtml(order.customerPhone || '-')}</td>
            <td>${escapeHtml(order.customerLocation || '-')}</td>
            <td>${escapeHtml(formatPaymentMethod(order.paymentMethod))}</td>
            <td>${formatPrice(order.total)}</td>
            <td><span class="status-badge">${order.status}</span></td>
            <td>${formatDate(order.createdAt)}</td>
            <td>${escapeHtml(items)}</td>
        </tr>`;
    });

    html += '</tbody></table>';
    wrap.innerHTML = html;
}

async function loadUsers() {
    const users = await apiRequest('/admin/users');
    const wrap = document.getElementById('users-table-wrap');

    if (users.length === 0) {
        wrap.innerHTML = '<p class="empty-text">No registered users yet.</p>';
        return;
    }

    let html = `<table class="admin-table">
        <thead><tr><th>ID</th><th>Full Name</th><th>Email</th><th>Phone</th><th>Location</th></tr></thead><tbody>`;

    users.forEach(user => {
        html += `<tr>
            <td>${user.id}</td>
            <td>${escapeHtml(user.fullName)}</td>
            <td>${escapeHtml(user.email)}</td>
            <td>${escapeHtml(user.phone || '-')}</td>
            <td>${escapeHtml(user.location || '-')}</td>
        </tr>`;
    });

    html += '</tbody></table>';
    wrap.innerHTML = html;
}

async function loadContactMessages() {
    const messages = await apiRequest('/admin/contact-messages');
    const wrap = document.getElementById('contact-table-wrap');
    if (!wrap) return;

    if (messages.length === 0) {
        wrap.innerHTML = '<p class="empty-text">No contact messages yet.</p>';
        return;
    }

    let html = `<table class="admin-table admin-contact-table">
        <thead><tr>
            <th>ID</th><th>Name</th><th>Email</th><th>Subject</th><th>Message</th><th>Date</th>
        </tr></thead><tbody>`;

    messages.forEach(item => {
        html += `<tr>
            <td>#${item.id}</td>
            <td>${escapeHtml(item.name)}</td>
            <td>${escapeHtml(item.email)}</td>
            <td>${escapeHtml(item.subject)}</td>
            <td class="admin-message-cell">${escapeHtml(item.message)}</td>
            <td>${formatDate(item.createdAt)}</td>
        </tr>`;
    });

    html += '</tbody></table>';
    wrap.innerHTML = html;
}

async function loadCategories() {
    const categories = await apiRequest('/categories');
    const select = document.getElementById('product-category');
    select.innerHTML = '<option value="" disabled selected>Select Category</option>';
    categories.forEach(cat => {
        const option = document.createElement('option');
        option.value = cat.id;
        option.textContent = cat.name;
        select.appendChild(option);
    });
}

async function loadProducts() {
    const wrap = document.getElementById('products-table-wrap');
    if (!wrap) return;

    try {
        wrap.innerHTML = '<p class="empty-text">Loading products...</p>';
        const products = await apiRequest('/products');
        renderProductsTable(products, wrap);
    } catch (error) {
        wrap.innerHTML = `<p class="empty-text">${escapeHtml(error.message)}</p>`;
    }
}

function renderProductsTable(products, wrap) {
    if (!products.length) {
        wrap.innerHTML = '<p class="empty-text">No products yet.</p>';
        return;
    }

    let html = `<table class="admin-table">
        <thead><tr>
            <th>Image</th><th>Name</th><th>Category</th><th>Price</th><th>Stock</th><th>Featured</th><th>Action</th>
        </tr></thead><tbody>`;

    products.forEach(product => {
        const imageSrc = product.imageUrl || '';
        const category = product.categoryName || '-';
        const featured = product.featured ? 'Yes' : 'No';
        const safeName = escapeHtml(product.name);
        html += `<tr>
            <td>${imageSrc ? `<img class="admin-product-thumb" src="${imageSrc}" alt="${safeName}">` : '-'}</td>
            <td>${safeName}</td>
            <td>${escapeHtml(category)}</td>
            <td>${formatPrice(product.price)}</td>
            <td>${product.stock}</td>
            <td>${featured}</td>
            <td><button type="button" class="btn-delete" data-product-id="${product.id}" data-product-name="${safeName}">Delete</button></td>
        </tr>`;
    });

    html += '</tbody></table>';
    wrap.innerHTML = html;
}

async function deleteProduct(productId, productName) {
    if (!confirm(`Delete "${productName}"? This cannot be undone.`)) {
        return;
    }

    await apiRequest(`/admin/products/${productId}`, { method: 'DELETE' });
    showMessage('Product deleted successfully');
    await loadProducts();
}

async function loadDashboardData() {
    const results = await Promise.allSettled([
        loadOrders(),
        loadUsers(),
        loadContactMessages(),
        loadProducts(),
        loadCategories()
    ]);

    results.forEach((result, index) => {
        if (result.status === 'rejected') {
            const sections = ['orders', 'users', 'contact', 'products', 'categories'];
            console.error(`Failed to load ${sections[index]}:`, result.reason);
        }
    });
}

function switchTab(tabName) {
    document.querySelectorAll('.admin-tab').forEach(tab => {
        tab.classList.toggle('active', tab.dataset.tab === tabName);
    });
    document.querySelectorAll('.admin-tab-panel').forEach(panel => {
        panel.classList.add('hidden');
    });
    document.getElementById(`tab-${tabName}`).classList.remove('hidden');

    if (tabName === 'product-list') {
        loadProducts();
    }

    if (tabName === 'contact') {
        loadContactMessages();
    }
}

document.getElementById('admin-login-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const email = document.getElementById('admin-email').value.trim();
    const password = document.getElementById('admin-password').value;

    try {
        await adminLogin(email, password);
        showMessage('Admin login successful');
        showDashboard();
        await loadDashboardData();
    } catch (error) {
        showMessage(error.message, true);
    }
});

document.getElementById('admin-logout-btn').addEventListener('click', async () => {
    try {
        await adminLogout();
    } catch (error) {
        showMessage(error.message, true);
    }
});

document.querySelectorAll('.admin-tab').forEach(tab => {
    tab.addEventListener('click', () => switchTab(tab.dataset.tab));
});

document.getElementById('products-table-wrap').addEventListener('click', async (event) => {
    const button = event.target.closest('.btn-delete');
    if (!button) return;

    try {
        await deleteProduct(button.dataset.productId, button.dataset.productName);
    } catch (error) {
        showMessage(error.message, true);
    }
});

function resetImagePreview() {
    const preview = document.getElementById('product-image-preview');
    if (!preview) return;
    preview.classList.add('hidden');
    preview.innerHTML = '';
}

document.getElementById('product-image').addEventListener('change', (event) => {
    const preview = document.getElementById('product-image-preview');
    const file = event.target.files[0];

    if (!file) {
        resetImagePreview();
        return;
    }

    preview.classList.remove('hidden');
    preview.innerHTML = `<img src="${URL.createObjectURL(file)}" alt="Selected product preview">`;
});

document.getElementById('add-category-btn').addEventListener('click', async () => {
    const nameInput = document.getElementById('new-category-name');
    const name = nameInput.value.trim();

    if (!name) {
        showMessage('Category name is required', true);
        return;
    }

    try {
        const category = await apiRequest('/admin/categories', {
            method: 'POST',
            body: JSON.stringify({ name })
        });
        showMessage(`Category "${category.name}" added`);
        nameInput.value = '';
        await loadCategories();
        document.getElementById('product-category').value = category.id;
    } catch (error) {
        showMessage(error.message, true);
    }
});

document.getElementById('add-product-form').addEventListener('submit', async (e) => {
    e.preventDefault();

    const categoryId = document.getElementById('product-category').value;
    const imageFile = document.getElementById('product-image').files[0];
    const description = document.getElementById('product-description').value.trim();
    const stockValue = document.getElementById('product-stock').value;

    if (!imageFile) {
        showMessage('Product image is required', true);
        return;
    }

    if (!categoryId) {
        showMessage('Category is required', true);
        return;
    }

    if (stockValue === '') {
        showMessage('Stock quantity is required', true);
        return;
    }

    const payload = {
        name: document.getElementById('product-name').value.trim(),
        description,
        price: Number(document.getElementById('product-price').value),
        categoryId: Number(categoryId),
        stock: Number(stockValue),
        featured: document.getElementById('product-featured').checked
    };

    const formData = new FormData();
    formData.append('image', imageFile);
    formData.append('data', new Blob([JSON.stringify(payload)], { type: 'application/json' }));

    try {
        await apiFormRequest('/admin/products', formData);
        showMessage('Product added successfully! It will appear on the store.');
        e.target.reset();
        document.getElementById('product-featured').checked = true;
        resetImagePreview();
        await Promise.all([loadCategories(), loadProducts()]);
        switchTab('product-list');
    } catch (error) {
        showMessage(error.message, true);
    }
});

document.addEventListener('DOMContentLoaded', checkAdminSession);
