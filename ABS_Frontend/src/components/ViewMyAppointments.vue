<template>
  <div class="appointments-root">
    <header class="appointments-header">
      <div class="header-left">
        <img src="/src/assets/images/Icon.png" alt="appointments" class="header-icon" />
        <div>
          <h2 class="page-title">My Appointments</h2>
          <p class="page-subtitle">Manage your booked services</p>
        </div>
      </div>
      <button class="btn secondary" @click="goBack">
        <font-awesome-icon icon="arrow-left" style="margin-right: 6px" />Back
      </button>
    </header>

    <section class="appointments-card">
      <p v-if="!userId" class="muted">You must be signed in to view your appointments.</p>
      <div v-if="loading">Loading appointments…</div>
      <div v-if="error" class="text-red">{{ error }}</div>
      <div v-if="successMsg" class="text-green">{{ successMsg }}</div>

      <div v-if="enriched.length">
        <div class="tabs">
          <button
            :class="['tab', activeTab === 'active' ? 'active' : '']"
            @click="activeTab = 'active'"
          >
            <font-awesome-icon icon="calendar-days" style="margin-right: 6px" />Active ({{
              activeAppointments.length
            }})
          </button>
          <button
            :class="['tab', activeTab === 'archived' ? 'active' : '']"
            @click="activeTab = 'archived'"
          >
            <font-awesome-icon icon="clock" style="margin-right: 6px" />Archived ({{
              archivedAppointments.length
            }})
          </button>
        </div>

        <div class="appointments-list">
          <div
            v-for="a in activeTab === 'active' ? activeAppointments : archivedAppointments"
            :key="a.id || a._id || a.appointmentId"
            class="appointment-row"
          >
            <div class="col service">
              <div class="value strong">{{ a.serviceDisplay }}</div>
              <div class="muted small">
                <font-awesome-icon icon="building" class="row-icon" />{{ a.branchDisplay }}
              </div>
              <div v-if="a.branchAddress" class="muted small">
                <font-awesome-icon icon="location-dot" class="row-icon" />{{ a.branchAddress }}
              </div>
              <div v-if="a.branchPhone" class="muted small">
                <font-awesome-icon icon="phone" class="row-icon" />{{ a.branchPhone }}
              </div>
              <div v-if="a.branchEmail" class="muted small">
                <font-awesome-icon icon="envelope" class="row-icon" />{{ a.branchEmail }}
              </div>
            </div>

            <div class="col time">
              <div class="value">
                <font-awesome-icon icon="clock" class="row-icon" />{{ a.timeDisplay }}
              </div>
            </div>

            <div class="col reason">
              <div class="value">{{ a.reason || '—' }}</div>
            </div>

            <div class="col actions">
              <button
                v-if="activeTab === 'active'"
                class="icon-btn"
                title="Edit appointment"
                @click="openEdit(a)"
              >
                <font-awesome-icon icon="pen" />
              </button>
              <button
                class="icon-btn danger"
                title="Cancel appointment"
                :disabled="deletingId === getAppointmentId(a)"
                @click="confirmCancel(a)"
              >
                <font-awesome-icon icon="trash" />
                <span class="cancel-label">Cancel</span>
              </button>
            </div>
          </div>
        </div>
      </div>

      <div v-else-if="!loading" class="muted">No appointments found.</div>
    </section>

    <footer class="appointments-footer">
      <h3>How to cancel a timeslot</h3>
      <p>
        Please cancel at least one hour before the scheduled time. Email
        <strong>ABS@Capitecbank.co.za</strong> with the branch name, date and time.
      </p>
    </footer>

    <BookAppointment
      v-if="showEditModal"
      :branch="branchForEdit"
      :edit-mode="true"
      :appointment="editAppointment"
      @close="showEditModal = false"
      @booked="onEdited"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import BookAppointment from './BookAppointment.vue';
import { useUserAppointments, useDeleteAppointment } from '../composables/useAppointments';
import { useBranches } from '../composables/useBranches';
import { useServices } from '../composables/useServices';
import { resolveApiError } from '../utils/apiError';
import auth from '../services/auth';

