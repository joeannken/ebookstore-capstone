/**
 * E-Bookstore API Client & Network Service
 * Handles Spring Boot REST communication with graceful local fallback
 */

class ApiService {
    constructor() {
        this.baseUrl = '/api'; // Relative URL when hosted on same Spring Boot origin
        this.token = localStorage.getItem('ebookstore_token') || null;
        this.userId = localStorage.getItem('ebookstore_user_id') || 1;
        this.isBackendOnline = false;
        this.checkBackendHealth();
    }

    async checkBackendHealth() {
        try {
            const res = await fetch(`${this.baseUrl}/categories`, { method: 'GET', signal: AbortSignal.timeout(1500) });
            if (res.ok) {
                this.isBackendOnline = true;
                this.updateStatusBadge(true);
            } else {
                this.isBackendOnline = false;
                this.updateStatusBadge(false);
            }
        } catch (e) {
            this.isBackendOnline = false;
            this.updateStatusBadge(false);
        }
    }

    updateStatusBadge(isOnline) {
        const badge = document.getElementById('api-status-badge');
        if (badge) {
            if (isOnline) {
                badge.className = 'badge badge-success';
                badge.innerHTML = '<i class="fa-solid fa-circle-check"></i> Connected (Spring Boot & PostgreSQL)';
            } else {
                badge.className = 'badge badge-accent';
                badge.innerHTML = '<i class="fa-solid fa-bolt"></i> Interactive Mode (Local Engine Active)';
            }
        }
    }

    getHeaders() {
        const headers = { 'Content-Type': 'application/json', 'X-User-Id': this.userId };
        if (this.token) {
            headers['Authorization'] = `Bearer ${this.token}`;
        }
        return headers;
    }

    async getCategories() {
        if (this.isBackendOnline) {
            try {
                const res = await fetch(`${this.baseUrl}/categories`, { headers: this.getHeaders() });
                if (res.ok) return await res.json();
            } catch (e) { console.warn('API error, using local fallback', e); }
        }
        return MOCK_CATEGORIES;
    }

    async getBrands() {
        if (this.isBackendOnline) {
            try {
                const res = await fetch(`${this.baseUrl}/brands`, { headers: this.getHeaders() });
                if (res.ok) return await res.json();
            } catch (e) { console.warn('API error, using local fallback', e); }
        }
        return MOCK_BRANDS;
    }

    async getBooks(categoryId = null, brandId = null, minPrice = null, maxPrice = null, query = null) {
        if (this.isBackendOnline) {
            try {
                const params = new URLSearchParams();
                if (categoryId) params.append('categoryId', categoryId);
                if (brandId) params.append('brandId', brandId);
                if (minPrice) params.append('minPrice', minPrice);
                if (maxPrice) params.append('maxPrice', maxPrice);
                if (query) params.append('query', query);

                const res = await fetch(`${this.baseUrl}/books?${params.toString()}`, { headers: this.getHeaders() });
                if (res.ok) return await res.json();
            } catch (e) { console.warn('API error, using local fallback', e); }
        }

        // Local filtering
        return MOCK_BOOKS.filter(b => {
            if (categoryId && b.categoryId !== parseInt(categoryId)) return false;
            if (brandId && b.brandId !== parseInt(brandId)) return false;
            if (minPrice && b.price < parseFloat(minPrice)) return false;
            if (maxPrice && b.price > parseFloat(maxPrice)) return false;
            if (query && query.trim() !== '') {
                const q = query.toLowerCase().trim();
                const matchTitle = b.title.toLowerCase().includes(q);
                const matchAuthor = b.author.toLowerCase().includes(q);
                const matchIsbn = b.isbn.includes(q);
                if (!matchTitle && !matchAuthor && !matchIsbn) return false;
            }
            return true;
        });
    }

    async getBookById(id) {
        if (this.isBackendOnline) {
            try {
                const res = await fetch(`${this.baseUrl}/books/${id}`, { headers: this.getHeaders() });
                if (res.ok) return await res.json();
            } catch (e) { console.warn('API error, using local fallback', e); }
        }
        return MOCK_BOOKS.find(b => b.id === parseInt(id)) || MOCK_BOOKS[0];
    }

    async getRelatedBooks(bookId) {
        if (this.isBackendOnline) {
            try {
                const res = await fetch(`${this.baseUrl}/books/${bookId}/related`, { headers: this.getHeaders() });
                if (res.ok) return await res.json();
            } catch (e) { console.warn('API error, using local fallback', e); }
        }
        const current = MOCK_BOOKS.find(b => b.id === parseInt(bookId)) || MOCK_BOOKS[0];
        return MOCK_BOOKS.filter(b => b.categoryId === current.categoryId && b.id !== current.id);
    }

    async getRecommendations(userId = 1) {
        if (this.isBackendOnline) {
            try {
                const res = await fetch(`${this.baseUrl}/recommendations/user/${userId}`, { headers: this.getHeaders() });
                if (res.ok) return await res.json();
            } catch (e) { console.warn('API error, using local fallback', e); }
        }
        // Return top-rated / AI books as recommendations
        return MOCK_BOOKS.filter(b => b.rating >= 4.8).slice(0, 4);
    }

