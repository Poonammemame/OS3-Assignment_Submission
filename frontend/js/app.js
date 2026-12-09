const API_BASE = window.TASKPULSE_API_BASE || '';
const API_TASKS = `${API_BASE}/api/tasks`;
const API_AUTH = `${API_BASE}/api/auth`;
const API_HEALTH = `${API_BASE}/api/health`;

const TOKEN_KEY = 'taskpulse_token';
const USER_KEY = 'taskpulse_user';

const state = {
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: JSON.parse(localStorage.getItem(USER_KEY) || 'null'),
  tasks: [],
  page: 1,
  limit: 8,
  totalPages: 1,
  totalItems: 0,
  status: '',
  priority: '',
  search: '',
  sortBy: 'created_at',
  sortOrder: 'desc',
  deleteTargetId: null,
  detailTask: null,
};

const els = {
  authScreen: document.getElementById('auth-screen'),
  appShell: document.getElementById('app-shell'),
  tabLogin: document.getElementById('tab-login'),
  tabRegister: document.getElementById('tab-register'),
  loginForm: document.getElementById('login-form'),
  loginEmail: document.getElementById('login-email'),
  loginPassword: document.getElementById('login-password'),
  errLoginEmail: document.getElementById('err-login-email'),
  errLoginPassword: document.getElementById('err-login-password'),
  loginSuccessBanner: document.getElementById('login-success-banner'),
  loginGeneralError: document.getElementById('login-general-error'),
  btnLoginSubmit: document.getElementById('btn-login-submit'),

  registerForm: document.getElementById('register-form'),
  regName: document.getElementById('reg-name'),
  regEmail: document.getElementById('reg-email'),
  regPassword: document.getElementById('reg-password'),
  regConfirm: document.getElementById('reg-confirm'),
  errRegName: document.getElementById('err-reg-name'),
  errRegEmail: document.getElementById('err-reg-email'),
  errRegPassword: document.getElementById('err-reg-password'),
  errRegConfirm: document.getElementById('err-reg-confirm'),
  regGeneralError: document.getElementById('reg-general-error'),
  btnRegSubmit: document.getElementById('btn-reg-submit'),

  apiStatusPill: document.getElementById('api-status-pill'),
  userDisplay: document.getElementById('user-display'),
  btnLogout: document.getElementById('btn-logout'),

  taskList: document.getElementById('task-list'),
  loadingState: document.getElementById('loading-state'),
  errorState: document.getElementById('error-state'),
  errorMessage: document.getElementById('error-message'),
  emptyState: document.getElementById('empty-state'),
  pagination: document.getElementById('pagination'),
  paginationInfo: document.getElementById('pagination-info'),
  btnPrevPage: document.getElementById('btn-prev-page'),
  btnNextPage: document.getElementById('btn-next-page'),

  statTotal: document.getElementById('stat-total'),
  statTodo: document.getElementById('stat-todo'),
  statProgress: document.getElementById('stat-progress'),
  statDone: document.getElementById('stat-done'),
  statOverdue: document.getElementById('stat-overdue'),

  searchInput: document.getElementById('search-input'),
  filterStatus: document.getElementById('filter-status'),
  filterPriority: document.getElementById('filter-priority'),
  sortBy: document.getElementById('sort-by'),
  sortOrder: document.getElementById('sort-order'),
  btnResetFilters: document.getElementById('btn-reset-filters'),

  btnNewTask: document.getElementById('btn-new-task'),
  btnEmptyCreate: document.getElementById('btn-empty-create'),
  btnRetry: document.getElementById('btn-retry'),

  taskModal: document.getElementById('task-modal'),
  taskModalTitle: document.getElementById('task-modal-title'),
  taskForm: document.getElementById('task-form'),
  taskId: document.getElementById('task-id'),
  taskTitle: document.getElementById('task-title'),
  taskDescription: document.getElementById('task-description'),
  taskStatus: document.getElementById('task-status'),
  taskPriority: document.getElementById('task-priority'),
  taskDueDate: document.getElementById('task-due-date'),
  btnClearDate: document.getElementById('btn-clear-date'),
  errTitle: document.getElementById('err-title'),
  errDescription: document.getElementById('err-description'),
  errStatus: document.getElementById('err-status'),
  errPriority: document.getElementById('err-priority'),
  errDueDate: document.getElementById('err-due-date'),
  formGeneralError: document.getElementById('form-general-error'),
  btnSaveTask: document.getElementById('btn-save-task'),
  btnCancelTask: document.getElementById('btn-cancel-task'),
  btnCloseTaskModal: document.getElementById('btn-close-task-modal'),

  detailModal: document.getElementById('detail-modal'),
  detailTitle: document.getElementById('detail-title'),
  detailBadges: document.getElementById('detail-badges'),
  detailDescription: document.getElementById('detail-description'),
  detailDueDate: document.getElementById('detail-due-date'),
  detailCreatedAt: document.getElementById('detail-created-at'),
  detailUpdatedAt: document.getElementById('detail-updated-at'),
  btnDetailEdit: document.getElementById('btn-detail-edit'),
  btnDetailClose: document.getElementById('btn-detail-close'),
  btnCloseDetailModal: document.getElementById('btn-close-detail-modal'),

  deleteModal: document.getElementById('delete-modal'),
  deleteTaskName: document.getElementById('delete-task-name'),
  btnCancelDelete: document.getElementById('btn-cancel-delete'),
  btnCloseDeleteModal: document.getElementById('btn-close-delete-modal'),
  btnConfirmDelete: document.getElementById('btn-confirm-delete'),

  toastContainer: document.getElementById('toast-container'),
};

