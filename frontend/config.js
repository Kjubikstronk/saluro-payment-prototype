// Shared configuration utility for frontend scripts
(function () {
    'use strict';

    // Get context path from URL
    function getContextPath() {
        const pathParts = window.location.pathname.split('/').filter(Boolean);
        if (pathParts.length === 0) {
            return '';
        }
        const firstSegment = pathParts[0];
        if (firstSegment.endsWith('.html')) {
            return '';
        }
        return `/${firstSegment}`;
    }

    // Get backend origin based on environment
    function getBackendOrigin() {
        // Development mode: if port is 5500, backend is on localhost:8080
        // BUT: if hostname is not localhost/127.0.0.1, use same hostname (for remote access)
        if (window.location.port === '5500') {
            const isLocalhost = window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1';
            const backendOrigin = isLocalhost ? 'http://localhost:8080' : `${window.location.protocol}//${window.location.hostname}:8080`;
            return backendOrigin;
        }

        // Production/Docker mode: backend is on same hostname, different port
        // For Docker Compose, backend is accessible via same hostname on port 8080
        const protocol = window.location.protocol;
        const hostname = window.location.hostname;
        const port = '8080';

        // If we're on standard HTTP/HTTPS ports, use explicit backend port
        if (window.location.port === '' || window.location.port === '80' || window.location.port === '443') {
            const backendOrigin = `${protocol}//${hostname}:${port}`;
            return backendOrigin;
        }

        // Otherwise, try same origin (for reverse proxy setups)
        // Fallback to constructing URL with port 8080
        const backendOrigin = `${protocol}//${hostname}:${port}`;
        return backendOrigin;
    }

    // Expose configuration on window object
    if (!window.SALURO_CONFIG) {
        const contextPath = getContextPath();
        const backendOrigin = getBackendOrigin();
        window.SALURO_CONFIG = {
            CONTEXT_PATH: contextPath,
            BACKEND_ORIGIN: backendOrigin,
            getContextPath: getContextPath,
            getBackendOrigin: getBackendOrigin
        };
    }
})();
