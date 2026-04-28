let currentUser = null;
let visitorModalInstance = null;
let pendingReservation = null;

function safeValue(value, fallback) {
  return value === undefined || value === null || value === '' ? fallback : value;
}

function validateIdentityCard(identityCard) {
  return /^(\d{17}[\dXx]|\d{15})$/.test(identityCard);
}

function validatePhone(phone) {
  return /^1\d{10}$/.test(phone);
}

function getTicketCountValue() {
  const input = document.getElementById('ticketCount');
  const value = Number(input.value);
  if (!Number.isInteger(value) || value < 1) {
    return 1;
  }
  if (value > 5) {
    return 5;
  }
  return value;
}

function normalizeTicketCount() {
  const input = document.getElementById('ticketCount');
  const normalized = getTicketCountValue();
  input.value = String(normalized);
  return normalized;
}

function buildVisitorModalInputs(count) {
  const container = document.getElementById('visitorModalList');
  const existingValues = [];

  Array.from(container.querySelectorAll('.visitor-item')).forEach(function (item) {
    existingValues.push({
      realName: item.querySelector('.visitor-name')?.value || '',
      identityCard: item.querySelector('.visitor-identity')?.value || '',
      phone: item.querySelector('.visitor-phone')?.value || ''
    });
  });

  container.innerHTML = '';
  for (let i = 0; i < count; i += 1) {
    const visitor = existingValues[i] || { realName: '', identityCard: '', phone: '' };
    const wrapper = document.createElement('div');
    wrapper.className = 'col-12 visitor-item border rounded p-2 bg-light';
    wrapper.innerHTML =
      '<div class="small text-muted mb-2">预约对象 ' + (i + 1) + '</div>' +
      '<div class="row g-2">' +
      '<div class="col-md-4"><input type="text" class="form-control visitor-name" placeholder="姓名" maxlength="30" value="' + visitor.realName + '" required></div>' +
      '<div class="col-md-4"><input type="text" class="form-control visitor-identity" placeholder="身份证号" maxlength="18" value="' + visitor.identityCard + '" required></div>' +
      '<div class="col-md-4"><input type="text" class="form-control visitor-phone" placeholder="手机号" maxlength="11" value="' + visitor.phone + '" required></div>' +
      '</div>';
    container.appendChild(wrapper);
  }
}

function collectModalVisitors() {
  const items = Array.from(document.querySelectorAll('#visitorModalList .visitor-item'));
  return items.map(function (item, index) {
    const realName = (item.querySelector('.visitor-name')?.value || '').trim();
    const identityCard = (item.querySelector('.visitor-identity')?.value || '').trim().toUpperCase();
    const phone = (item.querySelector('.visitor-phone')?.value || '').trim();

    if (!realName) {
      throw new Error('第' + (index + 1) + '位预约对象姓名不能为空');
    }
    if (!validateIdentityCard(identityCard)) {
      throw new Error('第' + (index + 1) + '位预约对象身份证号格式不正确');
    }
    if (!validatePhone(phone)) {
      throw new Error('第' + (index + 1) + '位预约对象手机号格式不正确');
    }

    return {
      realName,
      identityCard,
      phone
    };
  });
}

async function loadSlots() {
  const res = await apiFetch('/api/public/timeslots', { method: 'GET' });
  const slotSelect = document.getElementById('slotId');
  slotSelect.innerHTML = '';
  (res.data || []).forEach(function (slot) {
    const option = document.createElement('option');
    option.value = slot.id;
    option.textContent = slot.slotName + ' (' + slot.startTime + ' - ' + slot.endTime + ')，上限' + slot.maxVisitors + '人';
    slotSelect.appendChild(option);
  });
}

async function loadCapacity() {
  const visitDate = document.getElementById('visitDate').value;
  if (!visitDate) {
    return;
  }

  const res = await apiFetch('/api/public/capacity?visitDate=' + visitDate, { method: 'GET' });
  const data = res.data || {};

  const summary = document.getElementById('dailyCapacitySummary');
  summary.innerHTML = '当日总接待上限：<strong>' + safeValue(data.dailyMaxVisitors, 0) + '</strong> 人，' +
    '已预约：<strong>' + safeValue(data.dailyUsedVisitors, 0) + '</strong> 人，' +
    '剩余：<strong class="text-success">' + safeValue(data.dailyRemainingVisitors, 0) + '</strong> 人';

  const tbody = document.getElementById('capacityTableBody');
  tbody.innerHTML = '';

  const slotList = Array.isArray(data.slotCapacities) ? data.slotCapacities : [];
  if (slotList.length === 0) {
    tbody.innerHTML = '<tr><td colspan="2" class="text-center text-muted py-2">暂无可预约时段</td></tr>';
    return;
  }

  slotList.forEach(function (slot) {
    const tr = document.createElement('tr');
    const slotText = safeValue(slot.slotName, '-') + ' (' + safeValue(slot.startTime, '--:--') + '-' + safeValue(slot.endTime, '--:--') + ')';
    tr.innerHTML =
      '<td>' + slotText + '</td>' +
      '<td><strong>' + safeValue(slot.slotRemainingVisitors, 0) + '</strong> / ' + safeValue(slot.slotMaxVisitors, 0) + '</td>';
    tbody.appendChild(tr);
  });
}