function showToast(message, type = 'success') {
  const toast = document.createElement('div');
  toast.className = `toast toast-${type}`;
  toast.textContent = message;
  els.toastContainer.appendChild(toast);
  setTimeout(() => toast.remove(), 3500);
}

function setSession(token, user) {
  state.token = token;
  state.user = user;
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, JSON.stringify(user));
}

function clearSession() {
  state.token = '';
  state.user = null;
  state.tasks = [];
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

async function checkApiHealth() {
  try {
    const res = await fetch(API_HEALTH);
    if (res.ok) {
      els.apiStatusPill.textContent = 'API: Online';
      els.apiStatusPill.className = 'status-pill status-online';
      return;
    }
  } catch {
    // handled below
  }
  els.apiStatusPill.textContent = 'API: Offline';
  els.apiStatusPill.className = 'status-pill status-offline';
}

function showAuthScreen(mode = 'login') {
  els.appShell.classList.add('hidden');
  els.authScreen.classList.remove('hidden');
  switchAuthTab(mode);
}

function showAppShell() {
  els.authScreen.classList.add('hidden');
  els.appShell.classList.remove('hidden');
  els.userDisplay.textContent = state.user ? state.user.name : '';
  checkApiHealth();
  loadTasks();
}

function clearAuthErrors() {
  els.errLoginEmail.textContent = '';
  els.errLoginPassword.textContent = '';
  els.loginSuccessBanner.textContent = '';
  els.loginSuccessBanner.classList.add('hidden');
  els.loginGeneralError.textContent = '';
  els.loginGeneralError.classList.add('hidden');

  els.errRegName.textContent = '';
  els.errRegEmail.textContent = '';
  els.errRegPassword.textContent = '';
  els.errRegConfirm.textContent = '';
  els.regGeneralError.textContent = '';
  els.regGeneralError.classList.add('hidden');
}

function switchAuthTab(mode) {
  clearAuthErrors();
  const isRegister = mode === 'register';
  els.tabRegister.classList.toggle('active', isRegister);
  els.tabRegister.setAttribute('aria-selected', String(isRegister));
  els.tabLogin.classList.toggle('active', !isRegister);
  els.tabLogin.setAttribute('aria-selected', String(!isRegister));
  els.loginForm.classList.toggle('hidden', isRegister);
  els.registerForm.classList.toggle('hidden', !isRegister);
}

function authHeaders(extra = {}) {
  const headers = { ...extra };
  if (state.token) {
    headers.Authorization = `Bearer ${state.token}`;
  }
  return headers;
}

async function apiFetch(url, options = {}) {
  const response = await fetch(url, {
    ...options,
    headers: authHeaders(options.headers || {}),
  });

  if (response.status === 401 && !url.includes('/api/auth/login')) {
    clearSession();
    showAuthScreen('login');
    throw new Error('Your session expired. Please sign in again.');
  }

  let data = null;
  try {
    data = await response.json();
  } catch {
    data = null;
  }

  if (!response.ok) {
    const err = new Error(data?.error?.message || `Request failed (${response.status})`);
    err.details = data?.error?.details || null;
    err.status = response.status;
    throw err;
  }

  return data;
}

async function handleLoginSubmit(event) {
  event.preventDefault();
  clearAuthErrors();

  const email = els.loginEmail.value.trim();
  const password = els.loginPassword.value;
  let valid = true;

  if (!email) {
    els.errLoginEmail.textContent = 'Email is required.';
    valid = false;
  }
  if (!password) {
    els.errLoginPassword.textContent = 'Password is required.';
    valid = false;
  }
  if (!valid) return;

  els.btnLoginSubmit.disabled = true;
  els.btnLoginSubmit.textContent = 'Signing in...';

  try {
    const data = await apiFetch(`${API_AUTH}/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password }),
    });
    setSession(data.token, data.user);
    els.loginForm.reset();
    showToast(`Welcome back, ${data.user.name}!`);
    showAppShell();
  } catch (err) {
    els.loginGeneralError.textContent = err.message;
    els.loginGeneralError.classList.remove('hidden');
  } finally {
    els.btnLoginSubmit.disabled = false;
    els.btnLoginSubmit.textContent = 'Sign In';
  }
}

async function handleRegisterSubmit(event) {
  event.preventDefault();
  clearAuthErrors();

  const name = els.regName.value.trim();
  const email = els.regEmail.value.trim();
  const password = els.regPassword.value;
  const confirm = els.regConfirm.value;
  let valid = true;

  if (!name) {
    els.errRegName.textContent = 'Full name is required.';
    valid = false;
  }
  if (!email || !email.includes('@')) {
    els.errRegEmail.textContent = 'Please enter a valid email address.';
    valid = false;
  }
  if (password.length < 6) {
    els.errRegPassword.textContent = 'Password must be at least 6 characters.';
    valid = false;
  }
  if (password !== confirm) {
    els.errRegConfirm.textContent = 'Passwords do not match.';
    valid = false;
  }
  if (!valid) return;

  els.btnRegSubmit.disabled = true;
  els.btnRegSubmit.textContent = 'Creating account...';

  try {
    await apiFetch(`${API_AUTH}/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, email, password }),
    });
    els.registerForm.reset();
    switchAuthTab('login');
    els.loginEmail.value = email;
    els.loginPassword.value = '';
    els.loginSuccessBanner.textContent = 'Account created successfully! Please sign in to continue.';
    els.loginSuccessBanner.classList.remove('hidden');
    els.loginPassword.focus();
    showToast('Account created! Please sign in.');
  } catch (err) {
    if (err.details) {
      if (err.details.name) els.errRegName.textContent = err.details.name[0];
      if (err.details.email) els.errRegEmail.textContent = err.details.email[0];
      if (err.details.password) els.errRegPassword.textContent = err.details.password[0];
    }
    els.regGeneralError.textContent = err.message;
    els.regGeneralError.classList.remove('hidden');
  } finally {
    els.btnRegSubmit.disabled = false;
    els.btnRegSubmit.textContent = 'Create Account';
  }
}

