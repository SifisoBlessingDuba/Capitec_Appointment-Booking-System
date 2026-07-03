<template>
  <div class="modal-backdrop" @click.self="close">
    <div class="modal">
      <header class="modal-header">
        <h3>Book appointment — {{ branch?.branchName }}</h3>
        <button class="close" @click="close"><font-awesome-icon icon="xmark" /></button>
      </header>

      <div class="modal-body">
        <p v-if="branch">
          <font-awesome-icon icon="location-dot" class="info-icon" /><strong>{{
            branch.address
          }}</strong>
        </p>
        <p>
          <font-awesome-icon icon="phone" class="info-icon" />{{
            branch?.phoneNumber
          }}&nbsp;&nbsp;<font-awesome-icon
            icon="envelope"
            class="info-icon"
            style="margin-left: 6px"
          />{{ branch?.email }}
        </p>

        <hr style="margin: 12px 0" />

        <h4>Booking details</h4>
        <div class="booking-details">
          <div class="field">
            <label class="label"
              ><font-awesome-icon icon="building" class="info-icon" />Service Required</label
            >
            <select v-model="service" class="input full">
              <option disabled value="">-- select service --</option>
              <option v-for="opt in safeServiceOptions" :key="opt.id" :value="opt.id">
                {{ opt.name }}
              </option>
            </select>
          </div>

          <div class="field">
            <label class="label"
              ><font-awesome-icon icon="calendar-days" class="info-icon" />Choose a date</label
            >
            <input v-model="selectedDate" type="date" class="input full" @change="onDateChange" />
          </div>

          <div class="field">
            <label class="label"
              ><font-awesome-icon icon="clock" class="info-icon" />Choose a timeslot</label
            >
            <select v-model="selectedSlot" class="input full">
              <option disabled value="">-- select --</option>
              <option
                v-for="slot in timeslotList"
                :key="slot.id"
                :value="slot.id"
                :disabled="!slot.available"
              >
                {{ slot.label }}
              </option>
            </select>
          </div>

          <div class="field">
            <label class="label">Booking Purpose</label>
            <input v-model="description" placeholder="Purpose / notes" class="input full" />
          </div>
        </div>

        <p v-if="error" class="text-red">{{ error }}</p>
        <p v-if="success" class="text-green">{{ success }}</p>

        <div
          v-if="service || safeServiceOptions.length"
          class="service-desc"
          style="margin-top: 14px; padding-top: 12px; border-top: 1px dashed #eee"
        >
          <h4 style="margin: 0 0 8px 0">Service details</h4>
          <div v-if="selectedService && selectedService.description">
            <p class="muted">
              {{
                typeof selectedService.description === 'string'
                  ? selectedService.description
                  : (selectedService.description || []).join(' ')
              }}
            </p>
          </div>
          <div v-else-if="serviceDescription.length">
            <ul style="margin: 0; padding-left: 18px">
              <li v-for="(line, idx) in serviceDescription" :key="idx" class="muted">{{ line }}</li>
            </ul>
          </div>

          <div
            v-if="
              selectedService && selectedService.requirements && selectedService.requirements.length
            "
            style="margin-top: 8px"
          >
            <strong>Please bring the following:</strong>
            <ul style="margin: 6px 0 0 18px">
              <li
                v-for="(requirement, index) in selectedService.requirements"
                :key="index"
                class="muted"
              >
                {{ requirement }}
              </li>
            </ul>
          </div>
        </div>
      </div>

      <footer class="modal-footer">
        <button class="btn secondary" @click="close">Cancel</button>
        <button class="btn primary" :disabled="loading" @click="submit">
          <span v-if="loading">Booking...</span>
          <span v-else>
            <font-awesome-icon
              :icon="props.editMode ? 'pen' : 'calendar-plus'"
              style="margin-right: 6px"
            />
            {{ props.editMode ? 'Update' : 'Book' }}
          </span>
        </button>
      </footer>
    </div>
  </div>
</template>
<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import { useServices } from '../composables/useServices';
import { useAvailableTimeslots } from '../composables/useTimeslots';
import { useBookAppointment, useUpdateAppointment } from '../composables/useAppointments';
import type { Branch } from '../api/branches';
import type { TimeSlot } from '../api/timeslots';
import auth from '../services/auth';

const props = defineProps<{ branch: Branch | null; editMode?: boolean; appointment?: any }>();
const emit = defineEmits<{
  (e: 'close'): void;
  (e: 'booked', payload: any): void;
}>();

const selectedSlot = ref('');
const selectedDate = ref('');
const service = ref('');
const description = ref('');
const error = ref('');
const success = ref('');

