/**
 * E-Bookstore Main SPA Application Controller
 * Implements all customer journeys from Slide 3 to Slide 10
 */

class EBookstoreApp {
    constructor() {
        this.categories = [];
        this.brands = [];
        this.books = [];
        this.cart = [];
        this.selectedCategory = null;
        this.selectedBrand = null;
        this.maxPrice = 100;
        this.searchQuery = '';
        this.currentSort = 'featured';
        this.giftPointsBalance = 250;
        this.savedAddresses = [];
        this.selectedAddressId = null;
        this.selectedPaymentMethod = 'CREDIT_CARD';
        this.currentUser = { id: 1, name: 'John Doe', email: 'john.doe@example.com' };

        this.init();
    }

    async init() {
        this.loadCartFromStorage();
        await this.loadInitialData();
        this.renderCategoryFilters();
        this.renderBrandFilters();
        this.renderRecommendations();
        this.renderFeaturedHero();
        this.renderBooksGrid();
        this.updateCartUI();
        this.updateLoyaltyUI();
    }

    // -------------------------------------------------------------
    // DATA LOADING
    // -------------------------------------------------------------
    async loadInitialData() {
        this.categories = await api.getCategories();
        this.brands = await api.getBrands();
        this.books = await api.getBooks();
        this.savedAddresses = await api.getAddresses();
        const pointsData = await api.getGiftPoints();
        this.giftPointsBalance = pointsData.pointsBalance;

        // Populate Category Dropdown in Header
        const select = document.getElementById('header-category-select');
        if (select) {
            select.innerHTML = '<option value="">All Categories</option>' +
                this.categories.map(c => `<option value="${c.id}">${c.name}</option>`).join('');
        }
    }

    loadCartFromStorage() {
        const saved = localStorage.getItem('ebookstore_cart');
        this.cart = saved ? JSON.parse(saved) : [];
    }

    saveCartToStorage() {
        localStorage.setItem('ebookstore_cart', JSON.stringify(this.cart));
        this.updateCartUI();
    }