const storedUser = auth.getUser();
const userId = storedUser?.uuid ?? storedUser?.UUID ?? storedUser?.userId ?? storedUser?.id ?? '';

const {
  data: rawAppointments,
  isLoading: loading,
  error: fetchError,
} = useUserAppointments(userId);
const { data: serviceList } = useServices();
const { data: branchList } = useBranches();
const { mutate: deleteMutate } = useDeleteAppointment();

const deletingId = ref<string | null>(null);
const error = ref('');
const successMsg = ref<string | null>(null);
const showEditModal = ref(false);
const editAppointment = ref<any | null>(null);
const activeTab = ref<'active' | 'archived'>('active');

watch(fetchError, (fetchErr: any) => {
  if (fetchErr) error.value = resolveApiError(fetchErr) || 'Failed to load appointments';
});

const serviceMap = computed(() => {
  const map: Record<string, string> = {};
  for (const service of serviceList.value ?? []) map[service.id] = service.name;
  return map;
});

const branchMap = computed(() => {
  const map: Record<string, string> = {};
  for (const branch of branchList.value ?? []) map[branch.branchId] = branch.branchName;
  return map;
});

const branchInfoMap = computed(() => {
  const map: Record<string, { address: string; phone: string; email: string }> = {};
  for (const branch of branchList.value ?? []) {
    map[branch.branchId] = {
      address: branch.address,
      phone: branch.phoneNumber,
      email: branch.email,
    };
  }
  return map;
});

function timeLabel(appointment: any): string {
  const tryPair = (startRaw: any, endRaw: any) => {
    if (!startRaw || !endRaw) return null;
    try {
      const startDate = new Date(startRaw);
      const endDate = new Date(endRaw);
      if (isNaN(startDate.getTime()) || isNaN(endDate.getTime())) return null;
      return `${startDate.toLocaleDateString()} ${startDate.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })} - ${endDate.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`;
    } catch {
      return null;
    }
  };
  return (
    tryPair(
      appointment.startTime ?? appointment.start ?? appointment.timeSlotStart,
      appointment.endTime ?? appointment.end ?? appointment.timeSlotEnd
    ) ??
    (appointment.timeSlot
      ? tryPair(
          appointment.timeSlot.startTime ?? appointment.timeSlot.start,
          appointment.timeSlot.endTime ?? appointment.timeSlot.end
        )
      : null) ??
    appointment.time ??
    appointment.slot ??
    appointment.timeSlotId ??
    '—'
  );
}

const enriched = computed(() => {
  const items = rawAppointments.value ?? [];
  const getCreated = (appointment: any) =>
    appointment?.createdAt ??
    appointment?.created ??
    appointment?.timestamp ??
    appointment?.date ??
    null;
  const ordered = items.slice().sort((appointmentA, appointmentB) => {
    const createdA = getCreated(appointmentA) ? new Date(getCreated(appointmentA)).getTime() : 0;
    const createdB = getCreated(appointmentB) ? new Date(getCreated(appointmentB)).getTime() : 0;
    return createdB - createdA;
  });
  return ordered.map((appointment: any) => {
    const serviceId = appointment.serviceId ?? appointment.service ?? null;
    const branchId = appointment.branchId ?? appointment.branch ?? null;
    return {
      ...appointment,
      serviceDisplay:
        appointment.serviceName ??
        (serviceId ? serviceMap.value[String(serviceId)] : null) ??
        serviceId ??
        '—',
      branchDisplay:
        appointment.branchName ??
        (branchId ? branchMap.value[String(branchId)] : null) ??
        branchId ??
        '—',
      branchAddress:
        appointment.branchAddress ??
        appointment.address ??
        (branchId ? branchInfoMap.value[String(branchId)]?.address : '') ??
        '',
      branchPhone:
        appointment.branchPhone ??
        appointment.phone ??
        (branchId ? branchInfoMap.value[String(branchId)]?.phone : '') ??
        '',
      branchEmail:
        appointment.branchEmail ??
        appointment.email ??
        (branchId ? branchInfoMap.value[String(branchId)]?.email : '') ??
        '',
      timeDisplay: timeLabel(appointment),
    };
  });
});