function setListState(view) {
  els.loadingState.classList.toggle('hidden', view !== 'loading');
  els.errorState.classList.toggle('hidden', view !== 'error');
  els.emptyState.classList.toggle('hidden', view !== 'empty');
  els.taskList.classList.toggle('hidden', view !== 'list');
}

function formatStatusLabel(status) {
  if (status === 'in_progress') return 'In Progress';
  if (status === 'done') return 'Done';
  return 'To Do';
}

function formatPriorityLabel(priority) {
  if (priority === 'high') return 'High';
  if (priority === 'low') return 'Low';
  return 'Medium';
}

function isTaskOverdue(task) {
  if (!task.due_date || task.status === 'done') return false;
  const todayStr = new Date().toISOString().slice(0, 10);
  return task.due_date < todayStr;
}

function formatDateTime(isoStr) {
  if (!isoStr) return '—';
  const date = new Date(isoStr);
  return Number.isNaN(date.getTime()) ? isoStr : date.toLocaleString();
}

function updateSummary(summary) {
  if (!summary) return;
  els.statTotal.textContent = summary.total ?? 0;
  els.statTodo.textContent = summary.todo ?? 0;
  els.statProgress.textContent = summary.in_progress ?? 0;
  els.statDone.textContent = summary.done ?? 0;
  els.statOverdue.textContent = summary.overdue ?? 0;
}

