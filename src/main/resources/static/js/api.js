const API = {
    getToken: () => localStorage.getItem('prepai_token'),
    getUser: () => JSON.parse(localStorage.getItem('prepai_user') || 'null'),
    setAuth: (data) => {
        localStorage.setItem('prepai_token', data.token);
        localStorage.setItem('prepai_user', JSON.stringify({
            name: data.name,
            email: data.email,
            role: data.role,
            dailyHours: data.dailyHours
        }));
    },
    logout: () => {
        localStorage.removeItem('prepai_token');
        localStorage.removeItem('prepai_user');
        window.location.href = '/login.html';
    },
    requireAuth: () => {
        if (!API.getToken()) {
            window.location.href = '/login.html';
            return false;
        }
        return true;
    },
    async request(url, options = {}) {
        const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
        const token = API.getToken();
        if (token) headers['Authorization'] = `Bearer ${token}`;
        const res = await fetch(url, { ...options, headers });
        if (res.status === 401) {
            API.logout();
            throw new Error('Unauthorized');
        }
        const data = await res.json().catch(() => ({}));
        if (!res.ok) throw new Error(data.error || 'Request failed');
        return data;
    }
};
