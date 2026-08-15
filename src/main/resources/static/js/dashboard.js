// Redirect if not logged in
if (!localStorage.getItem('jwt_token')) {
    window.location.href = '/index.html';
}

const alertBox = document.getElementById('alert-box');
let currentUser = null;
let currentSearchKeyword = '';
let currentPage = 0;

function showAlert(message, type = 'error') {
    alertBox.textContent = message;
    alertBox.className = `alert ${type}`;
    if (type === 'success') {
        setTimeout(() => { alertBox.className = 'alert hidden'; }, 4000);
    }
}

async function loadProfile() {
    try {
        currentUser = await window.api.users.getMe();
        
        // Populate UI
        document.getElementById('nav-username').textContent = currentUser.username;
        document.getElementById('role-badge').textContent = currentUser.role;
        
        document.getElementById('profile-username').textContent = currentUser.username;
        document.getElementById('profile-email').textContent = currentUser.email;
        document.getElementById('profile-fullname').textContent = currentUser.fullName || 'N/A';
        document.getElementById('profile-joined').textContent = new Date(currentUser.createdAt).toLocaleDateString();

        // Show Admin section if applicable
        if (currentUser.role === 'ADMIN') {
            document.getElementById('admin-section').style.display = 'block';
            fetchUsers(0);
        }
    } catch (error) {
        console.error("Failed to load profile", error);
    }
}

async function fetchUsers(page) {
    try {
        currentSearchKeyword = document.getElementById('search-input').value;
        const pageData = await window.api.users.getAll(page, 10, currentSearchKeyword);
        renderUserTable(pageData);
    } catch (error) {
        showAlert(error.message);
    }
}

function renderUserTable(pageData) {
    const tbody = document.getElementById('user-table-body');
    tbody.innerHTML = '';
    
    pageData.content.forEach(user => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${user.id}</td>
            <td>${user.username}</td>
            <td>${user.email}</td>
            <td><span class="user-role-badge">${user.role}</span></td>
            <td>${new Date(user.createdAt).toLocaleDateString()}</td>
            <td>
                ${user.id !== currentUser.id ? `<button class="btn btn-danger" style="padding: 0.3rem 0.6rem; font-size: 0.8rem; width: auto;" onclick="deleteUser(${user.id})">Delete</button>` : 'You'}
            </td>
        `;
        tbody.appendChild(tr);
    });

    renderPagination(pageData);
}

function renderPagination(pageData) {
    const pagination = document.getElementById('pagination');
    pagination.innerHTML = '';

    const prevBtn = document.createElement('button');
    prevBtn.className = 'page-btn';
    prevBtn.textContent = 'Prev';
    prevBtn.disabled = pageData.pageNumber === 0;
    prevBtn.onclick = () => fetchUsers(pageData.pageNumber - 1);
    pagination.appendChild(prevBtn);

    const info = document.createElement('span');
    info.style.padding = '0.5rem';
    info.textContent = `Page ${pageData.pageNumber + 1} of ${pageData.totalPages}`;
    pagination.appendChild(info);

    const nextBtn = document.createElement('button');
    nextBtn.className = 'page-btn';
    nextBtn.textContent = 'Next';
    nextBtn.disabled = pageData.last;
    nextBtn.onclick = () => fetchUsers(pageData.pageNumber + 1);
    pagination.appendChild(nextBtn);
}

async function deleteUser(id) {
    if (confirm("Are you sure you want to delete this user?")) {
        try {
            await window.api.users.delete(id);
            showAlert('User deleted successfully', 'success');
            fetchUsers(currentPage); // reload table
        } catch (error) {
            showAlert(error.message);
        }
    }
}

async function logout() {
    try {
        await window.api.auth.logout();
    } catch (e) {} // ignore errors on logout
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('username');
    localStorage.removeItem('user_role');
    window.location.href = '/index.html';
}

// Modals
function openEditProfileModal() {
    document.getElementById('edit-username').value = currentUser.username;
    document.getElementById('edit-email').value = currentUser.email;
    document.getElementById('edit-fullname').value = currentUser.fullName || '';
    document.getElementById('edit-profile-modal').classList.add('active');
}

function openChangePasswordModal() {
    document.getElementById('change-password-form').reset();
    document.getElementById('change-password-modal').classList.add('active');
}

function closeModals() {
    document.getElementById('edit-profile-modal').classList.remove('active');
    document.getElementById('change-password-modal').classList.remove('active');
}

// Form submits
document.getElementById('edit-profile-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
        const details = {
            username: document.getElementById('edit-username').value,
            email: document.getElementById('edit-email').value,
            fullName: document.getElementById('edit-fullname').value,
            role: currentUser.role // keep role same
        };
        await window.api.users.updateMe(details);
        showAlert('Profile updated successfully', 'success');
        closeModals();
        loadProfile(); // reload profile
    } catch (error) {
        alert(error.message);
    }
});

document.getElementById('change-password-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
        const passwords = {
            oldPassword: document.getElementById('old-password').value,
            newPassword: document.getElementById('new-password').value
        };
        await window.api.users.changePassword(currentUser.id, passwords);
        showAlert('Password changed successfully', 'success');
        closeModals();
    } catch (error) {
        alert(error.message);
    }
});

// Init
window.onload = loadProfile;
