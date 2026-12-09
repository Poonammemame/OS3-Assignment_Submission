// Configure backend API base URL.
// When served directly by Spring Boot (port 8080/4000), use same-origin ('').
// When served separately from Eclipse / Node dev server (e.g., localhost:3000) or file://,
// point to the Spring Boot backend running in STS (default http://localhost:8080).
(function () {
  const { protocol, port } = window.location;
  const isPackagedWithBackend = protocol.startsWith('http') && (port === '8080' || port === '4000');
  const savedUrl = localStorage.getItem('taskpulse_api_url');
  window.TASKPULSE_API_BASE = isPackagedWithBackend ? '' : (savedUrl || 'http://localhost:8080');
})();
