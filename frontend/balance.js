(function () {
    // Use shared configuration
    const CONTEXT_PATH = window.SALURO_CONFIG?.CONTEXT_PATH || '';
    const BACKEND_ORIGIN = window.SALURO_CONFIG?.BACKEND_ORIGIN || window.location.origin;
    const USER_API_BASE_URL = `${BACKEND_ORIGIN}${CONTEXT_PATH}/api/user`;

    // Function to fetch user's balance
    async function fetchUserBalance() {
        try {
            const token = sessionStorage.getItem('authToken');
            if (!token) {
                throw new Error('Not authenticated');
            }

            const fetchUrl = `${USER_API_BASE_URL}/me`;

            const response = await fetch(fetchUrl, {
                method: 'GET',
                headers: {
                    'Accept': 'application/json',
                    'Authorization': `Bearer ${token}`
                }
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || 'Failed to fetch balance');
            }

            const data = await response.json();
            checkAdminStatus(data);
            return data.balance;
        } catch (error) {
            console.error('Error fetching balance:', error);
            throw error;
        }
    }

    // Function to update balance display
    async function updateBalanceDisplay() {
        const token = sessionStorage.getItem('authToken');
        if (!token) {
            return;
        }

        try {
            const balance = await fetchUserBalance();
            const balanceElement = document.getElementById('balanceAmount');
            if (balanceElement) {
                const formattedBalance = `${Number(balance).toFixed(2)} SC`;
                balanceElement.textContent = formattedBalance;
            }
        } catch (error) {
            console.error('Error updating balance display:', error);
            const balanceElement = document.getElementById('balanceAmount');
            if (balanceElement) {
                balanceElement.textContent = 'Error loading balance';
            }
        }
    }

    // Function to initialize balance updates
    function initializeBalance() {
        // Update balance immediately
        updateBalanceDisplay();

        // Update balance every 30 seconds
        const intervalId = setInterval(updateBalanceDisplay, 30000);

        // Store the interval ID to clear it if needed
        window.balanceUpdateInterval = intervalId;
    }

    // Check if user is admin and update UI
    async function checkAdminStatus(data) {
        if (data && data.admin) {
            const adminPanel = document.getElementById('adminPanel');
            const codeSystem = document.getElementById('codeSystemSection');
            if (codeSystem) codeSystem.style.display = 'block';
            if (adminPanel) adminPanel.style.display = 'block';
        }
    }

    // Listen for successful transactions to update balance
    document.addEventListener('transactionCompleted', () => {
        updateBalanceDisplay();
    });

    // Initialize when the DOM is loaded
    document.addEventListener('DOMContentLoaded', () => {
        const token = sessionStorage.getItem('authToken');
        const username = sessionStorage.getItem('username');

        if (token && username) {
            initializeBalance();
        }
    });

    // expose globals needed elsewhere
    window.updateBalanceDisplay = updateBalanceDisplay;
    window.initializeBalance = initializeBalance;
})();
