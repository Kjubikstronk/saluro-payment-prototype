(function () {
    // Use shared configuration
    const CONTEXT_PATH = window.SALURO_CONFIG?.CONTEXT_PATH || '';
    const BACKEND_ORIGIN = window.SALURO_CONFIG?.BACKEND_ORIGIN || window.location.origin;
    const CODES_API_BASE_URL = `${BACKEND_ORIGIN}${CONTEXT_PATH}/api/codes`;
    const ADMIN_API_BASE_URL = `${BACKEND_ORIGIN}${CONTEXT_PATH}/api/admin`;

    // Function to redeem a deposit code
    async function redeemDepositCode(code) {
        try {
            const token = sessionStorage.getItem('authToken');
            if (!token) {
                throw new Error('Not authenticated');
            }

            const response = await fetch(`${CODES_API_BASE_URL}/deposit/redeem`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ code })
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || 'Failed to redeem code');
            }

            const data = await response.json();
            document.dispatchEvent(new Event('transactionCompleted'));
            return data;
        } catch (error) {
            console.error('Error redeeming deposit code:', error);
            throw error;
        }
    }

    // Function to generate a withdrawal code
    async function generateWithdrawalCode(amount) {
        try {
            const token = sessionStorage.getItem('authToken');
            if (!token) {
                throw new Error('Not authenticated');
            }

            const response = await fetch(`${CODES_API_BASE_URL}/withdraw/generate`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ amount: parseFloat(amount) })
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || 'Failed to generate withdrawal code');
            }

            const data = await response.json();
            document.dispatchEvent(new Event('transactionCompleted'));
            return data;
        } catch (error) {
            console.error('Error generating withdrawal code:', error);
            throw error;
        }
    }

    // Function to get user's withdrawal codes
    async function getUserWithdrawalCodes() {
        try {
            const token = sessionStorage.getItem('authToken');
            if (!token) {
                throw new Error('Not authenticated');
            }

            const response = await fetch(`${CODES_API_BASE_URL}/withdraw`, {
                method: 'GET',
                headers: {
                    'Accept': 'application/json',
                    'Authorization': `Bearer ${token}`
                }
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || 'Failed to fetch withdrawal codes');
            }

            return await response.json();
        } catch (error) {
            console.error('Error fetching withdrawal codes:', error);
            throw error;
        }
    }

    // Function to generate deposit code (admin only)
    async function generateDepositCode(amount) {
        try {
            const token = sessionStorage.getItem('authToken');
            if (!token) {
                throw new Error('Not authenticated');
            }

            const response = await fetch(`${ADMIN_API_BASE_URL}/codes/deposit/generate`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ amount: parseFloat(amount) })
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || 'Failed to generate deposit code');
            }

            return await response.json();
        } catch (error) {
            console.error('Error generating deposit code:', error);
            throw error;
        }
    }

    // Function to redeem withdrawal code (admin only)
    async function redeemWithdrawalCode(code) {
        try {
            const token = sessionStorage.getItem('authToken');
            if (!token) {
                throw new Error('Not authenticated');
            }

            const response = await fetch(`${ADMIN_API_BASE_URL}/codes/withdraw/redeem`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ code })
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || 'Failed to redeem withdrawal code');
            }

            return await response.json();
        } catch (error) {
            console.error('Error redeeming withdrawal code:', error);
            throw error;
        }
    }

    // expose globals used elsewhere
    window.redeemDepositCode = redeemDepositCode;
    window.generateWithdrawalCode = generateWithdrawalCode;
    window.getUserWithdrawalCodes = getUserWithdrawalCodes;
    window.generateDepositCode = generateDepositCode;
    window.redeemWithdrawalCode = redeemWithdrawalCode;
})();