async function loadMyReservations() {
  const res = await apiFetch('/api/reservations/mine', { method: 'GET' });
  const list = Array.isArray(res.data) ? res.data : [];
  const tbody = document.getElementById('reservationTableBody');
  tbody.innerHTML = '';

  if (list.length === 0) {
    tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-4">暂无预约记录</td></tr>';
    return;
  }

  list.forEach(function (item) {
    const tr = document.createElement('tr');
    const slotName = item.slotName || (item.timeSlot && item.timeSlot.slotName) || '-';
    const startTime = item.startTime || (item.timeSlot && item.timeSlot.startTime) || '--:--';
    const endTime = item.endTime || (item.timeSlot && item.timeSlot.endTime) || '--:--';
    const slotText = slotName + ' (' + startTime + '-' + endTime + ')';
    const canCancel = item.status === 'PENDING' || item.status === 'APPROVED';

    tr.innerHTML =
      '<td>' + safeValue(item.id, '-') + '</td>' +
      '<td>' + safeValue(item.visitDate, '-') + '</td>' +
      '<td>' + slotText + '</td>' +
      '<td>' + safeValue(item.ticketCount, '-') + '</td>' +
      '<td>' + statusText(item.status) + '</td>' +
      '<td>' + safeValue(item.reviewRemark, '-') + '</td>' +
      '<td>' + (canCancel ? ('<button class="btn btn-sm btn-outline-danger" onclick="cancelReservation(' + item.id + ')">取消</button>') : '-') + '</td>';

    tbody.appendChild(tr);
  });
}

async function cancelReservation(id) {
  if (!confirm('确认取消该预约吗？')) {
    return;
  }
  try {
    await apiFetch('/api/reservations/' + id + '/cancel', { method: 'POST' });
    showAlert('取消成功');
    await loadMyReservations();
    await loadCapacity();
  } catch (e) {
    showAlert(e.message, 'danger');
  }
}

document.getElementById('reservationForm').addEventListener('submit', function (e) {
  e.preventDefault();
  try {
    const ticketCount = normalizeTicketCount();
    pendingReservation = {
      visitDate: document.getElementById('visitDate').value,
      slotId: Number(document.getElementById('slotId').value),
      ticketCount
    };

    buildVisitorModalInputs(ticketCount);
    visitorModalInstance.show();
  } catch (e2) {
    showAlert(e2.message, 'danger');
  }
});

document.getElementById('visitorModalForm').addEventListener('submit', async function (e) {
  e.preventDefault();
  try {
    if (!pendingReservation) {
      throw new Error('预约上下文已失效，请重新发起预约');
    }

    const visitors = collectModalVisitors();
    if (visitors.length !== pendingReservation.ticketCount) {
      throw new Error('预约人数与预约对象数量不一致');
    }

    const payload = {
      visitDate: pendingReservation.visitDate,
      slotId: pendingReservation.slotId,
      ticketCount: pendingReservation.ticketCount,
      visitors
    };

    await apiFetch('/api/reservations', {
      method: 'POST',
      body: JSON.stringify(payload)
    });

    visitorModalInstance.hide();
    pendingReservation = null;
    showAlert('预约提交成功，等待管理员审核');
    await loadMyReservations();
    await loadCapacity();
  } catch (e2) {
    showAlert(e2.message, 'danger');
  }
});

document.getElementById('visitorModal').addEventListener('hidden.bs.modal', function () {
  pendingReservation = null;
});

document.getElementById('visitDate').addEventListener('change', async function () {
  try {
    await loadCapacity();
  } catch (e) {
    showAlert('剩余名额加载失败：' + e.message, 'warning');
  }
});

document.getElementById('refreshBtn').addEventListener('click', async function () {
  try {
    await loadMyReservations();
    await loadCapacity();
    showAlert('预约记录和剩余名额已刷新');
  } catch (e) {
    showAlert('刷新失败：' + e.message, 'danger');
  }
});

document.getElementById('logoutBtn').addEventListener('click', async function () {
  await apiFetch('/api/auth/logout', { method: 'POST' });
  window.location.href = '/index.html';
});

(async function init() {
  currentUser = await checkLogin('TOURIST');
  if (!currentUser) {
    return;
  }
  document.getElementById('welcomeText').textContent = '欢迎，' + currentUser.realName;

  visitorModalInstance = new bootstrap.Modal(document.getElementById('visitorModal'));

  const today = new Date().toISOString().split('T')[0];
  document.getElementById('visitDate').setAttribute('min', today);
  document.getElementById('visitDate').value = today;

  let failed = 0;
  try { await loadSlots(); } catch (e) { failed += 1; }
  try { await loadCapacity(); } catch (e) { failed += 1; }
  try { await loadMyReservations(); } catch (e) { failed += 1; }

  if (failed > 0) {
    showAlert('部分数据加载失败，请点击刷新重试', 'warning');
  }
})();
