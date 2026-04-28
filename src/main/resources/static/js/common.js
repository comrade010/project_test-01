function showAlert(message, type = 'success') {
  const container = document.getElementById('alertContainer');
  if (!container) {
    alert(message);
    return;
  }
  container.innerHTML = `<div class="alert alert-${type} alert-dismissible fade show" role="alert">
    ${message}
    <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
  </div>`;
}

async function apiFetch(url, options = {}) {
  const method = (options.method || 'GET').toUpperCase();
  let finalUrl = url;
  if (method === 'GET') {
    const connector = url.includes('?') ? '&' : '?';
    finalUrl = `${url}${connector}_t=${Date.now()}`;
  }

  const finalOptions = {
    headers: {
      ...(options.headers || {})
    },
    credentials: 'include',
    cache: 'no-store',
    method,
    ...options
  };

  if (finalOptions.body && !finalOptions.headers['Content-Type']) {
    finalOptions.headers['Content-Type'] = 'application/json';
  }

  const response = await fetch(finalUrl, finalOptions);
  const text = await response.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch (e) {
    throw new Error(`服务返回格式异常（HTTP ${response.status}）`);
  }

  if (!response.ok) {
    throw new Error((data && data.message) || `请求失败（HTTP ${response.status}）`);
  }
  if (!data || typeof data.success !== 'boolean') {
    throw new Error('服务返回格式异常');
  }
  if (!data.success) {
    throw new Error(data.message || '请求失败');
  }
  return data;
}

async function checkLogin(requiredRole) {
  try {
    const res = await apiFetch('/api/auth/me', { method: 'GET' });
    const role = res.data.role;
    if (requiredRole && role !== requiredRole) {
      window.location.href = '/index.html';
      return null;
    }
    return res.data;
  } catch (e) {
    window.location.href = '/index.html';
    return null;
  }
}

function statusText(status) {
  const map = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回',
    CANCELED: '已取消'
  };
  return map[status] || status;
}