function parseStart(appointment: any): Date | null {
  const startCandidate =
    appointment.startTime ??
    appointment.timeSlotStart ??
    appointment.start ??
    appointment.timeSlot?.startTime ??
    null;
  if (!startCandidate) return null;
  try {
    const startDate = new Date(startCandidate);
    return isNaN(startDate.getTime()) ? null : startDate;
  } catch {
    return null;
  }
}

const startOfToday = computed(() => {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return today;
});

const activeAppointments = computed(() =>
  enriched.value.filter((appointment) => {
    const startDate = parseStart(appointment);
    return !startDate || startDate >= startOfToday.value;
  })
);
const archivedAppointments = computed(() =>
  enriched.value.filter((appointment) => {
    const startDate = parseStart(appointment);
    return !!startDate && startDate < startOfToday.value;
  })
);

function getAppointmentId(appointment: any): string | null {
  return appointment?.id ?? appointment?._id ?? appointment?.appointmentId ?? null;
}

function openEdit(appointment: any) {
  const id = getAppointmentId(appointment);
  const orig = id
    ? (rawAppointments.value ?? []).find(
        (rawAppointment: any) => getAppointmentId(rawAppointment) === id
      )
    : null;
  const source = orig ?? appointment;
  const branchId = source.branchId ?? source.branch ?? null;
  editAppointment.value = {
    ...source,
    branchName:
      source.branchName ?? (branchId ? branchMap.value[branchId] : null) ?? branchId ?? '',
    branchAddress:
      source.branchAddress ??
      source.address ??
      (branchId ? branchInfoMap.value[branchId]?.address : '') ??
      '',
    branchPhone:
      source.branchPhone ??
      source.phone ??
      (branchId ? branchInfoMap.value[branchId]?.phone : '') ??
      '',
    branchEmail:
      source.branchEmail ??
      source.email ??
      (branchId ? branchInfoMap.value[branchId]?.email : '') ??
      '',
  };
  showEditModal.value = true;
}

const branchForEdit = computed(() => {
  const appointment = editAppointment.value;
  if (!appointment) return null;
  const branchId = appointment.branchId ?? appointment.branch ?? null;
  return {
    branchId,
    branchName: appointment.branchName ?? appointment.branchDisplay ?? branchId ?? '',
    address: appointment.branchAddress ?? appointment.address ?? '',
    phoneNumber: appointment.branchPhone ?? appointment.phone ?? '',
    email: appointment.branchEmail ?? appointment.email ?? '',
  };
});

function onEdited() {
  showEditModal.value = false;
  successMsg.value = 'Appointment updated.';
  setTimeout(() => {
    successMsg.value = null;
  }, 3000);
}

function confirmCancel(appointment: any) {
  const id = getAppointmentId(appointment);
  if (!id) {
    alert('Unable to determine appointment id');
    return;
  }
  if (!window.confirm('Are you sure you want to cancel this appointment?')) return;
  deletingId.value = id;
  deleteMutate(id, {
    onSuccess: () => {
      deletingId.value = null;
    },
    onError: (err: any) => {
      deletingId.value = null;
      error.value = resolveApiError(err) || 'Failed to cancel appointment';
    },
  });
}

function goBack() {
  window.history.back();
}
</script>

<style scoped>
:root {
  --card-bg: #ffffff;
  --muted: #6b7280;
  --accent: var(--capitec-blue, #0066cc);
  --surface-shadow: 0 10px 30px rgba(12, 18, 38, 0.06);
  --danger: #c82333;
}

.appointments-root {
  padding: 28px 20px;
  max-width: 1100px;
  margin: 18px auto;
  font-family:
    Inter,
    system-ui,
    -apple-system,
    'Segoe UI',
    Roboto,
    Arial;
  color: #0f1724;
}

.appointments-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}
.header-icon {
  height: 48px;
  border-radius: 12px;
}
.page-title {
  margin: 0;
  font-size: 22px;
  font-weight: 700;
}
.page-subtitle {
  margin: 2px 0 0;
  font-size: 13px;
  color: var(--muted);
}

