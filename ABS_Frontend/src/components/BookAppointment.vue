<template>
  <div class="modal-backdrop" @click.self="close">
    <div class="modal">
      <header class="modal-header">
        <h3>Book appointment — {{ branch?.branchName }} (470010)</h3>
        <button class="close" @click="close">×</button>
      </header>

      <div class="modal-body">
        <p v-if="branch"><strong>Address:</strong> {{ branch.address }} </p>
        <p><strong>Phone:</strong> {{ branch?.phoneNumber }} • <strong>Email:</strong> {{ branch?.email }}</p>

        <hr style="margin:12px 0" />

        <h4>Booking details</h4>
        <div class="booking-details">
          <div class="field">
            <label class="label">Service Required</label>
            <select v-model="service" class="input full">
              <option disabled value="">-- select service --</option>
              <option v-for="opt in serviceOptions" :key="opt.id" :value="opt.id">{{ opt.name }}</option>
            </select>
          </div>

          <div class="field">
            <label class="label">Choose a date</label>
            <input type="date" v-model="selectedDate" class="input full" @change="onDateChange" />
          </div>

          <div class="field">
            <label class="label">Choose a timeslot</label>
            <select v-model="selectedSlot" class="input full">
              <option disabled value="">-- select --</option>
              <option v-for="s in timeslotList" :key="s.id" :value="s.id" :disabled="!s.available">{{ s.label }}</option>
            </select>
          </div>

          <div class="field">
            <label class="label">Booking Purpose</label>
            <input v-model="description" placeholder="Purpose / notes" class="input full" />
          </div>
        </div>

        <p v-if="error" class="text-red">{{ error }}</p>
        <p v-if="success" class="text-green">{{ success }}</p>

        <div class="service-desc" v-if="service || serviceOptions.length" style="margin-top:14px;padding-top:12px;border-top:1px dashed #eee">
          <h4 style="margin:0 0 8px 0">Service details</h4>
          <div v-if="selectedService && selectedService.description">
            <p class="muted">{{ typeof selectedService.description === 'string' ? selectedService.description : (selectedService.description || []).join(' ') }}</p>
          </div>
          <div v-else-if="serviceDescription.length">
            <ul style="margin:0;padding-left:18px">
              <li v-for="(line, idx) in serviceDescription" :key="idx" class="muted">{{ line }}</li>
            </ul>
          </div>

          <div v-if="selectedService && selectedService.requirements && selectedService.requirements.length" style="margin-top:8px">
            <strong>Please bring the following:</strong>
            <ul style="margin:6px 0 0 18px">
              <li v-for="(r, i) in selectedService.requirements" :key="i" class="muted">{{ r }}</li>
            </ul>
          </div>
        </div>
      </div>

      <footer class="modal-footer">
        <button class="btn secondary" @click="close">Cancel</button>
        <button class="btn primary" @click="submit" :disabled="loading">
          <span v-if="loading">Booking...</span>
          <span v-else>
            <font-awesome-icon v-if="props.editMode" :icon="['fas','pen']" />
            {{ props.editMode ? ' Update' : ' Book' }}
          </span>
        </button>
      </footer>
    </div>
  </div>
</template>
<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import api from '../services/api'

interface Branch { branchId?: string; branchName?: string; address?: string; phoneNumber?: string; email?: string }

const props = defineProps<{ branch: Branch | null, editMode?: boolean, appointment?: any }>()
const emit = defineEmits<{
  (e: 'close'): void
  (e: 'booked', payload: any): void
}>()

const selectedSlot = ref('')
const loading = ref(false)
const error = ref('')
const success = ref('')

const service = ref('')
const description = ref('')

const serviceOptions = ref<Array<{ id: string; name: string; description?: string | string[]; requirements?: string[] }>>([])
const apiTimeSlots = ref<Array<{ id: string; label: string; available: boolean; dateIso?: string }>>([])
const selectedDate = ref('')

const selectedService = computed(() => serviceOptions.value.find(s => s.id === service.value))
const branchId = computed(() => {
  const b = props.branch as any
  return b?.branchId || ''
})
const serviceDescription = computed(() => {
  const s = selectedService.value
  if (!s) return []
  if (Array.isArray(s.description)) return s.description
  if (typeof s.description === 'string') return [s.description]
  return []
})

async function loadServices() {
  try {
    const res = await api.get('/service/find-all')
    const items = Array.isArray(res.data) ? res.data : (res.data?.services || [])
    serviceOptions.value = items.map((s: any) => ({ id: s.id || s.name, name: s.name || s.title || String(s.id), description: s.description, requirements: s.requirements }))
  } catch (e) {
  }
}

