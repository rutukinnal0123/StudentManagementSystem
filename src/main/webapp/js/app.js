/* ============================================================================
   Student Management System - Client-Side Interactions
   No inline script handlers are used so strict Content-Security-Policy holds.
   ============================================================================ */

document.addEventListener("DOMContentLoaded", function () {
    initRoleSwitcher();
    initPasswordToggles();
    initPasswordStrengthMeter();
    initConfirmPasswordCheck();
    initMobileSidebar();
    initDeleteConfirmModal();
    initCourseProgressBars();
    initBootstrapValidation();
});

/**
 * Login page Admin / Student segmented role toggle.
 */
function initRoleSwitcher() {
    var roleInput = document.getElementById("loginTypeInput");
    var buttons = document.querySelectorAll("[data-login-role]");
    var heading = document.getElementById("loginCardTitle");
    var subtitle = document.getElementById("loginCardSubtitle");
    var registerHint = document.getElementById("studentRegisterHint");

    if (!roleInput || buttons.length === 0) {
        return;
    }

    function applyRole(role) {
        roleInput.value = role;
        buttons.forEach(function (btn) {
            var isActive = btn.getAttribute("data-login-role") === role;
            btn.classList.toggle("active", isActive);
            btn.setAttribute("aria-selected", isActive ? "true" : "false");
        });

        if (role === "admin") {
            if (heading) heading.textContent = "Administrator Sign In";
            if (subtitle) subtitle.textContent = "Manage student records, accounts, and academic statistics.";
            if (registerHint) registerHint.classList.add("d-none");
        } else {
            if (heading) heading.textContent = "Student Sign In";
            if (subtitle) subtitle.textContent = "Access your dashboard, profile, and contact information.";
            if (registerHint) registerHint.classList.remove("d-none");
        }
    }

    buttons.forEach(function (btn) {
        btn.addEventListener("click", function () {
            applyRole(btn.getAttribute("data-login-role"));
        });
    });

    applyRole(roleInput.value === "admin" ? "admin" : "student");
}

/**
 * Show/hide password toggle buttons using data-toggle-password="<inputId>".
 */
function initPasswordToggles() {
    var toggleButtons = document.querySelectorAll("[data-toggle-password]");
    toggleButtons.forEach(function (btn) {
        btn.addEventListener("click", function () {
            var targetId = btn.getAttribute("data-toggle-password");
            var input = document.getElementById(targetId);
            if (!input) return;

            var isHidden = input.type === "password";
            input.type = isHidden ? "text" : "password";
            btn.setAttribute("aria-label", isHidden ? "Hide password" : "Show password");
            btn.textContent = isHidden ? "Hide" : "Show";
        });
    });
}

/**
 * Live password strength indicator on Registration and Admin Add/Edit forms.
 */
function initPasswordStrengthMeter() {
    var passwordInput = document.getElementById("password");
    var bar = document.getElementById("passwordStrengthBar");
    var label = document.getElementById("passwordStrengthLabel");

    if (!passwordInput || !bar || !label) {
        return;
    }

    passwordInput.addEventListener("input", function () {
        var val = passwordInput.value || "";
        var score = 0;
        if (val.length >= 8) score++;
        if (/[A-Z]/.test(val)) score++;
        if (/[a-z]/.test(val)) score++;
        if (/[0-9]/.test(val)) score++;
        if (/[^A-Za-z0-9\s]/.test(val)) score++;

        if (val.length === 0) {
            bar.style.width = "0%";
            bar.style.backgroundColor = "#e2e8f0";
            label.textContent = "";
        } else if (score <= 2) {
            bar.style.width = "30%";
            bar.style.backgroundColor = "#dc2626";
            label.textContent = "Weak";
            label.className = "small fw-semibold text-danger";
        } else if (score <= 4) {
            bar.style.width = "65%";
            bar.style.backgroundColor = "#d97706";
            label.textContent = "Moderate (add missing character types)";
            label.className = "small fw-semibold text-warning";
        } else {
            bar.style.width = "100%";
            bar.style.backgroundColor = "#16a34a";
            label.textContent = "Strong password";
            label.className = "small fw-semibold text-success";
        }
    });
}

/**
 * Client-side confirmation check for Registration form passwords.
 */
function initConfirmPasswordCheck() {
    var passwordInput = document.getElementById("password");
    var confirmInput = document.getElementById("confirmPassword");
    var feedback = document.getElementById("confirmPasswordFeedback");

    if (!passwordInput || !confirmInput) {
        return;
    }

    function checkMatch() {
        if (!confirmInput.value) {
            confirmInput.setCustomValidity("");
            if (feedback) feedback.textContent = "";
            return;
        }
        if (confirmInput.value !== passwordInput.value) {
            confirmInput.setCustomValidity("Passwords do not match.");
            if (feedback) {
                feedback.textContent = "Passwords do not match.";
                feedback.className = "small text-danger mt-1";
            }
        } else {
            confirmInput.setCustomValidity("");
            if (feedback) {
                feedback.textContent = "Passwords match.";
                feedback.className = "small text-success mt-1";
            }
        }
    }

    passwordInput.addEventListener("input", checkMatch);
    confirmInput.addEventListener("input", checkMatch);
}

/**
 * Responsive mobile sidebar drawer toggle for Admin module.
 */
function initMobileSidebar() {
    var sidebar = document.getElementById("adminSidebar");
    var toggleBtn = document.getElementById("sidebarToggleBtn");
    var backdrop = document.getElementById("sidebarBackdrop");

    if (!sidebar || !toggleBtn || !backdrop) {
        return;
    }

    function closeSidebar() {
        sidebar.classList.remove("open");
        backdrop.classList.remove("show");
    }

    toggleBtn.addEventListener("click", function () {
        var open = sidebar.classList.toggle("open");
        backdrop.classList.toggle("show", open);
    });

    backdrop.addEventListener("click", closeSidebar);
}

/**
 * Populates the Bootstrap 5 Delete Confirmation modal with the selected student's ID & name.
 * Submission happens via POST form containing the CSRF token.
 */
function initDeleteConfirmModal() {
    var modalEl = document.getElementById("deleteStudentModal");
    if (!modalEl) {
        return;
    }

    var idInput = document.getElementById("deleteStudentIdInput");
    var idText = document.getElementById("deleteStudentIdText");
    var nameText = document.getElementById("deleteStudentNameText");

    modalEl.addEventListener("show.bs.modal", function (event) {
        var trigger = event.relatedTarget;
        if (!trigger) return;

        var studentId = trigger.getAttribute("data-student-id") || "";
        var studentName = trigger.getAttribute("data-student-name") || "this student";

        if (idInput) idInput.value = studentId;
        if (idText) idText.textContent = "#" + studentId;
        if (nameText) nameText.textContent = studentName;
    });
}

/**
 * Applies progress bar widths from data-percent attributes without inline style attributes.
 */
function initCourseProgressBars() {
    var bars = document.querySelectorAll("[data-progress-percent]");
    bars.forEach(function (bar) {
        var pct = parseFloat(bar.getAttribute("data-progress-percent") || "0");
        if (isNaN(pct) || pct < 0) pct = 0;
        if (pct > 100) pct = 100;
        bar.style.width = pct + "%";
    });
}

/**
 * Adds light client-side Bootstrap validation UX while still relying on server-side checks.
 */
function initBootstrapValidation() {
    var forms = document.querySelectorAll("form.needs-validation");
    forms.forEach(function (form) {
        form.addEventListener("submit", function (event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add("was-validated");
        });
    });
}
