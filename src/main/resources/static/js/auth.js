// Redirect if already logged in
if (localStorage.getItem('jwt_token')) {
    window.location.href = '/dashboard.html';
}

const loginForm = document.getElementById('login-form');
const registerForm = document.getElementById('register-form');
const alertBox = document.getElementById('alert-box');

function showAlert(message, type = 'error') {
    alertBox.textContent = message;
    alertBox.className = `alert ${type}`;
    // Auto hide after 5 seconds if success
    if (type === 'success') {
        setTimeout(() => { alertBox.className = 'alert hidden'; }, 5000);
    }
}

function switchTab(tabName) {
    document.getElementById('tab-login').classList.remove('active');
    document.getElementById('tab-register').classList.remove('active');
    
    if (tabName === 'login') {
        document.getElementById('tab-login').classList.add('active');
        loginForm.classList.remove('hidden');
        registerForm.classList.add('hidden');
        document.querySelector('.auth-header h1').textContent = 'Welcome Back';
    } else {
        document.getElementById('tab-register').classList.add('active');
        registerForm.classList.remove('hidden');
        loginForm.classList.add('hidden');
        document.querySelector('.auth-header h1').textContent = 'Create Account';
    }
    alertBox.className = 'alert hidden'; // hide alerts on switch
}

loginForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const btn = document.getElementById('login-btn');
    btn.textContent = 'Signing in...';
    btn.disabled = true;

    try {
        const credentials = {
            username: document.getElementById('login-username').value,
            password: document.getElementById('login-password').value
        };

        const data = await window.api.auth.login(credentials);
        
        // Save to local storage
        localStorage.setItem('jwt_token', data.accessToken);
        localStorage.setItem('username', data.username);
        localStorage.setItem('user_role', data.role);

        showAlert('Login successful! Redirecting...', 'success');
        setTimeout(() => {
            window.location.href = '/dashboard.html';
        }, 800);
        
    } catch (error) {
        showAlert(error.message);
        btn.textContent = 'Sign In';
        btn.disabled = false;
    }
});

registerForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const btn = document.getElementById('register-btn');
    btn.textContent = 'Creating...';
    btn.disabled = true;

    try {
        const details = {
            username: document.getElementById('reg-username').value,
            email: document.getElementById('reg-email').value,
            fullName: document.getElementById('reg-fullname').value,
            password: document.getElementById('reg-password').value
        };

        const successMessage = await window.api.auth.register(details);
        
        showAlert(successMessage, 'success');
        registerForm.reset();
        setTimeout(() => switchTab('login'), 2000);
        
    } catch (error) {
        showAlert(error.message);
    } finally {
        btn.textContent = 'Create Account';
        btn.disabled = false;
    }
});
