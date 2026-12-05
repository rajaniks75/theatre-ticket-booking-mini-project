const API = '/api/v1/theatre-bookings';
const $ = id => document.getElementById(id);

function alertMessage(message, type = 'success') {
  const box = $('alertBox');
  box.className = `alert alert-${type}`;
  box.textContent = message;
  window.scrollTo({ top: 0, behavior: 'smooth' });
}
function clearAlert() { $('alertBox').className = 'alert d-none'; }
async function request(url, options = {}) {
  const response = await fetch(url, { ...options, headers: { 'Content-Type': 'application/json', ...(options.headers || {}) } });
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try { const data = await response.json(); message = data.message || message; } catch (_) {}
    throw new Error(message);
  }
  return response.status === 204 ? null : response.json();
}
function safe(value) {
  return String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
}
function resetForm() {
  $('bookingForm').reset();
  $('bookingId').value = '';
  $('formTitle').textContent = 'Create Ticket Booking';
  $('saveButton').textContent = 'Save Booking';
  $('showDate').min = new Date().toISOString().slice(0, 10);
}
function payload() {
  const seatsBooked = Number($('seatsBooked').value);
  const unitPrice = Number($('unitPrice').value);
  // Send totalAmount as requested by the API contract. The backend recalculates
  // it before saving, so the server remains the source of truth.
  const totalAmount = Number((seatsBooked * unitPrice).toFixed(2));
  return {
    customerName: $('customerName').value.trim(),
    movieName: $('movieName').value.trim(),
    showDate: $('showDate').value,
    showTime: $('showTime').value,
    seatsBooked,
    unitPrice,
    totalAmount
  };
}
function updateSummary(rows) {
  const total = rows.reduce((sum, row) => sum + Number(row.totalAmount || 0), 0);
  $('bookingSummary').textContent = `${rows.length} booking(s)`;
  $('amountSummary').textContent = `Total amount: ₹${total.toLocaleString('en-IN', {minimumFractionDigits: 2, maximumFractionDigits: 2})}`;
}
async function loadBookings() {
  const params = new URLSearchParams();
  const date = $('filterDate').value, movie = $('filterMovie').value.trim(), customer = $('filterCustomer').value.trim();
  if (date) params.set('showDate', date);
  if (movie) params.set('movieName', movie);
  if (customer) params.set('customerName', customer);
  try {
    const rows = await request(`${API}${params.toString() ? '?' + params.toString() : ''}`);
    const body = $('bookingTable');
    if (!rows.length) body.innerHTML = '<tr><td colspan="9" class="text-center text-muted">No bookings found.</td></tr>';
    else body.innerHTML = rows.map(b => `<tr>
      <td>${b.bookingId}</td><td>${safe(b.customerName)}</td><td>${safe(b.movieName)}</td>
      <td>${safe(b.showDate)}</td><td>${safe(b.showTime)}</td><td>${b.seatsBooked}</td>
      <td>₹${Number(b.unitPrice).toFixed(2)}</td><td class="fw-semibold">₹${Number(b.totalAmount).toFixed(2)}</td>
      <td class="text-nowrap"><button class="btn btn-sm btn-warning action-btn" data-action="edit" data-id="${b.bookingId}">Edit</button>
      <button class="btn btn-sm btn-danger action-btn" data-action="delete" data-id="${b.bookingId}">Cancel</button></td>
    </tr>`).join('');
    updateSummary(rows);
  } catch (error) { alertMessage(error.message, 'danger'); }
}
$('bookingForm').addEventListener('submit', async event => {
  event.preventDefault(); clearAlert();
  if (!$('bookingForm').reportValidity()) return;
  if (Number($('seatsBooked').value) <= 0) return alertMessage('Seats booked must be greater than zero.', 'danger');
  if (Number($('unitPrice').value) <= 0) return alertMessage('Ticket price must be greater than zero.', 'danger');
  const id = $('bookingId').value;
  try {
    await request(id ? `${API}/${id}` : API, { method: id ? 'PUT' : 'POST', body: JSON.stringify(payload()) });
    alertMessage(id ? 'Booking updated successfully.' : 'Ticket booking created successfully.');
    resetForm(); await loadBookings();
  } catch (error) { alertMessage(error.message, 'danger'); }
});
$('bookingTable').addEventListener('click', async event => {
  const button = event.target.closest('button[data-action]');
  if (!button) return;
  const id = button.dataset.id;
  try {
    if (button.dataset.action === 'edit') {
      const b = await request(`${API}/${id}`);
      $('bookingId').value = b.bookingId;
      $('customerName').value = b.customerName;
      $('movieName').value = b.movieName;
      $('showDate').value = b.showDate;
      $('showTime').value = b.showTime;
      $('seatsBooked').value = b.seatsBooked;
      $('unitPrice').value = b.unitPrice;
      $('formTitle').textContent = `Edit Booking #${b.bookingId}`;
      $('saveButton').textContent = 'Update Booking';
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } else if (button.dataset.action === 'delete') {
      if (!confirm(`Cancel booking #${id}?`)) return;
      await request(`${API}/${id}`, { method: 'DELETE' });
      alertMessage('Booking cancelled successfully.');
      await loadBookings();
    }
  } catch (error) { alertMessage(error.message, 'danger'); }
});
$('filterButton').addEventListener('click', loadBookings);
$('showAllButton').addEventListener('click', () => {
  $('filterDate').value = ''; $('filterMovie').value = ''; $('filterCustomer').value = '';
  loadBookings();
});
$('resetButton').addEventListener('click', resetForm);
document.addEventListener('DOMContentLoaded', () => { resetForm(); loadBookings(); });