const branchId = computed(() => props.branch?.branchId ?? '');

const { data: serviceOptions } = useServices();
const { data: rawSlots } = useAvailableTimeslots(branchId);

const safeServiceOptions = computed(() => serviceOptions.value ?? []);
const selectedService = computed(() =>
  safeServiceOptions.value.find((serviceOption) => serviceOption.id === service.value)
);
const serviceDescription = computed(() => {
  const desc = selectedService.value?.description;
  if (!desc) return [];
  return Array.isArray(desc) ? desc : [desc];
});

type SlotWithOrig = TimeSlot & { __orig?: any };

const apiTimeSlots = computed<SlotWithOrig[]>(() => {
  const slots: SlotWithOrig[] = (rawSlots.value ?? []).map((slot) => ({ ...slot, __orig: slot }));

  if (props.editMode && props.appointment) {
    const ap = props.appointment;
    const targetId = ap.timeSlotId ?? null;
    const apStart = ap.startTime ?? ap.timeSlotStart ?? ap.start ?? null;

    const alreadyPresent = slots.some(
      (slot) =>
        slot.id === targetId ||
        (apStart &&
          slot.startTime &&
          new Date(slot.startTime).toISOString() === new Date(apStart).toISOString())
    );

    if (!alreadyPresent && apStart) {
      try {
        const slotStartDate = new Date(apStart);
        const slotEndDate = ap.endTime ? new Date(ap.endTime) : null;
        const dateIso = slotStartDate.toISOString().slice(0, 10);
        const startTimeStr = slotStartDate.toLocaleTimeString([], {
          hour: '2-digit',
          minute: '2-digit',
        });
        const endTimeStr = slotEndDate
          ? slotEndDate.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
          : '';
        const synthetic: SlotWithOrig = {
          id: targetId ?? `appt-${branchId.value}-${dateIso}-${startTimeStr.replace(/[: ]/g, '')}`,
          label: endTimeStr ? `${startTimeStr} - ${endTimeStr}` : startTimeStr,
          startTime: apStart,
          endTime: ap.endTime ?? '',
          available: false,
          dateIso,
          __orig: { id: targetId, startTime: apStart, endTime: ap.endTime ?? null },
        };
        return [synthetic, ...slots];
      } catch {}
    }
  }
  return slots;
});

const timeslotList = computed(() => {
  if (!selectedDate.value) return apiTimeSlots.value;
  return apiTimeSlots.value.filter((slot) => slot.dateIso === selectedDate.value);
});

watch(
  () => props.appointment,
  (ap) => {
    if (!ap) return;
    service.value = ap.serviceId ?? ap.service ?? '';
    description.value = ap.reason ?? '';
    const ts = ap.timeSlotId ?? ap.timeSlot ?? ap.slot ?? null;
    if (ts) selectedSlot.value = ts;
    const apStart = ap.startTime ?? ap.timeSlotStart ?? ap.start ?? null;
    if (apStart) {
      try {
        selectedDate.value = new Date(apStart).toISOString().slice(0, 10);
      } catch {}
    }
  },
  { immediate: true }
);

watch(apiTimeSlots, (slots) => {
  if (!selectedSlot.value && slots.length) {
    selectedSlot.value = slots[0]!.id;
    if (slots[0]!.dateIso) selectedDate.value = slots[0]!.dateIso;
  }
});

function onDateChange() {
  const first = apiTimeSlots.value.find((slot) => slot.dateIso === selectedDate.value);
  if (first) selectedSlot.value = first.id;
}

const { mutate: bookMutate, isPending: bookPending } = useBookAppointment();
const { mutate: updateMutate, isPending: updatePending } = useUpdateAppointment();
const loading = computed(() => bookPending.value || updatePending.value);

function close() {
  emit('close');
}

function buildConfirmation(sel: SlotWithOrig | undefined, reasonText: string) {
  const slotLabel = sel?.label ?? '';
  const slotDate = sel?.dateIso ?? selectedDate.value ?? '';
  const displayDate = slotDate ? new Date(slotDate).toLocaleDateString() : '';
  return {
    branchName: props.branch?.branchName ?? '',
    branchAddress: (props.branch as any)?.address ?? '',
    branchPhone: props.branch?.phoneNumber ?? '',
    branchEmail: props.branch?.email ?? '',
    serviceName: selectedService.value?.name ?? '',
    time: slotLabel ? (displayDate ? `${displayDate} ${slotLabel}` : slotLabel) : displayDate,
    reason: reasonText,
  };
}

function resolveApiError(err: any): string {
  const resp = err?.response?.data;
  if (!resp) return err?.message ?? 'Operation failed';
  if (typeof resp === 'string') return resp;
  return resp.message ?? resp.error ?? JSON.stringify(resp);
}