    async getGiftPoints(userId = 1) {
        if (this.isBackendOnline) {
            try {
                const res = await fetch(`${this.baseUrl}/gift-points`, { headers: this.getHeaders() });
                if (res.ok) return await res.json();
            } catch (e) { console.warn('API error, using local fallback', e); }
        }
        const saved = localStorage.getItem('ebookstore_points');
        const balance = saved !== null ? parseInt(saved) : 250;
        return { pointsBalance: balance, pointsRate: 0.10, maxRedeemableValue: balance * 0.10 };
    }

    async getAddresses(userId = 1) {
        if (this.isBackendOnline) {
            try {
                const res = await fetch(`${this.baseUrl}/addresses`, { headers: this.getHeaders() });
                if (res.ok) return await res.json();
            } catch (e) { console.warn('API error, using local fallback', e); }
        }
        const saved = localStorage.getItem('ebookstore_addresses');
        return saved ? JSON.parse(saved) : MOCK_ADDRESSES;
    }

    async saveAddress(addressData) {
        if (this.isBackendOnline) {
            try {
                const res = await fetch(`${this.baseUrl}/addresses`, {
                    method: 'POST',
                    headers: this.getHeaders(),
                    body: JSON.stringify(addressData)
                });
                if (res.ok) return await res.json();
            } catch (e) { console.warn('API error, using local fallback', e); }
        }
        const current = await this.getAddresses();
        const newAddr = { ...addressData, id: Date.now() };
        current.push(newAddr);
        localStorage.setItem('ebookstore_addresses', JSON.stringify(current));
        return newAddr;
    }

    async checkout(checkoutPayload) {
        if (this.isBackendOnline) {
            try {
                const res = await fetch(`${this.baseUrl}/orders/checkout`, {
                    method: 'POST',
                    headers: this.getHeaders(),
                    body: JSON.stringify(checkoutPayload)
                });
                if (res.ok) return await res.json();
            } catch (e) { console.warn('API error, using local fallback', e); }
        }

        // Local checkout processing
        const orderNum = `ORD-2026-${Math.floor(10000 + Math.random() * 90000)}`;
        const now = new Date();
        const deliveryDate = new Date(now.getTime() + 3 * 86400000).toLocaleDateString('en-US', { month: 'short', day: '2-digit', year: 'numeric' });

        return {
            orderId: Date.now(),
            orderNumber: orderNum,
            status: 'CONFIRMED',
            orderDate: now.toISOString(),
            estimatedDeliveryDate: deliveryDate,
            subtotal: checkoutPayload.subtotal,
            discountFromPoints: checkoutPayload.discountFromPoints,
            pointsRedeemed: checkoutPayload.redeemPoints || 0,
            taxAmount: checkoutPayload.taxAmount,
            shippingFee: checkoutPayload.shippingFee,
            totalAmountPaid: checkoutPayload.totalAmountPaid,
            transactionId: `TXN-${Math.floor(10000 + Math.random() * 90000)}-CONF`,
            paymentMethod: checkoutPayload.paymentMethod,
            canCancel: true,
            hoursRemainingToCancel: 48.0,
            items: checkoutPayload.items,
            shippingAddress: checkoutPayload.shippingAddress
        };
    }

    async getOrderHistory() {
        if (this.isBackendOnline) {
            try {
                const res = await fetch(`${this.baseUrl}/orders`, { headers: this.getHeaders() });
                if (res.ok) return await res.json();
            } catch (e) { console.warn('API error, using local fallback', e); }
        }
        const saved = localStorage.getItem('ebookstore_orders');
        return saved ? JSON.parse(saved) : MOCK_ORDERS;
    }

    async cancelOrder(orderId, reason = '') {
        if (this.isBackendOnline) {
            try {
                const res = await fetch(`${this.baseUrl}/orders/${orderId}/cancel`, {
                    method: 'POST',
                    headers: this.getHeaders(),
                    body: JSON.stringify({ reason })
                });
                if (res.ok) return await res.json();
            } catch (e) { console.warn('API error, using local fallback', e); }
        }

        const orders = await this.getOrderHistory();
        const target = orders.find(o => o.id === orderId || o.orderNumber === orderId);
        if (target) {
            target.status = 'CANCELED';
            target.canCancel = false;
            target.hoursRemainingToCancel = 0;
            localStorage.setItem('ebookstore_orders', JSON.stringify(orders));

            // Restore gift points
            if (target.pointsRedeemed > 0) {
                const points = await this.getGiftPoints();
                const newBal = points.pointsBalance + target.pointsRedeemed;
                localStorage.setItem('ebookstore_points', newBal.toString());
            }

            return {
                orderId: target.id,
                orderNumber: target.orderNumber,
                status: 'CANCELED',
                refundAmount: target.totalAmount || target.totalAmountPaid,
                pointsRestored: target.pointsRedeemed || 0,
                message: 'Order canceled successfully within 48 hours. Refund initiated.'
            };
        }
        throw new Error('Order not found or non-cancellable');
    }
}

const api = new ApiService();
