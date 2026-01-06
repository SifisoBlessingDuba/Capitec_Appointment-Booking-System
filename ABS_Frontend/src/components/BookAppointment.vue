<template>
  <div class="modal-backdrop" @click.self="close">
    <div class="modal">
      <header class="modal-header">
        <h3>Book appointment — {{ branch?.branchName }} (470010)</h3>
        <button class="close" @click="close">×</button>
      </header>

      <div class="modal-body">
        <p v-if="branch"><strong>Address:</strong> {{ branch.address }} </p>
        <p><strong>Phone:</strong> {{ branch?.phoneNumber || '—' }} • <strong>Email:</strong> {{ branch?.email || '—' }}</p>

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
            <select v-model="selectedDate" class="input full">
              <option value="">All dates</option>
              <option v-for="d in dateList" :key="d" :value="d">{{ d }}</option>
            </select>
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
        <button class="btn primary" @click="submit" :disabled="loading">{{ loading ? 'Booking...' : 'Book' }}</button>
      </footer>
    </div>
  </div>
</template>
<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import api from '../services/api'

interface Branch { branchId?: string; branchName?: string; address?: string; phoneNumber?: string; email?: string }

const props = defineProps<{ branch: Branch | null }>()
const emit = defineEmits<{
  (e: 'close'): void
  (e: 'booked', payload: { userId: string; branchId: string; serviceId: string; timeSlotId: string; reason?: string }): void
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
  return b?.branchId || b?.id || b?._id || b?.uuid || ''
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
    // ignore
  }
}

async function loadTimeSlots(branchID?: string) {
  if (!branchID) return
  try {
    // use the 'available' endpoint
    const res = await api.get(`/timeslot/branch/${branchID}/available`)
    // support multiple possible response shapes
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
    // keep only available slots and format label from startTime/endTime where present
    apiTimeSlots.value = items
      .filter((it: any) => it && (it.available === true))
      .map((it: any, idx: number) => {
        // preserve the original id if present, otherwise synthesize a stable id
        const origId = it.id ?? null
        // prefer slot id, then startTime-based synthetic id
        const generatedId = origId || (it.slot ? String(it.slot) : (it.startTime ? `${branchID}::${it.startTime}` : `ts_${idx}`))
        let label = ''
        let dateIso: string | undefined
        if (it.startTime && it.endTime) {
          const s = new Date(it.startTime)
          const e = new Date(it.endTime)
          dateIso = s.toISOString().slice(0, 10)
          const date = s.toLocaleDateString()
          const st = s.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
          const et = e.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
          label = `${date} ${st} - ${et}`
        } else if (it.startTime) {
          const s = new Date(it.startTime)
          dateIso = s.toISOString().slice(0, 10)
          label = `${s.toLocaleDateString()} ${s.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`
        } else {
          label = it.slot || it.time || String(it)
        }
        return { id: generatedId, label, available: true, dateIso, __orig: it, __origId: origId }
      })
    if (!selectedSlot.value && apiTimeSlots.value.length) selectedSlot.value = apiTimeSlots.value[0]?.id || ''
    // if date selector empty and we have dateIso values, preselect the first date
    if (!selectedDate.value && apiTimeSlots.value.length) {
      const firstDate = apiTimeSlots.value.find((t: any) => t.dateIso)?.dateIso
      if (firstDate) selectedDate.value = firstDate
    }
    console.debug('Loaded timeslots', apiTimeSlots.value.slice(0,10))
  } catch (e) {
    // ignore
  }
}

onMounted(() => {
  loadServices()
})

watch(() => props.branch, (b) => {
  if (b && (b as any).branchId) loadTimeSlots((b as any).branchId)
  else {
    apiTimeSlots.value = []
    selectedSlot.value = ''
  }
}, { immediate: true })

const dateList = computed(() => {
  const set = new Set<string>()
  for (const s of apiTimeSlots.value) if (s.dateIso) set.add(s.dateIso)
  return Array.from(set).sort()
})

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
  // get userId from localStorage (handle nested shapes and multiple id fields)
  let storedUser: any = null
  try { storedUser = JSON.parse(localStorage.getItem('user') || 'null') } catch { storedUser = null }
  const activeUser = (storedUser && (storedUser.user || storedUser)) || null
  const userId = activeUser?.UUID || activeUser?.uuid || activeUser?.userId || activeUser?.id || activeUser?._id || ''
  if (!userId) { error.value = 'You must be signed in to book'; return }

  // ensure branchId is present
  if (!branchId.value) { error.value = 'Invalid branch selected'; console.debug('Booking aborted — missing branch id', { branchProp: props.branch }); return }

  // helpful debug info when IDs are unexpectedly empty
  console.debug('Booking debug', { branchProp: props.branch, resolvedBranchId: branchId.value, activeUser })

  // default reason to 'Consultation' when not provided
  const reasonText = description.value && description.value.trim() ? description.value.trim() : 'Consultation'

  const payload: any = {
    userId: userId,
    branchId: branchId.value,
    serviceId: service.value,
    // timeSlotId will only be sent when the server provided an id for the slot;
    // when the server responded with id=null we must omit or send null so backend can use start/end timestamps.
  // explicitly submit null so backend ignores synthetic ids and uses timestamps
  timeSlotId: null,
    reason: reasonText
  }
  // debug payload for developer diagnostics
  console.debug('Booking payload', payload)
  console.log(payload)
  loading.value = true
  console.log(payload)
  try {
    // attach startTime/endTime when available from the selected timeslot's original object
    const sel = apiTimeSlots.value.find(s => s.id === selectedSlot.value) as any
    if (sel) {
      // prefer server-provided timeslot id when available
      if (sel.__orig?.id) payload.timeSlotId = sel.__orig.id
      if (sel.__orig?.startTime) payload.startTime = sel.__orig.startTime
      else if (sel.__orig?.start) payload.startTime = sel.__orig.start
      if (sel.__orig?.endTime) payload.endTime = sel.__orig.endTime
      else if (sel.__orig?.end) payload.endTime = sel.__orig.end
    }
    console.log(payload)

    const resp = await api.post('/appointment/save', payload)
    success.value = 'Booking confirmed.'
    // emit the authoritative server object so callers get the created appointment
    emit('booked', resp?.data || payload)
  } catch (e: any) {
    // extract a helpful message from server response, handling multiple shapes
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
      // fall back
      msg = e?.message || 'Booking failed'
    }
    console.debug('Booking error', e)
    error.value = msg
  } finally { loading.value = false }
}
</script>

<style scoped>
.modal-backdrop{position:fixed;inset:0;background:rgba(0,0,0,0.35);display:flex;align-items:center;justify-content:center;z-index:50}
.modal{background:#fff;padding:18px;border-radius:12px;max-width:520px;width:100%}
.modal-header{display:flex;align-items:center;justify-content:space-between}
.modal-body{margin-top:12px}
.modal-footer{display:flex;justify-content:flex-end;gap:8px;margin-top:12px}
.close{background:transparent;border:none;font-size:20px;cursor:pointer}
.hours-list{list-style:none;padding:0;margin:8px 0;text-align:center}
.hours-list li{margin:4px 0}
.booking-details{display:flex;flex-direction:column;gap:10px}
.booking-details .field{display:flex;flex-direction:column}
.input.full{width:100%;box-sizing:border-box;padding:8px;border:1px solid #ddd;border-radius:6px}
.label{margin-bottom:6px;font-weight:600}
</style>