function submit() {
  error.value = '';
  success.value = '';
  if (!props.branch) return;
  if (!selectedSlot.value) {
    error.value = 'Please select a timeslot';
    return;
  }
  if (!service.value) {
    error.value = 'Please select a service';
    return;
  }

  const storedUser = auth.getUser();
  const userId = storedUser?.uuid ?? storedUser?.UUID ?? storedUser?.userId ?? '';
  if (!userId) {
    error.value = 'You must be signed in to book';
    return;
  }
  if (!branchId.value) {
    error.value = 'Invalid branch selected';
    return;
  }

  const reasonText = description.value.trim() || 'Consultation';
  const sel = apiTimeSlots.value.find((slot) => slot.id === selectedSlot.value) as
    | SlotWithOrig
    | undefined;

  const payload = {
    userId,
    branchId: branchId.value,
    serviceId: service.value,
    timeSlotId: sel?.__orig?.id ?? null,
    startTime: sel?.__orig?.startTime ?? sel?.__orig?.start ?? undefined,
    endTime: sel?.__orig?.endTime ?? sel?.__orig?.end ?? undefined,
    reason: reasonText,
  };

  const apId =
    props.appointment?.id ??
    props.appointment?.ID ??
    props.appointment?._id ??
    props.appointment?.appointmentId ??
    null;

  if (props.editMode && apId) {
    updateMutate(
      { id: apId, payload },
      {
        onSuccess: () => {
          success.value = 'Appointment updated.';
          emit('booked', buildConfirmation(sel, reasonText));
        },
        onError: (err: any) => {
          error.value = resolveApiError(err);
        },
      }
    );
  } else {
    bookMutate(payload, {
      onSuccess: () => {
        success.value = 'Booking confirmed.';
        emit('booked', buildConfirmation(sel, reasonText));
      },
      onError: (err: any) => {
        error.value = resolveApiError(err);
      },
    });
  }
}
</script>

<style scoped>
.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
  backdrop-filter: blur(2px);
}

.modal {
  background: #ffffff;
  border-radius: 14px;
  max-width: 560px;
  width: 100%;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.25);
  overflow: hidden;
  font-family:
    system-ui,
    -apple-system,
    BlinkMacSystemFont,
    'Segoe UI',
    sans-serif;
}

.modal-header {
  padding: 16px 20px;
  background: linear-gradient(135deg, #004aad, #0066cc);
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.modal-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 700;
}

.modal-header small {
  display: block;
  font-size: 12px;
  opacity: 0.8;
}

.close {
  background: transparent;
  border: none;
  font-size: 22px;
  color: #ffffff;
  cursor: pointer;
  line-height: 1;
}

.modal-body {
  padding: 22px 24px;
  background: #ffffff;
  font-size: 14px;
  line-height: 1.6;
  color: #111827;
}

.modal-body p {
  margin: 0 0 8px;
}

.modal-body hr {
  border: none;
  border-top: 1px solid #e5e7eb;
  margin: 16px 0;
}

.hours-list {
  list-style: none;
  padding: 0;
  margin: 8px 0 0;
}

.hours-list li {
  margin: 4px 0;
  font-size: 13px;
  color: #374151;
}

.service-desc,
.info-panel {
  background: #f8fafc;
  border-radius: 10px;
  padding: 14px 16px;
  margin-top: 12px;
}

.booking-details {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px 16px;
  margin-top: 12px;
}

.booking-details .field {
  display: flex;
  flex-direction: column;
}

.booking-details .field:last-child {
  grid-column: 1 / -1;
}

.label {
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 6px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.info-icon {
  color: #0066cc;
  opacity: 0.8;
  font-size: 12px;
  flex-shrink: 0;
}

.input.full {
  width: 100%;
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid #e6edf8;
  background: #fbfdff;
  font-size: 14px;
  transition:
    border-color 0.15s ease,
    box-shadow 0.15s ease;
}

.input.full:focus {
  outline: none;
  border-color: #0066cc;
  box-shadow: 0 6px 16px rgba(0, 102, 204, 0.08);
}

.modal-footer {
  padding: 16px 24px;
  background: #f9fafb;
  border-top: 1px solid #e5e7eb;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.btn {
  padding: 10px 16px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  border: none;
}

.btn.primary {
  background: #0066cc;
  color: #ffffff;
}

.btn.primary:hover {
  background: #005bb5;
}

.btn.secondary {
  background: #e5e7eb;
  color: #111827;
}

.btn.secondary:hover {
  background: #d1d5db;
}
</style>
