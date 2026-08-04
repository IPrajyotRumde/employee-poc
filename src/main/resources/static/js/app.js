const state = {
  page: 0,
  size: 10,
  sort: 'createdDate',
  direction: 'desc',
  query: '',
  department: '',
  designation: '',
  status: ''
};

const employeeModal = new bootstrap.Modal(document.getElementById('employeeModal'));
const deleteModal = new bootstrap.Modal(document.getElementById('deleteModal'));
let deleteEmployeeId = null;

window.addEventListener('DOMContentLoaded', () => {
  document.getElementById('openAddButton').addEventListener('click', openAddModal);
  document.getElementById('saveEmployeeButton').addEventListener('click', saveEmployee);
  document.getElementById('confirmDeleteButton').addEventListener('click', confirmDelete);
  document.getElementById('resetFilters').addEventListener('click', resetFilters);
  document.getElementById('queryInput').addEventListener('input', debounce(onFilterChange, 300));
  document.getElementById('statusFilter').addEventListener('change', onFilterChange);
  document.getElementById('departmentFilter').addEventListener('change', onFilterChange);
  document.getElementById('pageSizeSelect').addEventListener('change', event => {
    state.size = Number(event.target.value);
    state.page = 0;
    loadEmployees();
  });

  document.querySelectorAll('th[data-sort]').forEach(header => {
    header.style.cursor = 'pointer';
    header.addEventListener('click', () => onSort(header.dataset.sort));
  });

  loadDashboard();
  loadEmployees();
});

function showLoading(show = true) {
  document.getElementById('loadingOverlay').classList.toggle('active', show);
}

function debounce(fn, delay) {
  let timeoutId;
  return (...args) => {
    clearTimeout(timeoutId);
    timeoutId = setTimeout(() => fn(...args), delay);
  };
}

function onFilterChange() {
  state.query = document.getElementById('queryInput').value.trim();
  state.status = document.getElementById('statusFilter').value;
  state.department = document.getElementById('departmentFilter').value;
  state.page = 0;
  loadEmployees();
}

function resetFilters() {
  state.query = '';
  state.status = '';
  state.department = '';
  document.getElementById('queryInput').value = '';
  document.getElementById('statusFilter').value = '';
  document.getElementById('departmentFilter').value = '';
  state.page = 0;
  loadEmployees();
}

function onSort(field) {
  if (state.sort === field) {
    state.direction = state.direction === 'asc' ? 'desc' : 'asc';
  } else {
    state.sort = field;
    state.direction = 'asc';
  }
  state.page = 0;
  loadEmployees();
}

async function loadDashboard() {
  try {
    showLoading(true);
    const response = await fetch('/api/dashboard');
    if (!response.ok) {
      throw new Error('Unable to load dashboard');
    }
    const dashboard = await response.json();
    renderDashboard(dashboard);
  } catch (error) {
    showToast(error.message, 'danger');
  } finally {
    showLoading(false);
  }
}

async function loadEmployees() {
  try {
    showLoading(true);
    const searchParams = new URLSearchParams({
      page: String(state.page),
      size: String(state.size),
      sort: state.sort,
      direction: state.direction,
      query: state.query,
      department: state.department,
      status: state.status
    });
    const response = await fetch(`/api/employees/search?${searchParams}`);
    if (!response.ok) {
      throw new Error('Unable to load employees');
    }
    const result = await response.json();
    renderEmployees(result);
    renderPagination(result);
  } catch (error) {
    showToast(error.message, 'danger');
  } finally {
    showLoading(false);
  }
}

function renderDashboard(data) {
  const container = document.getElementById('dashboardCards');
  container.innerHTML = `
    ${dashboardCard('Total Employees', data.totalEmployees)}
    ${dashboardCard('Active Employees', data.activeEmployees)}
    ${dashboardCard('Departments', data.departments)}
    ${dashboardCard('Recent Hires', data.recentHires)}
  `;
}

function dashboardCard(title, value) {
  return `
    <div class="col-12 col-sm-6 col-xl-3">
      <div class="card h-100 shadow-sm">
        <div class="card-body">
          <h6 class="text-uppercase text-secondary mb-2">${title}</h6>
          <p class="display-6 mb-0">${value}</p>
        </div>
      </div>
    </div>
  `;
}

function renderEmployees(pageData) {
  const body = document.getElementById('employeeTableBody');
  body.innerHTML = '';
  if (!pageData || !Array.isArray(pageData.content) || pageData.content.length === 0) {
    body.innerHTML = '<tr><td colspan="9" class="text-center py-4 text-muted">No employees match the selected criteria.</td></tr>';
    return;
  }

  pageData.content.forEach(employee => {
    const row = document.createElement('tr');
    row.innerHTML = `
      <td>${employee.employeeCode}</td>
      <td>${employee.firstName} ${employee.lastName}</td>
      <td>${employee.email}</td>
      <td>${employee.department}</td>
      <td>${employee.designation}</td>
      <td>${formatCurrency(employee.salary)}</td>
      <td>${formatDate(employee.joiningDate)}</td>
      <td>${employee.status}</td>
      <td>
        <button type="button" class="btn btn-sm btn-outline-primary me-2 edit-button">Edit</button>
        <button type="button" class="btn btn-sm btn-outline-danger delete-button">Delete</button>
      </td>
    `;

    row.querySelector('.edit-button').addEventListener('click', () => openEditModal(employee));
    row.querySelector('.delete-button').addEventListener('click', () => openDeleteModal(employee));
    body.appendChild(row);
  });
}

