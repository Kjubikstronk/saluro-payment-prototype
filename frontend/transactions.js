(function () {
    // Use shared configuration
    const CONTEXT_PATH = window.SALURO_CONFIG?.CONTEXT_PATH || '';
    const BACKEND_ORIGIN = window.SALURO_CONFIG?.BACKEND_ORIGIN || window.location.origin;
    // Base URL for transaction endpoints
    const TRANSACTION_API_BASE_URL = `${BACKEND_ORIGIN}${CONTEXT_PATH}/api/transactions`;
    const USER_API_BASE_URL = `${BACKEND_ORIGIN}${CONTEXT_PATH}/api/user`;

    // Function to create a transaction (transfer money)
    async function createTransaction(sender, receiver, amount, description) {
        try {
            const token = sessionStorage.getItem('authToken');
            if (!token) {
                throw new Error('Not authenticated');
            }

            const fetchUrl = `${TRANSACTION_API_BASE_URL}/transfer`;

            const response = await fetch(fetchUrl, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Accept': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({
                    recipientUsername: receiver,
                    amount: parseFloat(amount),
                    note: description || ''
                })
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || 'Transfer failed');
            }

            const data = await response.json();

            // Dispatch event for balance update
            document.dispatchEvent(new Event('transactionCompleted'));

            return data;
        } catch (error) {
            console.error('Transaction error:', error);
            throw error;
        }
    }

    function createElement(tag, className, text = '') {
        const element = document.createElement(tag);
        element.className = className;
        element.textContent = text;
        return element;
    }

    // Function to update transaction history display
    async function updateTransactionHistory() {
        try {
            const token = sessionStorage.getItem('authToken');
            if (!token) {
                return;
            }

            const response = await fetch(`${USER_API_BASE_URL}/transactions?limit=10`, {
                method: 'GET',
                headers: {
                    'Accept': 'application/json',
                    'Authorization': `Bearer ${token}`
                }
            });

            if (!response.ok) {
                const errorData = await response.json().catch(() => ({}));
                throw new Error(errorData.message || 'Failed to fetch transaction history');
            }

            const transactions = await response.json();

            // Update the transaction list in the dashboard
            const transactionList = document.getElementById('transactionList');
            if (!transactionList) {
                return;
            }

            if (transactions && transactions.length > 0) {
                transactionList.innerHTML = '';

                transactions.forEach(transaction => {
                    const transactionItem = document.createElement('div');
                    transactionItem.className = 'transaction-item';

                    let sign = '';
                    let amountClass = '';
                    let displayInfo = '';
                    const username = sessionStorage.getItem('username');

                    if (transaction.type === 'DEPOSIT') {
                        sign = '+';
                        amountClass = 'positive';
                        displayInfo = 'Deposit';
                    } else if (transaction.type === 'WITHDRAWAL') {
                        sign = '-';
                        amountClass = 'negative';
                        displayInfo = 'Withdrawal';
                    } else {
                        // TRANSFER or default
                        const isSender = transaction.sender === username;
                        sign = isSender ? '-' : '+';
                        amountClass = isSender ? 'negative' : 'positive';
                        const otherUser = isSender ? transaction.recipient : transaction.sender;
                        displayInfo = `${isSender ? 'To' : 'From'}: ${otherUser}`;
                    }

                    const amount = parseFloat(transaction.amount);

                    // Clean up metadata to remove redundant prefixes
                    let metadataDisplay = transaction.metadata || '';
                    metadataDisplay = metadataDisplay.replace('Deposit code: ', '').replace('Withdrawal code: ', '');

                    // Usernames and notes come from other users: only ever insert them as text
                    const info = createElement('div', 'transaction-info');
                    info.append(createElement('div', 'transaction-user', displayInfo));
                    if (metadataDisplay) {
                        const description = createElement('div', 'transaction-description', metadataDisplay);
                        description.title = transaction.metadata;
                        info.append(description);
                    }

                    const details = createElement('div', 'transaction-details-right');
                    details.append(
                        createElement('div', `transaction-amount ${amountClass}`, `${sign}${amount.toFixed(2)} SC`),
                        createElement('div', 'transaction-date', new Date(transaction.createdAt).toLocaleString())
                    );

                    transactionItem.append(info, details);
                    transactionList.appendChild(transactionItem);
                });
            } else {
                transactionList.innerHTML = '<div style="text-align: center; padding: 20px; color: #666;">No transactions yet</div>';
            }
        } catch (error) {
            console.error('Error fetching transaction history:', error);
            const transactionList = document.getElementById('transactionList');
            if (transactionList) {
                transactionList.innerHTML = '<div style="text-align: center; padding: 20px; color: #d32f2f;">Error loading transactions</div>';
            }
        }
    }

    // Initialize transaction history when DOM is loaded
    document.addEventListener('DOMContentLoaded', () => {
        const token = sessionStorage.getItem('authToken');
        if (token) {
            updateTransactionHistory();
        }
    });

    // expose globals for UI handlers
    window.createTransaction = createTransaction;
    window.updateTransactionHistory = updateTransactionHistory;
})();

