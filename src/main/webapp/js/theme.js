// Apply theme immediately before DOMContentLoaded to avoid flash
(function() {
    var stored = localStorage.getItem('theme');
    var prefersDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
    var theme = stored || (prefersDark ? 'dark' : 'light');
    if (theme === 'dark') {
        document.documentElement.setAttribute('data-theme', 'dark');
    } else {
        document.documentElement.removeAttribute('data-theme');
    }
})();

document.addEventListener('DOMContentLoaded', function() {
    var btn = document.getElementById('theme-toggle');
    if (!btn) return;

    var iconEl = btn.querySelector('i');

    function updateButtonLabel(theme) {
        if (!btn) return;
        // Update icon class
        if (iconEl) {
            if (theme === 'dark') {
                iconEl.className = 'ph ph-sun';
            } else {
                iconEl.className = 'ph ph-moon';
            }
        }
        // Update text label if present
        var labelEl = btn.querySelector('.theme-label');
        if (labelEl) {
            labelEl.textContent = theme === 'dark' ? 'Modo Claro' : 'Modo Oscuro';
        }
    }

    // Sync button state on load
    var currentTheme = document.documentElement.getAttribute('data-theme') || 'light';
    updateButtonLabel(currentTheme);

    btn.addEventListener('click', function() {
        var now = document.documentElement.getAttribute('data-theme');
        var next = now === 'dark' ? 'light' : 'dark';
        if (next === 'dark') {
            document.documentElement.setAttribute('data-theme', 'dark');
        } else {
            document.documentElement.removeAttribute('data-theme');
        }
        localStorage.setItem('theme', next);
        updateButtonLabel(next);
    });
});
