let slotsCache = [];
let periodStatsChart = null;

function safeValue(value, fallback) {
  return value === undefined || value === null || value === '' ? fallback : value;
}

function maskIdentityCard(identityCard) {
  const card = safeValue(identityCard, '');
  if (!card) {
    return '-';
  }
  if (card.length <= 8) {
    return card;
  }
  return card.slice(0, 4) + '********' + card.slice(-4);
}

function renderStats(stats) {
  const cards = [
    { title: '棰勭害鎬绘暟', value: safeValue(stats.totalReservations, 0), color: 'primary' },
    { title: '寰呭鏍?, value: safeValue(stats.pendingCount, 0), color: 'warning' },
    { title: '宸查€氳繃', value: safeValue(stats.approvedCount, 0), color: 'success' },
    { title: '宸查┏鍥?, value: safeValue(stats.rejectedCount, 0), color: 'danger' },
    { title: '宸插彇娑?, value: safeValue(stats.canceledCount, 0), color: 'secondary' },
    { title: '宸查€氳繃浜烘暟', value: safeValue(stats.approvedTickets, 0), color: 'info' }
  ];

  const container = document.getElementById('statsCards');
  container.innerHTML = cards.map(function (c) {
    return '<div class="col-6 col-md-4 col-lg-2">' +
      '<div class="card card-shadow border-' + c.color + '">' +
      '<div class="card-body py-3">' +
      '<div class="small text-muted">' + c.title + '</div>' +
      '<div class="h4 mb-0 text-' + c.color + '">' + c.value + '</div>' +
      '</div></div></div>';
  }).join('');
}

function createPeriodStatsChart(labels, morningData, noonData, eveningData, totalData) {
  const canvas = document.getElementById('periodStatsChart');
  if (!canvas || typeof Chart === 'undefined') {
    return;
  }
  const ctx = canvas.getContext('2d');
  if (periodStatsChart) {
    periodStatsChart.destroy();
  }

  periodStatsChart = new Chart(ctx, {
    type: 'line',
    data: {
      labels: labels,
      datasets: [
        {
          label: '鏃╀笂',
          data: morningData,
          borderColor: '#0ea5a4',
          backgroundColor: 'rgba(14,165,164,0.18)',
          pointRadius: 3,
          tension: 0.25
        },
        {
          label: '涓崍',
          data: noonData,
          borderColor: '#f59e0b',
          backgroundColor: 'rgba(245,158,11,0.18)',
          pointRadius: 3,
          tension: 0.25
        },
        {
          label: '鏅氫笂',
          data: eveningData,
          borderColor: '#ef4444',
          backgroundColor: 'rgba(239,68,68,0.18)',
          pointRadius: 3,
          tension: 0.25
        },
        {
          label: '鍏ㄥぉ鍚堣',
          data: totalData,
          borderColor: '#334155',
          backgroundColor: 'rgba(51,65,85,0.14)',
          pointRadius: 3,
          borderDash: [5, 4],
          tension: 0.2
        }
      ]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      interaction: {
        mode: 'index',
        intersect: false
      },
      plugins: {
        legend: {
          position: 'top'
        }
      },
      scales: {
        y: {
          beginAtZero: true,
          title: {
            display: true,
            text: '浜烘暟'
          }
        },
        x: {
          title: {
            display: true,
            text: '鏃ユ湡'
          }
        }
      }
    }
  });
}

async function loadDailyPeriodStats() {
  const startDate = document.getElementById('periodStartDate').value;
  const endDate = document.getElementById('periodEndDate').value;

  if (!startDate || !endDate) {
    return;
  }
  if (endDate < startDate) {
    throw new Error('缁撴潫鏃ユ湡涓嶈兘鏃╀簬寮€濮嬫棩鏈?);
  }

  const res = await apiFetch('/api/admin/statistics/daily-period?startDate=' + startDate + '&endDate=' + endDate, {
    method: 'GET'
  });

  const list = Array.isArray(res.data) ? res.data : [];
  const labels = list.map(function (item) { return safeValue(item.visitDate, '-'); });
  const morningData = list.map(function (item) { return Number(safeValue(item.morningVisitors, 0)); });
  const noonData = list.map(function (item) { return Number(safeValue(item.noonVisitors, 0)); });
  const eveningData = list.map(function (item) { return Number(safeValue(item.eveningVisitors, 0)); });
  const totalData = list.map(function (item) { return Number(safeValue(item.totalVisitors, 0)); });

  createPeriodStatsChart(labels, morningData, noonData, eveningData, totalData);
}

async function loadStatistics() {
  const res = await apiFetch('/api/admin/statistics', { method: 'GET' });
  renderStats(res.data || {});
}

async function loadFlowConfig() {
  const res = await apiFetch('/api/admin/flow-config', { method: 'GET' });
  document.getElementById('dailyMaxVisitors').value = safeValue(res.data && res.data.dailyMaxVisitors, 1000);
}

async function loadSlots() {
  const res = await apiFetch('/api/admin/timeslots', { method: 'GET' });
  slotsCache = Array.isArray(res.data) ? res.data : [];
  const tbody = document.getElementById('slotTableBody');
  tbody.innerHTML = '';

  if (slotsCache.length === 0) {
    tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted py-4">鏆傛棤鏃舵閰嶇疆</td></tr>';
    return;
  }

  slotsCache.forEach(function (slot) {
    const tr = document.createElement('tr');
    tr.innerHTML =
      '<td>' + safeValue(slot.id, '-') + '</td>' +
      '<td>' + safeValue(slot.slotName, '-') + '</td>' +
      '<td>' + safeValue(slot.startTime, '--:--') + ' - ' + safeValue(slot.endTime, '--:--') + '</td>' +
      '<td>' + safeValue(slot.maxVisitors, '-') + '</td>' +
      '<td>' + (slot.enabled ? '鍚敤' : '鍋滅敤') + '</td>' +
      '<td>' +
      '<button class="btn btn-sm btn-outline-primary" onclick="editSlot(' + slot.id + ')">缂栬緫</button> ' +
      '<button class="btn btn-sm btn-outline-danger" onclick="deleteSlot(' + slot.id + ')">鍒犻櫎</button>' +
      '</td>';
    tbody.appendChild(tr);
  });
}

async function loadCapacityForAdmin() {
  const dateInput = document.getElementById('adminCapacityDate');
  const visitDate = dateInput.value;
  if (!visitDate) {
    return;
  }

  const res = await apiFetch('/api/public/capacity?visitDate=' + visitDate, { method: 'GET' });
  const data = res.data || {};

  const summary = document.getElementById('adminDailyCapacitySummary');
  summary.innerHTML = '褰撴棩鎬绘帴寰呬笂闄愶細<strong>' + safeValue(data.dailyMaxVisitors, 0) + '</strong> 浜猴紝' +
    '宸查绾︼細<strong>' + safeValue(data.dailyUsedVisitors, 0) + '</strong> 浜猴紝' +
    '鍓╀綑锛?strong class="text-success">' + safeValue(data.dailyRemainingVisitors, 0) + '</strong> 浜?;

  const tbody = document.getElementById('adminCapacityTableBody');
  tbody.innerHTML = '';

  const slotList = Array.isArray(data.slotCapacities) ? data.slotCapacities : [];
  if (slotList.length === 0) {
    tbody.innerHTML = '<tr><td colspan="2" class="text-center text-muted py-2">鏆傛棤鍙绾︽椂娈?/td></tr>';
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

function resetSlotForm() {
  document.getElementById('slotIdHidden').value = '';
  document.getElementById('slotForm').reset();
  document.getElementById('slotEnabled').checked = true;
}

function editSlot(id) {
  const slot = slotsCache.find(function (s) { return s.id === id; });
  if (!slot) {
    return;
  }
  document.getElementById('slotIdHidden').value = slot.id;
  document.getElementById('slotName').value = safeValue(slot.slotName, '');
  document.getElementById('startTime').value = safeValue(slot.startTime, '');
  document.getElementById('endTime').value = safeValue(slot.endTime, '');
  document.getElementById('slotMaxVisitors').value = safeValue(slot.maxVisitors, 1);
  document.getElementById('slotEnabled').checked = !!slot.enabled;
}

async function deleteSlot(id) {
  if (!confirm('纭鍒犻櫎璇ユ椂娈靛悧锛?)) {
    return;
  }
  try {
    await apiFetch('/api/admin/timeslots/' + id, { method: 'DELETE' });
    showAlert('鏃舵鍒犻櫎鎴愬姛');
    await loadSlots();
    await loadCapacityForAdmin();
  } catch (e) {
    showAlert(e.message, 'danger');
  }
}

async function loadReservations() {
  const res = await apiFetch('/api/reservations/admin/all', { method: 'GET' });
  const list = Array.isArray(res.data) ? res.data : [];
  const tbody = document.getElementById('reservationTableBody');
  tbody.innerHTML = '';

  if (list.length === 0) {
    tbody.innerHTML = '<tr><td colspan="8" class="text-center text-muted py-4">暂无预约记录</td></tr>';
    return;
  }

  list.forEach(function (item) {
    const tr = document.createElement('tr');
    const reviewButtons = item.status === 'PENDING'
      ? '<button class="btn btn-sm btn-success" onclick="reviewReservation(' + item.id + ', true)">閫氳繃</button> ' +
        '<button class="btn btn-sm btn-danger" onclick="reviewReservation(' + item.id + ', false)">椹冲洖</button>'
      : '-';

    const touristName = item.touristName || (item.user && item.user.realName) || '-';
    const touristPhone = item.touristPhone || (item.user && item.user.phone) || '-';
    const slotName = item.slotName || (item.timeSlot && item.timeSlot.slotName) || '-';
    const visitorList = Array.isArray(item.visitors) ? item.visitors : [];
    const visitorText = visitorList.length === 0
      ? '<span class="text-muted">-</span>'
      : visitorList.map(function (v, idx) {
          return '<div class="small">' + (idx + 1) + '. ' + safeValue(v.realName, '-') +
            ' / ' + safeValue(v.phone, '-') +
            ' / ' + maskIdentityCard(v.identityCard) + '</div>';
        }).join('');

    tr.innerHTML =
      '<td>' + safeValue(item.id, '-') + '</td>' +
      '<td>' + touristName + ' (' + touristPhone + ')</td>' +
      '<td>' + safeValue(item.visitDate, '-') + '</td>' +
      '<td>' + slotName + '</td>' +
      '<td>' + safeValue(item.ticketCount, '-') + '</td>' +
      '<td>' + visitorText + '</td>' +
      '<td>' + statusText(item.status) + '</td>' +
      '<td>' + reviewButtons + '</td>';
    tbody.appendChild(tr);
  });
}

async function loadReservationRequestInfo() {
  const res = await apiFetch('/api/reservations/admin/all', { method: 'GET' });
  const list = Array.isArray(res.data) ? res.data : [];
  const tbody = document.getElementById('reservationRequestInfoBody');
  tbody.innerHTML = '';

  if (list.length === 0) {
    tbody.innerHTML = '<tr><td colspan="9" class="text-center text-muted py-4">暂无预约请求信息</td></tr>';
    return;
  }

  list.forEach(function (item) {
    const tr = document.createElement('tr');
    const touristName = item.touristName || (item.user && item.user.realName) || '-';
    const touristPhone = item.touristPhone || (item.user && item.user.phone) || '-';
    const slotName = item.slotName || (item.timeSlot && item.timeSlot.slotName) || '-';
    const startTime = item.startTime || (item.timeSlot && item.timeSlot.startTime) || '--:--';
    const endTime = item.endTime || (item.timeSlot && item.timeSlot.endTime) || '--:--';
    const visitorList = Array.isArray(item.visitors) ? item.visitors : [];
    const visitorText = visitorList.length === 0
      ? '<span class="text-muted">-</span>'
      : visitorList.map(function (v, idx) {
          return '<div class="small">' + (idx + 1) + '. ' + safeValue(v.realName, '-') +
            ' / ' + safeValue(v.phone, '-') +
            ' / ' + maskIdentityCard(v.identityCard) + '</div>';
        }).join('');

    tr.innerHTML =
      '<td>' + safeValue(item.id, '-') + '</td>' +
      '<td>' + touristName + ' (' + touristPhone + ')</td>' +
      '<td>' + safeValue(item.visitDate, '-') + '</td>' +
      '<td>' + slotName + ' (' + startTime + '-' + endTime + ')</td>' +
      '<td>' + safeValue(item.ticketCount, '-') + '</td>' +
      '<td>' + visitorText + '</td>' +
      '<td>' + statusText(item.status) + '</td>' +
      '<td>' + safeValue(item.reviewRemark, '-') + '</td>' +
      '<td>' + safeValue(item.createdAt, '-') + '</td>';
    tbody.appendChild(tr);
  });
}

async function reviewReservation(id, approved) {
  const remark = prompt(approved ? '璇疯緭鍏ラ€氳繃澶囨敞锛? : '璇疯緭鍏ラ┏鍥炲師鍥狅細');
  if (!remark) {
    return;
  }
  try {
    await apiFetch('/api/admin/reservations/' + id + '/review', {
      method: 'POST',
      body: JSON.stringify({ approved: approved, remark: remark })
    });
    showAlert('瀹℃牳鎿嶄綔鎴愬姛');
    await loadReservations();
    await loadStatistics();
    await loadCapacityForAdmin();
  } catch (e) {
    showAlert(e.message, 'danger');
  }
}

async function loadTourists() {
  const res = await apiFetch('/api/auth/tourists', { method: 'GET' });
  const tbody = document.getElementById('touristTableBody');
  tbody.innerHTML = '';

  const list = Array.isArray(res.data) ? res.data : [];
  if (list.length === 0) {
    tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-4">鏆傛棤娓稿鏁版嵁</td></tr>';
    return;
  }

  list.forEach(function (user) {
    const tr = document.createElement('tr');
    tr.innerHTML =
      '<td>' + safeValue(user.id, '-') + '</td>' +
      '<td>' + safeValue(user.username, '-') + '</td>' +
      '<td>' + safeValue(user.realName, '-') + '</td>' +
      '<td>' + safeValue(user.phone, '-') + '</td>' +
      '<td>' + maskIdentityCard(user.identityCard) + '</td>';
    tbody.appendChild(tr);
  });
}

document.getElementById('flowConfigForm').addEventListener('submit', async function (e) {
  e.preventDefault();
  try {
    await apiFetch('/api/admin/flow-config', {
      method: 'PUT',
      body: JSON.stringify({
        dailyMaxVisitors: Number(document.getElementById('dailyMaxVisitors').value)
      })
    });
    showAlert('姣忔棩鎺ュ緟閲忔洿鏂版垚鍔?);
    await loadCapacityForAdmin();
  } catch (e2) {
    showAlert(e2.message, 'danger');
  }
});

document.getElementById('slotForm').addEventListener('submit', async function (e) {
  e.preventDefault();
  const id = document.getElementById('slotIdHidden').value;
  const payload = {
    slotName: document.getElementById('slotName').value.trim(),
    startTime: document.getElementById('startTime').value,
    endTime: document.getElementById('endTime').value,
    maxVisitors: Number(document.getElementById('slotMaxVisitors').value),
    enabled: document.getElementById('slotEnabled').checked
  };

  try {
    if (id) {
      await apiFetch('/api/admin/timeslots/' + id, {
        method: 'PUT',
        body: JSON.stringify(payload)
      });
      showAlert('鏃舵鏇存柊鎴愬姛');
    } else {
      await apiFetch('/api/admin/timeslots', {
        method: 'POST',
        body: JSON.stringify(payload)
      });
      showAlert('鏃舵鏂板鎴愬姛');
    }
    resetSlotForm();
    await loadSlots();
    await loadCapacityForAdmin();
  } catch (err) {
    showAlert(err.message, 'danger');
  }
});

document.getElementById('slotResetBtn').addEventListener('click', resetSlotForm);
document.getElementById('refreshSlotsBtn').addEventListener('click', loadSlots);
document.getElementById('refreshReservationsBtn').addEventListener('click', async function () {
  try {
    await loadReservations();
    await loadReservationRequestInfo();
    await loadCapacityForAdmin();
    showAlert('棰勭害瀹℃牳鍒楄〃宸插埛鏂?);
  } catch (e) {
    showAlert('棰勭害瀹℃牳鍒锋柊澶辫触锛? + e.message, 'danger');
  }
});
document.getElementById('refreshRequestsInfoBtn').addEventListener('click', async function () {
  try {
    await loadReservationRequestInfo();
    showAlert('预约请求信息已刷新');
  } catch (e) {
    showAlert('预约请求信息刷新失败：' + e.message, 'danger');
  }
});
document.getElementById('refreshTouristsBtn').addEventListener('click', loadTourists);
document.getElementById('refreshPeriodStatsBtn').addEventListener('click', async function () {
  try {
    await loadDailyPeriodStats();
    showAlert('鏃╀腑鏅氳秼鍔垮浘宸插埛鏂?);
  } catch (e) {
    showAlert('瓒嬪娍鍥惧埛鏂板け璐ワ細' + e.message, 'danger');
  }
});
document.getElementById('queryPeriodStatsBtn').addEventListener('click', async function () {
  try {
    await loadDailyPeriodStats();
  } catch (e) {
    showAlert('瓒嬪娍鍥惧姞杞藉け璐ワ細' + e.message, 'danger');
  }
});
document.getElementById('periodStartDate').addEventListener('change', async function () {
  try {
    await loadDailyPeriodStats();
  } catch (e) {
    showAlert('瓒嬪娍鍥惧姞杞藉け璐ワ細' + e.message, 'warning');
  }
});
document.getElementById('periodEndDate').addEventListener('change', async function () {
  try {
    await loadDailyPeriodStats();
  } catch (e) {
    showAlert('瓒嬪娍鍥惧姞杞藉け璐ワ細' + e.message, 'warning');
  }
});
document.getElementById('refreshCapacityBtn').addEventListener('click', async function () {
  try {
    await loadCapacityForAdmin();
    showAlert('鍓╀綑鍚嶉宸插埛鏂?);
  } catch (e) {
    showAlert('鍓╀綑鍚嶉鍒锋柊澶辫触锛? + e.message, 'danger');
  }
});
document.getElementById('adminCapacityDate').addEventListener('change', async function () {
  try {
    await loadCapacityForAdmin();
  } catch (e) {
    showAlert('鍓╀綑鍚嶉鍔犺浇澶辫触锛? + e.message, 'warning');
  }
});

document.getElementById('logoutBtn').addEventListener('click', async function () {
  await apiFetch('/api/auth/logout', { method: 'POST' });
  window.location.href = '/index.html';
});

(async function init() {
  const me = await checkLogin('ADMIN');
  if (!me) {
    return;
  }
  document.getElementById('adminWelcome').textContent = '绠＄悊鍛橈細' + me.realName;
  const today = new Date().toISOString().split('T')[0];
  const capacityDateInput = document.getElementById('adminCapacityDate');
  capacityDateInput.setAttribute('min', today);
  capacityDateInput.value = today;
  const periodStartDateInput = document.getElementById('periodStartDate');
  const periodEndDateInput = document.getElementById('periodEndDate');
  periodEndDateInput.value = today;
  const start = new Date();
  start.setDate(start.getDate() - 6);
  periodStartDateInput.value = start.toISOString().split('T')[0];

  let failed = 0;
  try { await loadStatistics(); } catch (e) { failed += 1; }
  try { await loadFlowConfig(); } catch (e) { failed += 1; }
  try { await loadDailyPeriodStats(); } catch (e) { failed += 1; }
  try { await loadCapacityForAdmin(); } catch (e) { failed += 1; }
  try { await loadSlots(); } catch (e) { failed += 1; }
  try { await loadReservations(); } catch (e) { failed += 1; }
  try { await loadReservationRequestInfo(); } catch (e) { failed += 1; }
  try { await loadTourists(); } catch (e) { failed += 1; }

  if (failed > 0) {
    showAlert('閮ㄥ垎鏁版嵁鍔犺浇澶辫触锛? + failed + '椤癸級锛屽彲鐐瑰嚮瀵瑰簲妯″潡鍒锋柊閲嶈瘯', 'warning');
  }
})();

