let selectedRole = 'TOURIST';

function fillDemoAccount(role) {
  const userInput = document.getElementById('loginUsername');
  const pwdInput = document.getElementById('loginPassword');
  if (role === 'ADMIN') {
    userInput.value = 'admin';
  } else {
    userInput.value = 'tourist';
  }
  pwdInput.value = 'admin123';
}

function bindRolePicker() {
  const cards = Array.from(document.querySelectorAll('.role-card'));
  cards.forEach(card => {
    card.addEventListener('click', () => {
      selectedRole = card.dataset.role;
      cards.forEach(c => c.classList.remove('active'));
      card.classList.add('active');
      fillDemoAccount(selectedRole);
    });
  });
}

function validateIdentityCard(identityCard) {
  return /^(\d{17}[\dXx]|\d{15})$/.test(identityCard);
}

async function loadCurrentUser() {
  try {
    const res = await apiFetch('/api/auth/me', { method: 'GET' });
    if (res.data.role === 'TOURIST') {
      window.location.href = '/tourist.html';
      return;
    }
    if (res.data.role === 'ADMIN') {
      window.location.href = '/admin.html';
      return;
    }
  } catch (e) {
    // Stay on login page.
  }
}

document.getElementById('loginForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    const payload = {
      username: document.getElementById('loginUsername').value.trim(),
      password: document.getElementById('loginPassword').value
    };
    const res = await apiFetch('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify(payload)
    });

    showAlert('登录成功，正在跳转...');
    if (res.data.role === 'ADMIN') {
      window.location.href = '/admin.html';
    } else {
      window.location.href = '/tourist.html';
    }
  } catch (err) {
    showAlert(err.message, 'danger');
  }
});

document.getElementById('registerForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  try {
    const identityCard = document.getElementById('regIdentityCard').value.trim();
    if (!validateIdentityCard(identityCard)) {
      showAlert('身份证号格式不正确，请输入15位或18位号码', 'danger');
      return;
    }

    const payload = {
      username: document.getElementById('regUsername').value.trim(),
      realName: document.getElementById('regRealName').value.trim(),
      phone: document.getElementById('regPhone').value.trim(),
      password: document.getElementById('regPassword').value,
      identityCard
    };
    await apiFetch('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload)
    });
    showAlert('注册成功，请切换到登录页登录');
    document.getElementById('registerForm').reset();
    document.getElementById('login-tab').click();
  } catch (err) {
    showAlert(err.message, 'danger');
  }
});

bindRolePicker();
fillDemoAccount(selectedRole);
loadCurrentUser();