function updatePagination(pagination) {
  if (!pagination || state.tasks.length === 0) {
    els.pagination.classList.add('hidden');
    return;
  }
  const totalPages = pagination.total_pages ?? pagination.totalPages ?? 1;
  const totalItems = pagination.total_items ?? pagination.totalItems ?? state.tasks.length;
  state.totalPages = totalPages;
  state.totalItems = totalItems;

  els.pagination.classList.remove('hidden');
  els.paginationInfo.textContent = `Page ${state.page} of ${totalPages} (${totalItems} task${totalItems === 1 ? '' : 's'})`;
  els.btnPrevPage.disabled = state.page <= 1;
  els.btnNextPage.disabled = state.page >= totalPages;
}

function createBadge(text, className) {
  const span = document.createElement('span');
  span.className = `badge ${className}`;
  span.textContent = text;
  return span;
}

function renderTasks() {
  els.taskList.innerHTML = '';

  if (state.tasks.length === 0) {
    setListState('empty');
    els.pagination.classList.add('hidden');
    return;
  }

  setListState('list');

  state.tasks.forEach((task) => {
    const overdue = isTaskOverdue(task);
    const card = document.createElement('article');
    card.className = `task-card${task.status === 'done' ? ' is-done' : ''}`;

    const main = document.createElement('div');
    main.className = 'task-main';

    const headerLine = document.createElement('div');
    headerLine.className = 'task-header-line';

    const titleBtn = document.createElement('button');
    titleBtn.type = 'button';
    titleBtn.className = 'task-title-btn';
    titleBtn.textContent = task.title;
    titleBtn.addEventListener('click', () => openDetailModal(task));

    const badges = document.createElement('div');
    badges.className = 'badges-row';
    badges.appendChild(createBadge(formatStatusLabel(task.status), `badge-${task.status}`));
    badges.appendChild(createBadge(formatPriorityLabel(task.priority), `badge-${task.priority}`));
    if (overdue) {
      badges.appendChild(createBadge('Overdue', 'badge-overdue'));
    }

    headerLine.appendChild(titleBtn);
    headerLine.appendChild(badges);
    main.appendChild(headerLine);

    if (task.description) {
      const desc = document.createElement('p');
      desc.className = 'task-desc';
      desc.textContent = task.description;
      main.appendChild(desc);
    }

    const meta = document.createElement('div');
    meta.className = 'task-meta';
    const dueText = task.due_date ? `Due: ${task.due_date}` : 'No due date';
    const dueSpan = document.createElement('span');
    dueSpan.textContent = dueText;
    if (overdue) dueSpan.className = 'text-red';
    meta.appendChild(dueSpan);
    main.appendChild(meta);

    const controls = document.createElement('div');
    controls.className = 'task-controls';

    const quickSelect = document.createElement('select');
    quickSelect.className = 'quick-status-select';
    quickSelect.setAttribute('aria-label', `Change status for ${task.title}`);
    [
      { value: 'todo', label: 'To Do' },
      { value: 'in_progress', label: 'In Progress' },
      { value: 'done', label: 'Done' },
    ].forEach((opt) => {
      const optionEl = document.createElement('option');
      optionEl.value = opt.value;
      optionEl.textContent = opt.label;
      if (task.status === opt.value) optionEl.selected = true;
      quickSelect.appendChild(optionEl);
    });
    quickSelect.addEventListener('change', (e) => quickChangeStatus(task.id, e.target.value));

    const btnView = document.createElement('button');
    btnView.type = 'button';
    btnView.className = 'btn btn-secondary btn-sm';
    btnView.textContent = 'View';
    btnView.addEventListener('click', () => openDetailModal(task));

    const btnEdit = document.createElement('button');
    btnEdit.type = 'button';
    btnEdit.className = 'btn btn-secondary btn-sm';
    btnEdit.textContent = 'Edit';
    btnEdit.addEventListener('click', () => openTaskModal(task));

    const btnDelete = document.createElement('button');
    btnDelete.type = 'button';
    btnDelete.className = 'btn btn-danger btn-sm';
    btnDelete.textContent = 'Delete';
    btnDelete.addEventListener('click', () => openDeleteModal(task));

    controls.append(quickSelect, btnView, btnEdit, btnDelete);
    card.append(main, controls);
    els.taskList.appendChild(card);
  });
}