.appointments-card {
  background: var(--card-bg);
  border-radius: 12px;
  padding: 16px;
  border: 1px solid rgba(15, 23, 42, 0.04);
  box-shadow: var(--surface-shadow);
}

.appointments-list {
  display: flex;
  flex-direction: column;
  margin-top: 8px;
}

.appointment-row {
  display: grid;
  grid-template-columns: 2.2fr 1.5fr 1.7fr 0.9fr;
  align-items: center;
  padding: 14px 16px;
  border-bottom: 1px solid rgba(15, 23, 42, 0.03);
  gap: 8px;
}
.appointment-row:hover {
  background: linear-gradient(90deg, rgba(2, 6, 23, 0.02), rgba(255, 255, 255, 0));
}
.appointment-row:last-child {
  border-bottom: none;
}

.col {
  display: flex;
  flex-direction: column;
}
.col.service .strong {
  font-weight: 700;
}
.col .muted {
  color: var(--muted);
  font-size: 13px;
}
.col.time .value {
  font-weight: 600;
}
.col.reason .value {
  color: #111827;
}

.col.actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
.icon-btn {
  background: #fff;
  border: 1px solid #eef4ff;
  padding: 8px;
  border-radius: 8px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}
.icon-btn:hover {
  box-shadow: 0 8px 20px rgba(2, 6, 23, 0.06);
}
.icon-btn.danger {
  background: linear-gradient(180deg, rgba(200, 25, 51, 0.06), #fff);
  border-color: rgba(200, 25, 51, 0.12);
}

.text-red {
  color: var(--danger);
}
.text-green {
  color: #059669;
}

.row-icon {
  margin-right: 4px;
  color: var(--accent);
  opacity: 0.7;
  font-size: 11px;
}

.tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}
.tab {
  padding: 8px 16px;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  background: #fff;
  cursor: pointer;
  font-weight: 600;
  font-size: 13px;
  display: inline-flex;
  align-items: center;
}
.tab.active {
  background: var(--accent, #0066cc);
  color: #fff;
  border-color: var(--accent, #0066cc);
}

.appointments-footer {
  margin-top: 18px;
  padding: 14px 0;
  color: var(--muted);
}

.value {
  font-size: 14px;
  color: #111827;
}
.value.strong {
  font-weight: 600;
}
.small {
  font-size: 12px;
}
.muted {
  color: var(--muted);
}

.icon-btn {
  border: 1px solid #e5e7eb;
  background: #ffffff;
  border-radius: 8px;
  padding: 6px 8px;
}
.icon-btn:hover {
  background: #f3f4f6;
}
.icon-btn.danger {
  color: var(--danger);
}
.cancel-label {
  font-size: 12px;
  font-weight: 600;
  margin-left: 4px;
}

.appointments-footer {
  max-width: 720px;
  margin: 28px auto 40px;
  padding-top: 16px;
  border-top: 1px solid #e5e7eb;
}
.appointments-footer h3 {
  margin: 0 0 6px;
  font-size: 16px;
}

.text-red {
  color: #b00020;
}
.text-green {
  color: #047857;
  margin: 10px 16px;
}

.btn.secondary {
  border: 1px solid #d1d5db;
  padding: 8px 14px;
  border-radius: 10px;
  background: #ffffff;
  cursor: pointer;
}

@media (max-width: 880px) {
  .appointments-root {
    padding: 18px;
  }
  .appointment-row {
    grid-template-columns: 1fr;
    grid-auto-rows: auto;
    padding: 12px 10px;
  }
  .col.actions {
    justify-content: flex-start;
    margin-top: 8px;
  }
}
</style>