function renderPagination(pageData) {
  const pagination = document.getElementById('pagination');
  pagination.innerHTML = '';
  if (!pageData || pageData.totalPages <= 1) {
    return;
  }

  const previousDisabled = pageData.page <= 0 ? ' disabled' : '';
  pagination.insertAdjacentHTML('beforeend', paginationButton('Previous', state.page - 1, previousDisabled));

  for (let index = 0; index < pageData.totalPages; index += 1) {
    const activeClass = index === pageData.page ? ' active' : '';
    pagination.insertAdjacentHTML('beforeend', paginationButton(String(index + 1), index, activeClass));
  }

  const nextDisabled = pageData.page + 1 >= pageData.totalPages ? ' disabled' : '';
  pagination.insertAdjacentHTML('beforeend', paginationButton('Next', state.page + 1, nextDisabled));
}

function paginationButton(label, page, additionalClasses = '') {
  return `
    <li class="page-item${additionalClasses}">
      <button class="page-link" type="button" onclick="gotoPage(${page})">${label}</button>
    </li>
  `;
}

function gotoPage(page) {
  state.page = page;
  loadEmployees();
}

function openAddModal() {
  document.getElementById('employeeModalLabel').textContent = 'Add Employee';
  document.getElementById('employeeForm').reset();
  document.getElementById('employeeId').value = '';
  employeeModal.show();
}

function openEditModal(employee) {
  document.getElementById('employeeModalLabel').textContent = 'Edit Employee';
  document.getElementById('employeeId').value = employee.id;
  document.getElementById('employeeCode').value = employee.employeeCode;
  document.getElementById('firstName').value = employee.firstName;
  document.getElementById('lastName').value = employee.lastName;
  document.getElementById('email').value = employee.email;
  document.getElementById('mobile').value = employee.mobile;
  document.getElementById('department').value = employee.department;
  document.getElementById('designation').value = employee.designation;
  document.getElementById('salary').value = employee.salary;
  document.getElementById('joiningDate').value = employee.joiningDate;
  document.getElementById('status').value = employee.status;
  employeeModal.show();
}

function openDeleteModal(employee) {
  deleteEmployeeId = employee.id;
  document.getElementById('deleteEmployeeName').textContent = `${employee.firstName} ${employee.lastName}`;
  deleteModal.show();
}

async function saveEmployee() {
  const form = document.getElementById('employeeForm');
  if (!form.reportValidity()) {
    return;
  }

  const payload = {
    employeeCode: document.getElementById('employeeCode').value.trim(),
    firstName: document.getElementById('firstName').value.trim(),
    lastName: document.getElementById('lastName').value.trim(),
    email: document.getElementById('email').value.trim(),
    mobile: document.getElementById('mobile').value.trim(),
    department: document.getElementById('department').value.trim(),
    designation: document.getElementById('designation').value.trim(),
    salary: Number(document.getElementById('salary').value),
    joiningDate: document.getElementById('joiningDate').value,
    status: document.getElementById('status').value
  };

  const id = document.getElementById('employeeId').value;
  const method = id ? 'PUT' : 'POST';
  const url = id ? `/api/employees/${id}` : '/api/employees';

  try {
    showLoading(true);
    const response = await fetch(url, {
      method,
      headers: {'Content-Type': 'application/json'},
      body: JSON.stringify(payload)
    });
    if (!response.ok) {
      const error = await response.json().catch(() => null);
      throw new Error(error?.message || 'Save failed');
    }
    employeeModal.hide();
    loadEmployees();
    loadDashboard();
    showToast(id ? 'Employee updated successfully.' : 'Employee created successfully.', 'success');
  } catch (error) {
    showToast(error.message, 'danger');
  } finally {
    showLoading(false);
  }
}

async function confirmDelete() {
  if (!deleteEmployeeId) {
    return;
  }

  try {
    showLoading(true);
    const response = await fetch(`/api/employees/${deleteEmployeeId}`, {method: 'DELETE'});
    if (!response.ok) {
      const error = await response.json().catch(() => null);
      throw new Error(error?.message || 'Delete failed');
    }
    deleteModal.hide();
    loadEmployees();
    loadDashboard();
    showToast('Employee deleted successfully.', 'success');
  } catch (error) {
    showToast(error.message, 'danger');
  } finally {
    showLoading(false);
  }
}

function showToast(message, type = 'success') {
  const toastContainer = document.getElementById('toastContainer');
  const toastId = `toast-${Date.now()}`;
  const toastElement = document.createElement('div');
  toastElement.className = `toast align-items-center text-bg-${type} border-0`;
  toastElement.setAttribute('role', 'status');
  toastElement.setAttribute('aria-live', 'polite');
  toastElement.setAttribute('aria-atomic', 'true');
  toastElement.id = toastId;
  toastElement.innerHTML = `
    <div class="d-flex">
      <div class="toast-body">${message}</div>
      <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
    </div>
  `;
  toastContainer.appendChild(toastElement);
  const toast = new bootstrap.Toast(toastElement, {delay: 4000});
  toast.show();
  toastElement.addEventListener('hidden.bs.toast', () => toastElement.remove());
}

function formatCurrency(value) {
  return new Intl.NumberFormat('en-US', {style: 'currency', currency: 'USD'}).format(value);
}

function formatDate(value) {
  if (!value) {
    return '-';
  }
  return new Date(value).toLocaleDateString('en-US', {
    year: 'numeric', month: 'short', day: 'numeric'
  });
}