    // -------------------------------------------------------------
    // VIEW NAVIGATION
    // -------------------------------------------------------------
    showCatalogView() {
        document.getElementById('catalog-view').classList.add('active-view');
        document.getElementById('orders-view').classList.remove('active-view');
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    async showOrdersView() {
        document.getElementById('catalog-view').classList.remove('active-view');
        document.getElementById('orders-view').classList.add('active-view');
        await this.renderOrderHistory();
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    // -------------------------------------------------------------
    // CATALOG FILTERS & SEARCH (Slide 3 & 6)
    // -------------------------------------------------------------
    renderCategoryFilters() {
        const container = document.getElementById('category-filter-list');
        if (!container) return;

        let html = `
            <label class="filter-label">
                <input type="radio" name="cat-filter" value="" ${!this.selectedCategory ? 'checked' : ''} onchange="app.handleCategoryFilter('')">
                <span>All Categories</span>
            </label>
        `;

        this.categories.forEach(cat => {
            html += `
                <label class="filter-label">
                    <input type="radio" name="cat-filter" value="${cat.id}" ${this.selectedCategory === cat.id ? 'checked' : ''} onchange="app.handleCategoryFilter('${cat.id}')">
                    <span>${cat.name}</span>
                </label>
            `;
        });

        container.innerHTML = html;
    }

    renderBrandFilters() {
        const container = document.getElementById('brand-filter-list');
        if (!container) return;

        let html = `
            <label class="filter-label">
                <input type="radio" name="brand-filter" value="" ${!this.selectedBrand ? 'checked' : ''} onchange="app.handleBrandFilter('')">
                <span>All Publishers</span>
            </label>
        `;

        this.brands.forEach(b => {
            html += `
                <label class="filter-label">
                    <input type="radio" name="brand-filter" value="${b.id}" ${this.selectedBrand === b.id ? 'checked' : ''} onchange="app.handleBrandFilter('${b.id}')">
                    <span>${b.name}</span>
                </label>
            `;
        });

        container.innerHTML = html;
    }

    handleCategoryFilter(categoryId) {
        this.selectedCategory = categoryId ? parseInt(categoryId) : null;
        const select = document.getElementById('header-category-select');
        if (select) select.value = categoryId || '';
        this.renderCategoryFilters();
        this.filterAndRenderBooks();
    }

    handleBrandFilter(brandId) {
        this.selectedBrand = brandId ? parseInt(brandId) : null;
        this.renderBrandFilters();
        this.filterAndRenderBooks();
    }

    handlePriceRangeChange(val) {
        this.maxPrice = parseFloat(val);
        document.getElementById('max-price-display').innerText = this.maxPrice;
        this.filterAndRenderBooks();
    }

    handleSearchInput(query) {
        this.searchQuery = query;
        this.filterAndRenderBooks();
    }

    executeSearch() {
        const input = document.getElementById('header-search-input');
        if (input) this.handleSearchInput(input.value);
    }

    handleSortChange(sortVal) {
        this.currentSort = sortVal;
        this.renderBooksGrid();
    }

    resetFilters() {
        this.selectedCategory = null;
        this.selectedBrand = null;
        this.maxPrice = 100;
        this.searchQuery = '';
        this.currentSort = 'featured';

        const searchInput = document.getElementById('header-search-input');
        if (searchInput) searchInput.value = '';

        const slider = document.getElementById('price-range-slider');
        if (slider) slider.value = 100;
        document.getElementById('max-price-display').innerText = '100';

        const catSelect = document.getElementById('header-category-select');
        if (catSelect) catSelect.value = '';

        this.renderCategoryFilters();
        this.renderBrandFilters();
        this.filterAndRenderBooks();
        this.showToast('Filters have been reset.');
    }

    async filterAndRenderBooks() {
        this.books = await api.getBooks(
            this.selectedCategory,
            this.selectedBrand,
            0,
            this.maxPrice,
            this.searchQuery
        );
        this.renderBooksGrid();
    }

    // -------------------------------------------------------------
    // RENDER BOOKS GRID & HERO
    // -------------------------------------------------------------
    renderBooksGrid() {
        const container = document.getElementById('books-grid-container');
        const countBadge = document.getElementById('catalog-count');
        if (!container) return;

        let displayBooks = [...this.books];

        // Sorting
        if (this.currentSort === 'rating') {
            displayBooks.sort((a, b) => b.rating - a.rating);
        } else if (this.currentSort === 'price-asc') {
            displayBooks.sort((a, b) => a.price - b.price);
        } else if (this.currentSort === 'price-desc') {
            displayBooks.sort((a, b) => b.price - a.price);
        }

        if (countBadge) {
            countBadge.innerText = `Showing ${displayBooks.length} book${displayBooks.length === 1 ? '' : 's'}`;
        }

        if (displayBooks.length === 0) {
            container.innerHTML = `
                <div style="grid-column: 1 / -1; text-align: center; padding: 40px; background: #fff; border-radius: 12px; border: 1px solid var(--border);">
                    <i class="fa-solid fa-book-open" style="font-size: 2.5rem; color: var(--text-light); margin-bottom: 12px;"></i>
                    <h3>No books match your filter criteria</h3>
                    <p style="color: var(--text-muted); margin-bottom: 16px;">Try adjusting your search query, price slider, or publisher filter.</p>
                    <button class="btn btn-outline btn-sm" onclick="app.resetFilters()">Clear Filters</button>
                </div>
            `;
            return;
        }

        container.innerHTML = displayBooks.map(b => `
            <div class="book-card">
                <div class="book-cover-wrapper" onclick="app.showProductDetails(${b.id})">
                    <img src="${b.coverImageUrl}" alt="${b.title}" class="book-cover-img" loading="lazy">
                    <span class="brand-badge">${b.brandName || 'Publisher'}</span>
                </div>
                <div class="book-card-body">
                    <span class="book-category">${b.categoryName}</span>
                    <h3 class="book-title" onclick="app.showProductDetails(${b.id})" title="${b.title}">${b.title}</h3>
                    <span class="book-author">by ${b.author}</span>
                    <div class="book-rating">
                        <i class="fa-solid fa-star"></i>
                        <strong>${b.rating}</strong>
                        <span class="reviews-count">(${b.reviewsCount})</span>
                    </div>

                    <!-- Tentative Delivery Date Tag (Slide 3 & 7) -->
                    <div class="delivery-tag">
                        <i class="fa-solid fa-truck-fast"></i>
                        <span>Get it by <strong>${b.tentativeDeliveryDate || 'Dec 19, 2026'}</strong></span>
                    </div>

                    <div class="book-card-footer">
                        <span class="book-price">$${b.price.toFixed(2)}</span>
                        <button class="add-cart-btn" onclick="app.addToCart(${b.id}, 1)">
                            <i class="fa-solid fa-cart-plus"></i> Add
                        </button>
                    </div>
                </div>
            </div>
        `).join('');
    }

    renderFeaturedHero() {
        const container = document.getElementById('hero-featured-book');
        if (!container || this.books.length === 0) return;

        const book = this.books[0];
        container.innerHTML = `
            <div style="display: flex; gap: 16px; align-items: center;">
                <img src="${book.coverImageUrl}" alt="${book.title}" style="width: 80px; height: 110px; object-fit: cover; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.3);">
                <div>
                    <span style="font-size: 0.72rem; color: #38bdf8; font-weight: 700; text-transform: uppercase;">${book.categoryName}</span>
                    <h4 style="font-size: 1rem; color: #fff; margin-bottom: 4px; font-weight: 700;">${book.title}</h4>
                    <p style="font-size: 0.8rem; color: #cbd5e1; margin-bottom: 8px;">by ${book.author}</p>
                    <div style="display: flex; justify-content: space-between; align-items: center;">
                        <span style="font-size: 1.15rem; font-weight: 800; color: #facc15;">$${book.price.toFixed(2)}</span>
                        <button class="btn btn-sm btn-primary" onclick="app.addToCart(${book.id}, 1)">
                            <i class="fa-solid fa-cart-plus"></i> Quick Add
                        </button>
                    </div>
                </div>
            </div>
        `;
    }

    async renderRecommendations() {
        const container = document.getElementById('recommendations-grid');
        if (!container) return;

        const recs = await api.getRecommendations(this.currentUser.id);
        container.innerHTML = recs.map(b => `
            <div class="book-card" style="border: 1px solid #ddd6fe; box-shadow: none;">
                <div class="book-cover-wrapper" style="height: 160px;" onclick="app.showProductDetails(${b.id})">
                    <img src="${b.coverImageUrl}" alt="${b.title}" class="book-cover-img">
                </div>
                <div class="book-card-body" style="padding: 12px;">
                    <h4 class="book-title" style="font-size: 0.88rem;" onclick="app.showProductDetails(${b.id})">${b.title}</h4>
                    <span class="book-author" style="font-size: 0.75rem;">${b.author}</span>
                    <div class="book-card-footer" style="padding-top: 8px;">
                        <span class="book-price" style="font-size: 1rem;">$${b.price.toFixed(2)}</span>
                        <button class="add-cart-btn" style="padding: 4px 10px; font-size: 0.75rem;" onclick="app.addToCart(${b.id}, 1)">
                            + Basket
                        </button>
                    </div>
                </div>
            </div>
        `).join('');
    }

    // -------------------------------------------------------------
    // PRODUCT DETAILS & RELATED ITEMS MODAL (Slide 6)
    // -------------------------------------------------------------
    async showProductDetails(bookId) {
        const book = await api.getBookById(bookId);
        const related = await api.getRelatedBooks(bookId);
        const container = document.getElementById('product-detail-content');
        if (!container) return;

        container.innerHTML = `
            <div style="display: grid; grid-template-columns: 240px 1fr; gap: 30px; padding: 24px;">
                <div>
                    <img src="${book.coverImageUrl}" alt="${book.title}" style="width: 100%; height: 320px; object-fit: cover; border-radius: 12px; box-shadow: var(--shadow-md);">
                    <div style="margin-top: 14px; text-align: center;">
                        <span class="badge badge-accent" style="width: 100%; justify-content: center; padding: 6px;">
                            <i class="fa-solid fa-shield-check"></i> In Stock (${book.stockQuantity} copies)
                        </span>
                    </div>
                </div>
                <div>
                    <span style="font-size: 0.75rem; color: var(--primary); font-weight: 700; text-transform: uppercase;">${book.categoryName}</span>
                    <h2 style="font-family: var(--font-heading); font-size: 1.5rem; font-weight: 800; margin: 4px 0 8px 0;">${book.title}</h2>
                    <p style="font-size: 0.95rem; color: var(--text-muted); margin-bottom: 12px;">by <strong>${book.author}</strong> • Published by <strong>${book.brandName}</strong> (${book.publicationYear || 2023})</p>
                    <div class="book-rating" style="margin-bottom: 14px; font-size: 0.9rem;">
                        <i class="fa-solid fa-star"></i>
                        <strong>${book.rating}</strong>
                        <span class="reviews-count">(${book.reviewsCount} customer reviews)</span>
                        <span style="margin: 0 8px; color: var(--border);">|</span>
                        <span>ISBN: ${book.isbn}</span>
                    </div>

                    <p style="font-size: 0.92rem; color: var(--text-main); line-height: 1.6; margin-bottom: 20px;">
                        ${book.description}
                    </p>

                    <!-- Delivery Date Tag -->
                    <div class="delivery-notice-box" style="margin-bottom: 20px;">
                        <i class="fa-solid fa-truck-fast" style="font-size: 1.25rem;"></i>
                        <div>
                            <strong>Guaranteed Tentative Delivery Date:</strong>
                            <div>Order today, get it delivered by <strong>${book.tentativeDeliveryDate || 'Dec 19, 2026'}</strong> with Express Shipping.</div>
                        </div>
                    </div>

                    <div style="display: flex; align-items: center; gap: 20px; padding-top: 14px; border-top: 1px solid var(--border);">
                        <span style="font-family: var(--font-heading); font-size: 1.8rem; font-weight: 800; color: var(--text-main);">$${book.price.toFixed(2)}</span>
                        <div style="display: flex; align-items: center; gap: 8px;">
                            <label style="font-size: 0.85rem; font-weight: 600;">Qty:</label>
                            <select id="detail-qty-select" style="padding: 8px 12px; border: 1px solid var(--border); border-radius: 6px; font-weight: 600;">
                                <option value="1">1</option>
                                <option value="2">2</option>
                                <option value="3">3</option>
                                <option value="4">4</option>
                                <option value="5">5</option>
                            </select>
                        </div>
                        <button class="btn btn-primary" onclick="app.addFromDetailModal(${book.id})">
                            <i class="fa-solid fa-bag-shopping"></i> Add to Basket
                        </button>
                    </div>
                </div>
            </div>

            <!-- Related Products Appear for Selection (Slide 3 & 6) -->
            <div style="padding: 24px; background: var(--bg-subtle); border-top: 1px solid var(--border); border-radius: 0 0 var(--radius-lg) var(--radius-lg);">
                <h4 style="font-family: var(--font-heading); font-size: 1rem; font-weight: 800; margin-bottom: 14px;">
                    <i class="fa-solid fa-layer-group"></i> Related Books in This Category
                </h4>
                <div style="display: grid; grid-template-columns: repeat(auto-fill, minmax(160px, 1fr)); gap: 14px;">
                    ${related.map(r => `
                        <div style="background: #fff; padding: 10px; border-radius: 8px; border: 1px solid var(--border); cursor: pointer;" onclick="app.showProductDetails(${r.id})">
                            <img src="${r.coverImageUrl}" alt="${r.title}" style="width: 100%; height: 110px; object-fit: cover; border-radius: 6px; margin-bottom: 6px;">
                            <h5 style="font-size: 0.8rem; font-weight: 700; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">${r.title}</h5>
                            <div style="display: flex; justify-content: space-between; align-items: center; margin-top: 4px;">
                                <span style="font-size: 0.82rem; font-weight: 800; color: var(--primary);">$${r.price.toFixed(2)}</span>
                                <span style="font-size: 0.72rem; color: var(--text-muted);"><i class="fa-solid fa-star" style="color: #f59e0b;"></i> ${r.rating}</span>
                            </div>
                        </div>
                    `).join('')}
                </div>
            </div>
        `;

        document.getElementById('product-detail-modal').style.display = 'flex';
    }

    addFromDetailModal(bookId) {
        const select = document.getElementById('detail-qty-select');
        const qty = select ? parseInt(select.value) : 1;
        this.addToCart(bookId, qty);
        this.closeModal('product-detail-modal');
    }

    // -------------------------------------------------------------
    // SHOPPING CART (Slide 7)
    // -------------------------------------------------------------
    async addToCart(bookId, quantity = 1) {
        const book = await api.getBookById(bookId);
        const existing = this.cart.find(item => item.bookId === bookId);

        if (existing) {
            existing.quantity += quantity;
        } else {
            this.cart.push({
                id: Date.now(),
                bookId: book.id,
                title: book.title,
                author: book.author,
                isbn: book.isbn,
                unitPrice: book.price,
                quantity: quantity,
                coverImageUrl: book.coverImageUrl,
                deliveryEstimateDays: book.deliveryEstimateDays
            });
        }

        this.saveCartToStorage();
        this.showToast(`Added "${book.title}" to your shopping basket.`);
    }

    updateCartQuantity(index, newQty) {
        if (newQty <= 0) {
            this.cart.splice(index, 1);
        } else {
            this.cart[index].quantity = newQty;
        }
        this.saveCartToStorage();
    }

    removeCartItem(index) {
        const title = this.cart[index].title;
        this.cart.splice(index, 1);
        this.saveCartToStorage();
        this.showToast(`Removed "${title}" from basket.`);
    }

    updateCartUI() {
        const count = this.cart.reduce((sum, item) => sum + item.quantity, 0);
        const subtotal = this.cart.reduce((sum, item) => sum + (item.unitPrice * item.quantity), 0);
        const tax = subtotal * 0.08;
        const shipping = subtotal >= 50 || subtotal === 0 ? 0 : 4.99;
        const grandTotal = subtotal + tax + shipping;

        // Nav indicators
        const navCount = document.getElementById('nav-cart-count');
        const navTotal = document.getElementById('nav-cart-total');
        if (navCount) navCount.innerText = count;
        if (navTotal) navTotal.innerText = `$${grandTotal.toFixed(2)}`;

        // Drawer indicators
        const drawerCount = document.getElementById('cart-drawer-count');
        if (drawerCount) drawerCount.innerText = count;
        const subtotalEl = document.getElementById('cart-subtotal');
        if (subtotalEl) subtotalEl.innerText = `$${subtotal.toFixed(2)}`;
        const taxEl = document.getElementById('cart-tax');
        if (taxEl) taxEl.innerText = `$${tax.toFixed(2)}`;
        const shippingEl = document.getElementById('cart-shipping');
        if (shippingEl) shippingEl.innerText = shipping === 0 ? 'FREE' : `$${shipping.toFixed(2)}`;
        const grandTotalEl = document.getElementById('cart-grand-total');
        if (grandTotalEl) grandTotalEl.innerText = `$${grandTotal.toFixed(2)}`;

        // Render Cart Items
        const container = document.getElementById('cart-items-container');
        if (!container) return;

        if (this.cart.length === 0) {
            container.innerHTML = `
                <div style="text-align: center; padding: 40px 10px; color: var(--text-muted);">
                    <i class="fa-solid fa-basket-shopping" style="font-size: 3rem; color: #cbd5e1; margin-bottom: 12px;"></i>
                    <h4>Your basket is empty</h4>
                    <p style="font-size: 0.85rem; margin-top: 4px;">Explore our technical catalog and add your favorite books.</p>
                </div>
            `;
            return;
        }

        container.innerHTML = this.cart.map((item, idx) => `
            <div style="display: flex; gap: 12px; padding: 12px; background: var(--bg-surface); border: 1px solid var(--border); border-radius: 8px;">
                <img src="${item.coverImageUrl}" alt="${item.title}" style="width: 55px; height: 75px; object-fit: cover; border-radius: 4px;">
                <div style="flex: 1;">
                    <h5 style="font-size: 0.88rem; font-weight: 700; margin-bottom: 2px;">${item.title}</h5>
                    <span style="font-size: 0.75rem; color: var(--text-muted); display: block; margin-bottom: 6px;">by ${item.author}</span>
                    <div style="display: flex; justify-content: space-between; align-items: center;">
                        <span style="font-weight: 800; font-size: 0.95rem; color: var(--primary);">$${(item.unitPrice * item.quantity).toFixed(2)}</span>
                        <div style="display: flex; align-items: center; gap: 6px;">
                            <button style="width: 24px; height: 24px; border: 1px solid var(--border); border-radius: 4px; background: #fff; cursor: pointer;" onclick="app.updateCartQuantity(${idx}, ${item.quantity - 1})">-</button>
                            <span style="font-size: 0.85rem; font-weight: 700; width: 18px; text-align: center;">${item.quantity}</span>
                            <button style="width: 24px; height: 24px; border: 1px solid var(--border); border-radius: 4px; background: #fff; cursor: pointer;" onclick="app.updateCartQuantity(${idx}, ${item.quantity + 1})">+</button>
                            <button style="background: none; border: none; color: var(--danger); cursor: pointer; margin-left: 8px;" onclick="app.removeCartItem(${idx})" title="Remove"><i class="fa-solid fa-trash-can"></i></button>
                        </div>
                    </div>
                </div>
            </div>
        `).join('');
    }

    openCartDrawer() {
        document.getElementById('cart-drawer-backdrop').style.display = 'block';
        document.getElementById('cart-drawer').classList.add('open');
    }

    closeCartDrawer() {
        document.getElementById('cart-drawer-backdrop').style.display = 'none';
        document.getElementById('cart-drawer').classList.remove('open');
    }

    // -------------------------------------------------------------
    // CHECKOUT & PAYMENT FLOW (Slides 8, 9, 10)
    // -------------------------------------------------------------
    async openCheckoutModal() {
        if (this.cart.length === 0) {
            this.showToast('Your shopping basket is empty.');
            return;
        }

        this.closeCartDrawer();
        this.savedAddresses = await api.getAddresses();
        this.selectedAddressId = this.savedAddresses[0] ? this.savedAddresses[0].id : null;

        this.renderCheckoutAddresses();
        this.recalculateCheckoutTotals();

        document.getElementById('checkout-modal').style.display = 'flex';
    }

    renderCheckoutAddresses() {
        const container = document.getElementById('checkout-address-list');
        if (!container) return;

        container.innerHTML = this.savedAddresses.map(addr => `
            <label class="address-radio-card ${this.selectedAddressId === addr.id ? 'active' : ''}">
                <input type="radio" name="checkout-addr" value="${addr.id}" ${this.selectedAddressId === addr.id ? 'checked' : ''} onchange="app.handleAddressSelect(${addr.id})">
                <div>
                    <strong>${addr.recipientName}</strong>
                    <div style="font-size: 0.82rem; color: var(--text-muted);">${addr.streetAddress}, ${addr.city}, ${addr.state} ${addr.postalCode}</div>
                    <div style="font-size: 0.78rem; color: var(--text-light);"><i class="fa-solid fa-phone"></i> ${addr.phone || '+1-555-0143'}</div>
                </div>
            </label>
        `).join('');
    }

    handleAddressSelect(addrId) {
        this.selectedAddressId = addrId;
        this.renderCheckoutAddresses();
    }

    showAddAddressForm() {
        const form = document.getElementById('new-address-form-container');
        if (form) form.style.display = form.style.display === 'none' ? 'block' : 'none';
    }

    async saveNewAddress() {
        const name = document.getElementById('new-addr-name').value.trim();
        const phone = document.getElementById('new-addr-phone').value.trim();
        const street = document.getElementById('new-addr-street').value.trim();
        const city = document.getElementById('new-addr-city').value.trim();
        const state = document.getElementById('new-addr-state').value.trim();
        const zip = document.getElementById('new-addr-zip').value.trim();

        if (!name || !street || !city || !state || !zip) {
            this.showToast('Please fill in all address fields.');
            return;
        }

        const newAddr = await api.saveAddress({
            recipientName: name,
            phone: phone,
            streetAddress: street,
            city: city,
            state: state,
            postalCode: zip,
            country: 'United States',
            isDefault: false
        });

        this.savedAddresses.push(newAddr);
        this.selectedAddressId = newAddr.id;
        this.renderCheckoutAddresses();
        this.showAddAddressForm();
        this.showToast('New delivery address saved.');
    }

    handlePaymentMethodChange(method) {
        this.selectedPaymentMethod = method;
        document.querySelectorAll('.payment-method-card').forEach(card => {
            const input = card.querySelector('input');
            if (input && input.value === method) {
                card.classList.add('active');
            } else {
                card.classList.remove('active');
            }
        });

        const cardInputs = document.getElementById('card-inputs-box');
        if (cardInputs) {
            cardInputs.style.display = (method === 'CREDIT_CARD' || method === 'DEBIT_CARD') ? 'block' : 'none';
        }
    }

    applyMaxPoints() {
        const input = document.getElementById('redeem-points-input');
        if (input) {
            input.value = this.giftPointsBalance;
            this.recalculateCheckoutTotals();
        }
    }

    recalculateCheckoutTotals() {
        const subtotal = this.cart.reduce((sum, item) => sum + (item.unitPrice * item.quantity), 0);

        // Calculate Points Discount: 10 points = $1.00
        const pointsInput = document.getElementById('redeem-points-input');
        let points = pointsInput ? parseInt(pointsInput.value) || 0 : 0;
        if (points > this.giftPointsBalance) points = this.giftPointsBalance;
        if (points < 0) points = 0;

        let discount = points * 0.10;
        if (discount > subtotal) discount = subtotal;

        const discountedSubtotal = subtotal - discount;
        const tax = discountedSubtotal * 0.08;
        const shipping = subtotal >= 50 || subtotal === 0 ? 0 : 4.99;
        const grandTotal = discountedSubtotal + tax + shipping;

        // Update elements
        document.getElementById('checkout-subtotal').innerText = `$${subtotal.toFixed(2)}`;
        const discountRow = document.getElementById('checkout-discount-row');
        if (discountRow) {
            discountRow.style.display = discount > 0 ? 'flex' : 'none';
            document.getElementById('checkout-discount').innerText = `-$${discount.toFixed(2)}`;
        }
        document.getElementById('checkout-tax').innerText = `$${tax.toFixed(2)}`;
        document.getElementById('checkout-shipping').innerText = shipping === 0 ? 'FREE' : `$${shipping.toFixed(2)}`;
        document.getElementById('checkout-grand-total').innerText = `$${grandTotal.toFixed(2)}`;

        // Render Checkout Items Preview
        const preview = document.getElementById('checkout-items-preview');
        if (preview) {
            preview.innerHTML = this.cart.map(i => `
                <div style="display: flex; justify-content: space-between; font-size: 0.82rem; margin-bottom: 6px;">
                    <span style="white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 180px;">${i.quantity}x ${i.title}</span>
                    <strong>$${(i.unitPrice * i.quantity).toFixed(2)}</strong>
                </div>
            `).join('');
        }
    }

    async submitOrder() {
        if (!this.selectedAddressId) {
            this.showToast('Please select a delivery address.');
            return;
        }

        const subtotal = this.cart.reduce((sum, item) => sum + (item.unitPrice * item.quantity), 0);
        const pointsInput = document.getElementById('redeem-points-input');
        const points = pointsInput ? parseInt(pointsInput.value) || 0 : 0;
        const discount = Math.min(points * 0.10, subtotal);
        const tax = (subtotal - discount) * 0.08;
        const shipping = subtotal >= 50 ? 0 : 4.99;
        const grandTotal = subtotal - discount + tax + shipping;

        const selectedAddress = this.savedAddresses.find(a => a.id === this.selectedAddressId) || this.savedAddresses[0];

        const payload = {
            shippingAddressId: this.selectedAddressId,
            paymentMethod: this.selectedPaymentMethod,
            redeemPoints: points,
            subtotal: subtotal,
            discountFromPoints: discount,
            taxAmount: tax,
            shippingFee: shipping,
            totalAmountPaid: grandTotal,
            items: [...this.cart],
            shippingAddress: selectedAddress
        };

        const confirmation = await api.checkout(payload);

        // Deduct points from local balance
        if (points > 0) {
            this.giftPointsBalance = Math.max(0, this.giftPointsBalance - points);
            localStorage.setItem('ebookstore_points', this.giftPointsBalance.toString());
        }

        // Add 5% cashback points on purchase
        const earned = Math.floor(grandTotal);
        this.giftPointsBalance += earned;
        localStorage.setItem('ebookstore_points', this.giftPointsBalance.toString());

        // Save order to history
        const orders = await api.getOrderHistory();
        orders.unshift(confirmation);
        localStorage.setItem('ebookstore_orders', JSON.stringify(orders));

        // Clear cart
        this.cart = [];
        this.saveCartToStorage();
        this.updateLoyaltyUI();

        // Close checkout and show confirmation
        this.closeModal('checkout-modal');
        this.showConfirmationModal(confirmation);
    }

    // -------------------------------------------------------------
    // ORDER CONFIRMATION MODAL (Slide 10)
    // -------------------------------------------------------------
    showConfirmationModal(confirmation) {
        const container = document.getElementById('confirmation-modal-content');
        if (!container) return;

        container.innerHTML = `
            <div style="text-align: center; padding: 28px 20px;">
                <div style="width: 64px; height: 64px; background: var(--success-light); color: var(--success); border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 2rem; margin: 0 auto 16px auto;">
                    <i class="fa-solid fa-circle-check"></i>
                </div>
                <span class="badge badge-success" style="font-size: 0.85rem; padding: 4px 14px; margin-bottom: 8px;">Order Confirmed & Paid</span>
                <h2 style="font-family: var(--font-heading); font-size: 1.6rem; font-weight: 800; margin: 8px 0 4px 0;">Thank You For Your Order!</h2>
                <p style="color: var(--text-muted); font-size: 0.9rem;">Order Number: <strong style="color: var(--text-main); font-size: 1rem;">${confirmation.orderNumber}</strong></p>

                <!-- 48-Hour Cancellation Guarantee Box (Slide 3 & 10) -->
                <div style="background: #fffbeb; border: 1px solid #fde68a; border-radius: 10px; padding: 14px; margin: 20px 0; text-align: left;">
                    <div style="display: flex; align-items: center; gap: 8px; color: #b45309; font-weight: 700; font-size: 0.88rem; margin-bottom: 4px;">
                        <i class="fa-solid fa-clock-rotate-left"></i> 48-Hour Order Cancellation Window Active
                    </div>
                    <p style="font-size: 0.8rem; color: #78350f;">You can cancel this order within 48 hours for a 100% instant refund directly from your Order History screen.</p>
                </div>

                <div style="background: var(--bg-subtle); border-radius: 10px; padding: 16px; text-align: left; margin-bottom: 24px;">
                    <div style="display: flex; justify-content: space-between; font-size: 0.85rem; margin-bottom: 6px;">
                        <span style="color: var(--text-muted);">Tentative Delivery Date:</span>
                        <strong>${confirmation.estimatedDeliveryDate || 'Dec 19, 2026'}</strong>
                    </div>
                    <div style="display: flex; justify-content: space-between; font-size: 0.85rem; margin-bottom: 6px;">
                        <span style="color: var(--text-muted);">Payment Method:</span>
                        <strong>${confirmation.paymentMethod} (${confirmation.transactionId})</strong>
                    </div>
                    <div style="display: flex; justify-content: space-between; font-size: 0.85rem; margin-bottom: 6px;">
                        <span style="color: var(--text-muted);">Delivery Address:</span>
                        <strong>${confirmation.shippingAddress.streetAddress}, ${confirmation.shippingAddress.city}</strong>
                    </div>
                    <div style="display: flex; justify-content: space-between; font-size: 0.95rem; font-weight: 800; border-top: 1px dashed var(--border); padding-top: 8px; margin-top: 8px;">
                        <span>Total Paid:</span>
                        <span style="color: var(--primary);">$${(confirmation.totalAmountPaid || confirmation.totalAmount).toFixed(2)}</span>
                    </div>
                </div>

                <div style="display: flex; gap: 12px;">
                    <button class="btn btn-outline btn-block" onclick="app.closeModal('confirmation-modal'); app.showCatalogView();">
                        Continue Shopping
                    </button>
                    <button class="btn btn-primary btn-block" onclick="app.closeModal('confirmation-modal'); app.showOrdersView();">
                        View in Order History <i class="fa-solid fa-arrow-right"></i>
                    </button>
                </div>
            </div>
        `;

        document.getElementById('confirmation-modal').style.display = 'flex';
    }

    // -------------------------------------------------------------
    // ORDER HISTORY & MANAGEMENT VIEW (Slides 3, 6, 10)
    // -------------------------------------------------------------
    async renderOrderHistory() {
        const container = document.getElementById('orders-list-container');
        if (!container) return;

        const orders = await api.getOrderHistory();

        if (orders.length === 0) {
            container.innerHTML = `
                <div style="text-align: center; padding: 60px 20px; background: #fff; border-radius: 12px; border: 1px solid var(--border);">
                    <i class="fa-solid fa-receipt" style="font-size: 3rem; color: #cbd5e1; margin-bottom: 12px;"></i>
                    <h3>No orders found</h3>
                    <p style="color: var(--text-muted); margin-bottom: 16px;">You haven't placed any orders yet.</p>
                    <button class="btn btn-primary" onclick="app.showCatalogView()">Browse Books</button>
                </div>
            `;
            return;
        }

        container.innerHTML = orders.map(order => {
            const isConfirmed = order.status === 'CONFIRMED' || order.status === 'PROCESSING';
            const isCanceled = order.status === 'CANCELED';
            const isDelivered = order.status === 'DELIVERED';

            let statusBadge = '<span class="badge badge-success"><i class="fa-solid fa-circle-check"></i> Confirmed</span>';
            if (isCanceled) statusBadge = '<span class="badge badge-danger"><i class="fa-solid fa-ban"></i> Canceled & Refunded</span>';
            if (isDelivered) statusBadge = '<span class="badge badge-accent"><i class="fa-solid fa-box"></i> Delivered</span>';

            const formattedDate = new Date(order.orderDate).toLocaleDateString('en-US', {
                month: 'short', day: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit'
            });

            return `
                <div class="order-history-card">
                    <div class="order-card-top">
                        <div>
                            <span class="order-number">${order.orderNumber}</span>
                            <span class="order-date" style="display: block;">Placed on ${formattedDate}</span>
                        </div>
                        <div>
                            ${statusBadge}
                        </div>
                    </div>

                    <div style="display: grid; grid-template-columns: 1fr auto; gap: 20px; align-items: center;">
                        <div style="display: flex; flex-direction: column; gap: 8px;">
                            ${order.items.map(item => `
                                <div style="display: flex; align-items: center; gap: 12px;">
                                    <img src="${item.coverImageUrl}" alt="${item.title}" style="width: 40px; height: 55px; object-fit: cover; border-radius: 4px;">
                                    <div>
                                        <strong style="font-size: 0.88rem;">${item.title}</strong>
                                        <div style="font-size: 0.78rem; color: var(--text-muted);">${item.quantity} copy @ $${item.unitPrice.toFixed(2)}</div>
                                    </div>
                                </div>
                            `).join('')}
                        </div>

                        <div style="text-align: right;">
                            <span style="font-size: 0.78rem; color: var(--text-muted); display: block;">Total Paid</span>
                            <span style="font-family: var(--font-heading); font-size: 1.3rem; font-weight: 800; color: var(--primary);">$${(order.totalAmount || order.totalAmountPaid).toFixed(2)}</span>
                        </div>
                    </div>

                    <div class="order-actions-row">
                        <!-- Buy It Again Button (Slide 3 & 6) -->
                        <button class="btn btn-primary btn-sm" onclick="app.handleBuyItAgain('${order.id}')">
                            <i class="fa-solid fa-arrows-rotate"></i> Buy It Again
                        </button>

                        <!-- Cancel Order Within 48 Hours Button (Slide 3 & 10) -->
                        ${order.canCancel && !isCanceled ? `
                            <button class="btn btn-outline btn-sm" style="color: var(--danger); border-color: #fca5a5;" onclick="app.handleCancelOrder('${order.id}')">
                                <i class="fa-solid fa-ban"></i> Cancel Order (${order.hoursRemainingToCancel ? order.hoursRemainingToCancel.toFixed(1) : '48'}h left)
                            </button>
                        ` : ''}

                        <span style="font-size: 0.78rem; color: var(--text-muted); margin-left: auto; align-self: center;">
                            <i class="fa-solid fa-truck"></i> Est. Delivery: ${order.estimatedDeliveryDate || 'Dec 19, 2026'}
                        </span>
                    </div>
                </div>
            `;
        }).join('');
    }

    // -------------------------------------------------------------
    // BUY IT AGAIN FEATURE (Slide 3 & 6)
    // -------------------------------------------------------------
    async handleBuyItAgain(orderId) {
        const orders = await api.getOrderHistory();
        const target = orders.find(o => o.id == orderId || o.orderNumber == orderId);

        if (!target) {
            this.showToast('Order not found.');
            return;
        }

        target.items.forEach(item => {
            this.addToCart(item.bookId, item.quantity);
        });

        this.showToast(`Re-added ${target.items.length} item(s) from order ${target.orderNumber} to your basket!`);
        this.openCartDrawer();
    }

    // -------------------------------------------------------------
    // 48-HOUR ORDER CANCELLATION (Slide 3 & 10)
    // -------------------------------------------------------------
    async handleCancelOrder(orderId) {
        if (!confirm('Are you sure you want to cancel this order within the 48-hour window? A 100% refund will be issued.')) {
            return;
        }

        try {
            const result = await api.cancelOrder(orderId, 'Customer requested cancellation within 48h');
            this.showToast(result.message);
            await this.renderOrderHistory();
            this.updateLoyaltyUI();
        } catch (e) {
            this.showToast('Unable to cancel order: ' + e.message);
        }
    }

    // -------------------------------------------------------------
    // LOYALTY & UI HELPERS
    // -------------------------------------------------------------
    updateLoyaltyUI() {
        const navPoints = document.getElementById('nav-points-val');
        const checkoutPoints = document.getElementById('checkout-points-balance');

        const text = `${this.giftPointsBalance} pts ($${(this.giftPointsBalance * 0.10).toFixed(2)})`;
        if (navPoints) navPoints.innerText = text;
        if (checkoutPoints) checkoutPoints.innerText = `${this.giftPointsBalance} Points ($${(this.giftPointsBalance * 0.10).toFixed(2)} discount)`;
    }

    showLoyaltyModal() {
        alert(`Your Gift Points Balance: ${this.giftPointsBalance} Points\nMonetary Value: $${(this.giftPointsBalance * 0.10).toFixed(2)}\n\nYou earn 1 Point for every $1 spent at checkout! Redeem points anytime during checkout.`);
    }

    handleUserMenuClick() {
        alert(`Signed in as: ${this.currentUser.name} (${this.currentUser.email})\nLoyalty Points: ${this.giftPointsBalance} pts`);
    }

    closeModal(modalId) {
        const modal = document.getElementById(modalId);
        if (modal) modal.style.display = 'none';
    }

    showToast(message) {
        const container = document.getElementById('toast-container');
        if (!container) return;

        const toast = document.createElement('div');
        toast.className = 'toast';
        toast.innerHTML = `<i class="fa-solid fa-circle-info" style="color: #38bdf8;"></i> <span>${message}</span>`;
        container.appendChild(toast);

        setTimeout(() => {
            toast.style.opacity = '0';
            setTimeout(() => toast.remove(), 300);
        }, 3200);
    }
}

// Global App Instance
const app = new EBookstoreApp();
