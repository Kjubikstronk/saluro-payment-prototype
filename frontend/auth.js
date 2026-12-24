(function () {
    document.addEventListener('DOMContentLoaded', () => {
        const loginForm = document.getElementById('loginForm');
        const registerForm = document.getElementById('registerForm');
        const loginModal = document.getElementById('loginModal');
        const registerModal = document.getElementById('registerModal');
        const loginBtn = document.getElementById('loginBtn');
        const registerBtn = document.getElementById('registerBtn');
        const logoutBtn = document.getElementById('logoutBtn');
        const userInfo = document.getElementById('userInfo');
        const authButtons = document.getElementById('authButtons');
        const username = document.getElementById('username');
        const closeButtons = document.getElementsByClassName('close');

        // Use shared configuration
        const CONTEXT_PATH = window.SALURO_CONFIG?.CONTEXT_PATH || '';
        const BACKEND_ORIGIN = window.SALURO_CONFIG?.BACKEND_ORIGIN || window.location.origin;

        const API_BASE_URL = `${BACKEND_ORIGIN}${CONTEXT_PATH}/api/auth`;
        const DASHBOARD_PATH = `${CONTEXT_PATH || ''}/dashboard.html`;
        const HOME_PATH = CONTEXT_PATH ? `${CONTEXT_PATH}/` : '/';

        function navigateToDashboard() {
            window.location.href = DASHBOARD_PATH.startsWith('/')
                ? `${window.location.origin}${DASHBOARD_PATH}`
                : `${window.location.origin}/${DASHBOARD_PATH}`;
        }

        function navigateToHome() {
            const target = HOME_PATH.startsWith('/')
                ? `${window.location.origin}${HOME_PATH}`
                : `${window.location.origin}/${HOME_PATH}`;
            window.location.href = target;
        }

        // Check authentication status on page load
        checkAuthStatus();

        // Modal control
        if (loginBtn) {
            loginBtn.addEventListener('click', () => {
                if (loginModal) loginModal.style.display = 'block';
            });
        }

        if (registerBtn) {
            registerBtn.addEventListener('click', () => {
                if (registerModal) registerModal.style.display = 'block';
            });
        }

        // Close modals
        Array.from(closeButtons).forEach(button => {
            button.addEventListener('click', () => {
                if (loginModal) loginModal.style.display = 'none';
                if (registerModal) registerModal.style.display = 'none';
            });
        });

        window.addEventListener('click', (event) => {
            if (event.target === loginModal && loginModal) {
                loginModal.style.display = 'none';
            }
            if (event.target === registerModal && registerModal) {
                registerModal.style.display = 'none';
            }
        });

        // Login form submission
        if (loginForm) {
            loginForm.addEventListener('submit', async (e) => {
                await handleLogin(e);
            });
        }

        // Register form submission
        if (registerForm) {
            registerForm.addEventListener('submit', async (e) => {
                e.preventDefault();

                const username = document.getElementById('registerUsername')?.value;
                const password = document.getElementById('registerPassword')?.value;

                try {
                    const response = await fetch(`${API_BASE_URL}/register`, {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json',
                            'Accept': 'application/json'
                        },
                        body: JSON.stringify({ username, password })
                    });

                    if (!response.ok) {
                        const errorData = await response.json().catch(() => ({}));
                        throw new Error(errorData.message || `HTTP error! status: ${response.status}`);
                    }

                    const data = await response.json();

                    if (data.token && data.user) {
                        sessionStorage.setItem('authToken', data.token);
                        sessionStorage.setItem('username', data.user.username);
                        // Backend returns 'admin' (boolean)
                        const isAdmin = data.user.admin !== undefined ? data.user.admin : data.user.isAdmin;
                        sessionStorage.setItem('isAdmin', String(isAdmin));
                        if (registerModal) registerModal.style.display = 'none';
                        checkAuthStatus();
                        registerForm.reset();
                        navigateToDashboard();
                    } else {
                        showError(registerForm, 'Registration failed - invalid response');
                    }
                } catch (error) {
                    console.error('Registration error:', error);
                    showError(registerForm, error.message || 'An error occurred. Please try again.');
                }
            });
        }

        // Logout functionality
        if (logoutBtn) {
            logoutBtn.addEventListener('click', () => {
                sessionStorage.removeItem('authToken');
                sessionStorage.removeItem('username');
                sessionStorage.removeItem('isAdmin');
                navigateToHome();
            });
        }

        function checkAuthStatus() {
            const token = sessionStorage.getItem('authToken');
            const storedUsername = sessionStorage.getItem('username');

            // Only update UI elements if they exist (index.html has them, dashboard.html doesn't)
            if (userInfo && authButtons && username) {
                if (token) {
                    userInfo.style.display = 'flex';
                    authButtons.style.display = 'none';
                    username.textContent = storedUsername || 'User';

                    // If we're on the index page and logged in, redirect to dashboard
                    if (window.location.pathname.endsWith('/') || window.location.pathname.endsWith('/index.html')) {
                        navigateToDashboard();
                    }
                } else {
                    userInfo.style.display = 'none';
                    authButtons.style.display = 'flex';
                }
            } else {
                // On dashboard.html or other pages without auth UI elements
                // Just handle redirects based on auth status
                if (!token && (window.location.pathname.endsWith('/dashboard.html') || window.location.pathname.includes('/dashboard.html'))) {
                    navigateToHome();
                } else if (token && (window.location.pathname.endsWith('/') || window.location.pathname.endsWith('/index.html'))) {
                    navigateToDashboard();
                }
            }
        }

        async function handleLogin(event) {
            event.preventDefault();
            const username = document.getElementById('loginUsername')?.value;
            const password = document.getElementById('loginPassword')?.value;

            try {
                const response = await fetch(`${API_BASE_URL}/login`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Accept': 'application/json'
                    },
                    body: JSON.stringify({ username, password })
                });

                if (!response.ok) {
                    const errorData = await response.json().catch(() => ({}));
                    throw new Error(errorData.message || `HTTP error! status: ${response.status}`);
                }

                const data = await response.json();
                if (data.token && data.user) {
                    sessionStorage.setItem('authToken', data.token);
                    sessionStorage.setItem('username', data.user.username);
                    // Backend returns 'admin' (boolean)
                    const isAdmin = data.user.admin !== undefined ? data.user.admin : data.user.isAdmin;
                    sessionStorage.setItem('isAdmin', String(isAdmin));
                    if (loginModal) loginModal.style.display = 'none';
                    checkAuthStatus();
                    loginForm?.reset();
                    navigateToDashboard();
                } else {
                    showError(loginForm, 'Login failed - invalid response');
                }
            } catch (error) {
                console.error('Login error:', error);
                showError(loginForm, error.message || 'An error occurred. Please try again.');
            }
        }
    });

    function showError(form, message) {
        if (!form) return;
        const errorDiv = form.querySelector('.error-message') || document.createElement('div');
        errorDiv.className = 'error-message';
        errorDiv.textContent = message;
        if (!form.querySelector('.error-message')) {
            form.appendChild(errorDiv);
        }
    }
})();