async function loadTimeSlots(branchID?: string) {
  if (!branchID) return
  try {
  const ap = (props as any).appointment
  const edit = (props as any).editMode
    const res = await api.get(`/timeslot/branch/${branchID}/available`)
    const items = Array.isArray(res.data)
      ? res.data
      : Array.isArray(res.data?.timeslots)
        ? res.data.timeslots
        : Array.isArray(res.data?.available)
          ? res.data.available
          : Array.isArray(res.data?.data)
            ? res.data.data
            : Array.isArray(res.data?.slots)
              ? res.data.slots
              : []
    apiTimeSlots.value = items
      .filter((it: any) => {
        if (!it) return false
        if (it.available === true) return true
        
        if (edit && ap) {
          const targetTs = ap.timeSlotId || ap.timeSlot || ap.slot || null
          if (targetTs && (it.id === targetTs || it.id === ap.timeSlotId)) return true
          const apStart = ap.startTime || ap.timeSlotStart || ap.start || null
          if (apStart && it.startTime) {
            try {
              if (new Date(apStart).toISOString() === new Date(it.startTime).toISOString()) return true
            } catch {}
          }
        }
        return false
      })
      .map((it: any, idx: number) => {
        const origId = it.id ?? null
        const generatedId = origId || (it.slot ? String(it.slot) : (it.startTime ? `${branchID}::${it.startTime}` : `ts_${idx}`))
        let label = ''
        let dateIso: string | undefined
        if (it.startTime && it.endTime) {
          const s = new Date(it.startTime)
          const e = new Date(it.endTime)
          dateIso = s.toISOString().slice(0, 10)
          const st = s.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
          const et = e.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
          label = `${st} - ${et}`
        } else if (it.startTime) {
          const s = new Date(it.startTime)
          dateIso = s.toISOString().slice(0, 10)
          label = `${s.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`
        } else {
          label = it.slot || it.time || String(it)
        }
  return { id: generatedId, label, available: !!it.available, dateIso, __orig: it, __origId: origId }
      })
  if (!selectedSlot.value && apiTimeSlots.value.length) selectedSlot.value = apiTimeSlots.value[0]?.id || ''
    if (!selectedDate.value && apiTimeSlots.value.length) {
      const firstDate = apiTimeSlots.value.find((t: any) => t.dateIso)?.dateIso
      if (firstDate) selectedDate.value = firstDate
    }
  if (edit && ap) {
      const targetTs = ap.timeSlotId || null
      if (targetTs) {
        let match = apiTimeSlots.value.find((t: any) => t.__orig?.id === targetTs)
        if (!match) {
          const apStart = ap.startTime
          if (apStart) {
            try {
              const s1 = new Date(apStart).toISOString()
              match = apiTimeSlots.value.find((t: any) => { const s2 = t.__orig?.startTime ? new Date(t.__orig.startTime).toISOString() : null; return s2 === s1 })
            } catch {}
          }
        }
        if (match) {
          selectedSlot.value = match.id
          if (match.dateIso) selectedDate.value = match.dateIso
        }
        else {
          
          
          const apStart = ap.startTime || ap.timeSlotStart || ap.start || null
          const apEnd = ap.endTime || ap.timeSlotEnd || ap.end || null
          if (apStart) {
            try {
              const s = new Date(apStart)
              const e = apEnd ? new Date(apEnd) : null
              const dateIso = s.toISOString().slice(0,10)
              const st = s.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
              const et = e ? e.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) : ''
              const genId = ap.timeSlotId || `appt-${String(branchID)}-${dateIso}-${st.replace(/[: ]/g,'')}`
              const label = et ? `${st} - ${et}` : st
              const synthetic = { id: genId, label, available: false, dateIso, __orig: { id: ap.timeSlotId || null, startTime: apStart, endTime: apEnd } }
              
              apiTimeSlots.value = [synthetic, ...apiTimeSlots.value]
              selectedSlot.value = synthetic.id
              if (synthetic.dateIso) selectedDate.value = synthetic.dateIso
            } catch {}
          }
        }
      }
    }
  } catch (e) {
    
  }
}

onMounted(() => {
  loadServices()
})
watch(() => props.appointment, (ap) => {
  if (!ap) return
  service.value = ap.serviceId || ap.service || ''
  description.value = ap.reason || ''
  const ts = ap.timeSlotId || ap.timeSlot || ap.slot || null
  if (ts) selectedSlot.value = ts
  const apStart = ap.startTime || ap.timeSlotStart || ap.timeSlotStartTime || ap.time_slot_start || ap.start || null
  if (apStart) {
    try {
      selectedDate.value = new Date(apStart).toISOString().slice(0,10)
    } catch {}
  }
}, { immediate: true })