async function loadTasks() {
  setListState('loading');
  const params = new URLSearchParams({
    page: String(state.page),
    limit: String(state.limit),
    sortBy: state.sortBy,
    sortOrder: state.sortOrder,
  });
  if (state.status) params.set('status', state.status);
  if (state.priority) params.set('priority', state.priority);
  if (state.search) params.set('search', state.search);

  try {
    const data = await apiFetch(`${API_TASKS}?${params.toString()}`);
    state.tasks = data.tasks || [];
    updateSummary(data.summary);
    renderTasks();
    updatePagination(data.pagination);
  } catch (err) {
    els.errorMessage.textContent = err.message;
    setListState('error');
    els.pagination.classList.add('hidden');
  }
}

async function quickChangeStatus(taskId, newStatus) {
  try {
    await apiFetch(`${API_TASKS}/${taskId}`, {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ status: newStatus }),
    });
    showToast(`Status updated to ${formatStatusLabel(newStatus)}.`);
    await loadTasks();
  } catch (err) {
    showToast(err.message, 'error');
    await loadTasks();
  }
}

function clearTaskFormErrors() {
  els.errTitle.textContent = '';
  els.errDescription.textContent = '';
  els.errStatus.textContent = '';
  els.errPriority.textContent = '';
  els.errDueDate.textContent = '';
  els.formGeneralError.textContent = '';
  els.formGeneralError.classList.add('hidden');
}

function openTaskModal(task = null) {
  clearTaskFormErrors();
  if (task) {
    els.taskModalTitle.textContent = 'Edit Task';
    els.taskId.value = task.id;
    els.taskTitle.value = task.title || '';
    els.taskDescription.value = task.description || '';
    els.taskStatus.value = task.status || 'todo';
    els.taskPriority.value = task.priority || 'medium';
    els.taskDueDate.value = task.due_date || '';
    els.btnSaveTask.textContent = 'Update Task';
  } else {
    els.taskModalTitle.textContent = 'Create New Task';
    els.taskForm.reset();
    els.taskId.value = '';
    els.taskStatus.value = 'todo';
    els.taskPriority.value = 'medium';
    els.btnSaveTask.textContent = 'Save Task';
  }
  els.taskModal.classList.remove('hidden');
  els.taskTitle.focus();
}

function closeTaskModal() {
  els.taskModal.classList.add('hidden');
}

async function handleTaskFormSubmit(event) {
  event.preventDefault();
  clearTaskFormErrors();

  const id = els.taskId.value;
  const title = els.taskTitle.value.trim();
  const description = els.taskDescription.value.trim();
  const status = els.taskStatus.value;
  const priority = els.taskPriority.value;
  const dueDate = els.taskDueDate.value || null;

  let valid = true;
  if (!title) {
    els.errTitle.textContent = 'Title is required.';
    valid = false;
  } else if (title.length > 200) {
    els.errTitle.textContent = 'Title must be at most 200 characters.';
    valid = false;
  }
  if (description.length > 2000) {
    els.errDescription.textContent = 'Description must be at most 2000 characters.';
    valid = false;
  }
  if (!valid) return;

  const payload = {
    title,
    description,
    status,
    priority,
    due_date: dueDate,
  };

  els.btnSaveTask.disabled = true;
  els.btnSaveTask.textContent = id ? 'Updating...' : 'Saving...';

  try {
    if (id) {
      await apiFetch(`${API_TASKS}/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      showToast('Task updated successfully.');
    } else {
      await apiFetch(API_TASKS, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      state.page = 1;
      showToast('Task created successfully.');
    }
    closeTaskModal();
    await loadTasks();
  } catch (err) {
    if (err.details) {
      if (err.details.title) els.errTitle.textContent = err.details.title[0];
      if (err.details.description) els.errDescription.textContent = err.details.description[0];
      if (err.details.status) els.errStatus.textContent = err.details.status[0];
      if (err.details.priority) els.errPriority.textContent = err.details.priority[0];
      if (err.details.dueDate) els.errDueDate.textContent = err.details.dueDate[0];
    }
    els.formGeneralError.textContent = err.message;
    els.formGeneralError.classList.remove('hidden');
  } finally {
    els.btnSaveTask.disabled = false;
    els.btnSaveTask.textContent = id ? 'Update Task' : 'Save Task';
  }
}

function openDetailModal(task) {
  state.detailTask = task;
  els.detailTitle.textContent = task.title;
  els.detailBadges.innerHTML = '';
  els.detailBadges.appendChild(createBadge(formatStatusLabel(task.status), `badge-${task.status}`));
  els.detailBadges.appendChild(createBadge(formatPriorityLabel(task.priority), `badge-${task.priority}`));
  if (isTaskOverdue(task)) {
    els.detailBadges.appendChild(createBadge('Overdue', 'badge-overdue'));
  }

  els.detailDescription.textContent = task.description || 'No description provided.';
  els.detailDueDate.textContent = task.due_date || 'No due date';
  els.detailCreatedAt.textContent = formatDateTime(task.created_at);
  els.detailUpdatedAt.textContent = formatDateTime(task.updated_at);
  els.detailModal.classList.remove('hidden');
}

function closeDetailModal() {
  els.detailModal.classList.add('hidden');
  state.detailTask = null;
}

function openDeleteModal(task) {
  state.deleteTargetId = task.id;
  els.deleteTaskName.textContent = `"${task.title}"`;
  els.deleteModal.classList.remove('hidden');
}

function closeDeleteModal() {
  els.deleteModal.classList.add('hidden');
  state.deleteTargetId = null;
}

async function confirmDeleteTask() {
  if (!state.deleteTargetId) return;
  els.btnConfirmDelete.disabled = true;
  els.btnConfirmDelete.textContent = 'Deleting...';

  try {
    await apiFetch(`${API_TASKS}/${state.deleteTargetId}`, { method: 'DELETE' });
    closeDeleteModal();
    if (state.tasks.length === 1 && state.page > 1) {
      state.page -= 1;
    }
    showToast('Task deleted.');
    await loadTasks();
  } catch (err) {
    showToast(err.message, 'error');
  } finally {
    els.btnConfirmDelete.disabled = false;
    els.btnConfirmDelete.textContent = 'Delete';
  }
}

function bindEvents() {
  els.tabLogin.addEventListener('click', () => switchAuthTab('login'));
  els.tabRegister.addEventListener('click', () => switchAuthTab('register'));
  els.loginForm.addEventListener('submit', handleLoginSubmit);
  els.registerForm.addEventListener('submit', handleRegisterSubmit);

  els.btnLogout.addEventListener('click', () => {
    clearSession();
    showToast('Signed out.');
    showAuthScreen('login');
  });

  document.querySelectorAll('.stat-btn').forEach((btn) => {
    btn.addEventListener('click', () => {
      const nextStatus = btn.getAttribute('data-filter-status') || '';
      state.status = nextStatus;
      els.filterStatus.value = nextStatus;
      state.page = 1;
      loadTasks();
    });
  });

  let searchTimer = null;
  els.searchInput.addEventListener('input', (e) => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(() => {
      state.search = e.target.value.trim();
      state.page = 1;
      loadTasks();
    }, 250);
  });

  els.filterStatus.addEventListener('change', (e) => {
    state.status = e.target.value;
    state.page = 1;
    loadTasks();
  });

  els.filterPriority.addEventListener('change', (e) => {
    state.priority = e.target.value;
    state.page = 1;
    loadTasks();
  });

  els.sortBy.addEventListener('change', (e) => {
    state.sortBy = e.target.value;
    state.page = 1;
    loadTasks();
  });

  els.sortOrder.addEventListener('change', (e) => {
    state.sortOrder = e.target.value;
    state.page = 1;
    loadTasks();
  });

  els.btnResetFilters.addEventListener('click', () => {
    state.search = '';
    state.status = '';
    state.priority = '';
    state.sortBy = 'created_at';
    state.sortOrder = 'desc';
    state.page = 1;

    els.searchInput.value = '';
    els.filterStatus.value = '';
    els.filterPriority.value = '';
    els.sortBy.value = 'created_at';
    els.sortOrder.value = 'desc';
    loadTasks();
  });

  els.btnPrevPage.addEventListener('click', () => {
    if (state.page > 1) {
      state.page -= 1;
      loadTasks();
    }
  });

  els.btnNextPage.addEventListener('click', () => {
    if (state.page < state.totalPages) {
      state.page += 1;
      loadTasks();
    }
  });

  els.btnNewTask.addEventListener('click', () => openTaskModal());
  els.btnEmptyCreate.addEventListener('click', () => openTaskModal());
  els.btnRetry.addEventListener('click', () => loadTasks());

  els.taskForm.addEventListener('submit', handleTaskFormSubmit);
  els.btnClearDate.addEventListener('click', () => { els.taskDueDate.value = ''; });
  els.btnCancelTask.addEventListener('click', closeTaskModal);
  els.btnCloseTaskModal.addEventListener('click', closeTaskModal);

  els.btnDetailClose.addEventListener('click', closeDetailModal);
  els.btnCloseDetailModal.addEventListener('click', closeDetailModal);
  els.btnDetailEdit.addEventListener('click', () => {
    const task = state.detailTask;
    closeDetailModal();
    if (task) openTaskModal(task);
  });

  els.btnCancelDelete.addEventListener('click', closeDeleteModal);
  els.btnCloseDeleteModal.addEventListener('click', closeDeleteModal);
  els.btnConfirmDelete.addEventListener('click', confirmDeleteTask);

  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
      closeTaskModal();
      closeDetailModal();
      closeDeleteModal();
    }
  });
}

async function init() {
  bindEvents();
  if (!state.token) {
    showAuthScreen('login');
    return;
  }

  try {
    const me = await apiFetch(`${API_AUTH}/me`);
    if (me?.user) {
      setSession(state.token, me.user);
      showAppShell();
      return;
    }
  } catch {
    // token invalid or backend unavailable
  }

  if (state.user) {
    showAppShell();
  } else {
    showAuthScreen('login');
  }
}

init();