watch(() => props.branch, (b) => {
  if (b && (b as any).branchId) loadTimeSlots((b as any).branchId)
  else {
    apiTimeSlots.value = []
    selectedSlot.value = ''
  }
}, { immediate: true })

function onDateChange() {
  if (!selectedDate.value) return
  const first = apiTimeSlots.value.find((t: any) => t.dateIso === selectedDate.value)
  if (first) selectedSlot.value = first.id
}

const filteredTimeslots = computed(() => {
  if (!selectedDate.value) return apiTimeSlots.value
  return apiTimeSlots.value.filter(s => s.dateIso === selectedDate.value)
})

const timeslotList = computed(() => filteredTimeslots.value)

function close() { emit('close') }

async function submit() {
  error.value = ''
  success.value = ''
  if (!props.branch) return
  if (!selectedSlot.value) { error.value = 'Please select a timeslot'; return }
  if (!service.value) { error.value = 'Please select a service'; return }
  let storedUser: any = null
  try { storedUser = JSON.parse(localStorage.getItem('user') || 'null') } catch { storedUser = null }
  const activeUser = (storedUser && (storedUser.user || storedUser)) || null
  const userId =  activeUser?.uuid || ''
  if (!userId) { error.value = 'You must be signed in to book'; return }

  if (!branchId.value) { error.value = 'Invalid branch selected'; return }
  const reasonText = description.value && description.value.trim() ? description.value.trim() : 'Consultation'

  const payload: any = {
    userId: userId,
    branchId: branchId.value,
    serviceId: service.value,
  timeSlotId: null,
    reason: reasonText
  }
  
  loading.value = true
  try {
    const sel = apiTimeSlots.value.find(s => s.id === selectedSlot.value) as any
    if (sel) {
      if (sel.__orig?.id) payload.timeSlotId = sel.__orig.id
      if (sel.__orig?.startTime) payload.startTime = sel.__orig.startTime
      else if (sel.__orig?.start) payload.startTime = sel.__orig.start
      if (sel.__orig?.endTime) payload.endTime = sel.__orig.endTime
      else if (sel.__orig?.end) payload.endTime = sel.__orig.end
    }
    

    let resp: any = null
    if (props.editMode && props.appointment && (props.appointment.id || props.appointment.ID || props.appointment._id || props.appointment.appointmentId)) {
      const apId = props.appointment.id || props.appointment.ID || props.appointment._id || props.appointment.appointmentId
      resp = await api.put(`/appointment/update/${apId}`, payload)
      success.value = 'Appointment updated.'
    } else {
      resp = await api.post('/appointment/save', payload)
      success.value = 'Booking confirmed.'
    }

    
  const matched = apiTimeSlots.value.find((s: any) => s.id === selectedSlot.value) as any
  const slotLabel = matched?.label || ''
    const slotDate = sel?.dateIso || selectedDate.value || ''
    const displayDate = slotDate ? (new Date(slotDate).toLocaleDateString()) : ''
    const timeDisplay = slotLabel ? (displayDate ? `${displayDate} ${slotLabel}` : slotLabel) : displayDate

    const confirmation = {
      branchName: (props.branch as any)?.branchName || '',
      branchAddress: (props.branch as any)?.address || (props.branch as any)?.branchAddress || '',
      branchPhone: (props.branch as any)?.phoneNumber || (props.branch as any)?.phone || '',
      branchEmail: (props.branch as any)?.email || '',
  serviceName: selectedService.value ? (selectedService.value.name || '') : '',
      time: timeDisplay,
      reason: reasonText,
      raw: resp?.data || null 
    }

  emit('booked', confirmation)
  } catch (e: any) {
    let msg = 'Booking failed'
    try {
      const resp = e?.response?.data
      if (resp) {
        if (typeof resp === 'string') msg = resp
        else if (typeof resp === 'object') {
          if (resp.message) msg = resp.message
          else if (resp.error) msg = resp.error
          else if (resp.errors) msg = JSON.stringify(resp.errors)
          else msg = JSON.stringify(resp)
        }
      } else if (e?.message) {
        msg = e.message
      }
    } catch (xx) {
      msg = e?.message || 'Booking failed'
    }
    error.value = msg
  } finally { loading.value = false }
}
</script>

<style scoped>

.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(15,23,42,0.55);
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
  font-family: system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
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
}

.input.full {
  width: 100%;
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid #e6edf8;
  background: #fbfdff;
  font-size: 14px;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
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
