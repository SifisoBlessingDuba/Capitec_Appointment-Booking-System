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
      <button class="btn secondary" @click="goBack">Back</button>
    </header>

    
    <section class="appointments-card">
      <p v-if="!userId" class="muted">You must be signed in to view your appointments.</p>
      <div v-if="loading">Loading appointments…</div>
      <div v-if="error" class="text-red">{{ error }}</div>
      <div v-if="successMsg" class="text-green">{{ successMsg }}</div>

      
        <div v-if="enriched.length">
        <div class="tabs">
          <button :class="['tab', activeTab === 'active' ? 'active' : '']" @click="activeTab = 'active'">Active ({{ activeAppointments.length }})</button>
          <button :class="['tab', activeTab === 'archived' ? 'active' : '']" @click="activeTab = 'archived'">Archived ({{ archivedAppointments.length }})</button>
        </div>

        <div class="appointments-list">
          <div
            v-for="a in (activeTab === 'active' ? activeAppointments : archivedAppointments)"
            :key="a.id || a._id || a.appointmentId"
            class="appointment-row"
          >
          
          <div class="col service">
            <div class="value strong">{{ a.serviceDisplay }}</div>
            <div class="muted small">{{ a.branchDisplay }}</div>
            <div v-if="a.branchAddress" class="muted small">{{ a.branchAddress }}</div>
            <div v-if="a.branchPhone" class="muted small">Phone: {{ a.branchPhone }}</div>
            <div v-if="a.branchEmail" class="muted small">Email: {{ a.branchEmail }}</div>
          </div>

          
          <div class="col time">
            <div class="value">{{ a.timeDisplay }}</div>
          </div>

          
          <div class="col reason">
            <div class="value">{{ a.reason || '—' }}</div>
          </div>

          
          <div class="col actions">
            <button v-if="activeTab === 'active'" class="icon-btn" @click="openEdit(a)">
              <font-awesome-icon icon="pen" />
            </button>
            <button
              class="icon-btn danger"
              @click="confirmDelete(a)"
              :disabled="deletingId === getAppointmentId(a)"
            >
              <font-awesome-icon icon="trash" />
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
        Please cancel at least one hour before the scheduled time.
        Email <strong>ABS@Capitecbank.co.za</strong> with the branch name, date and time.
      </p>
    </footer>

    
    <BookAppointment
      v-if="showEditModal"
      :branch="branchForEdit"
      :editMode="true"
      :appointment="editAppointment"
      @close="showEditModal = false"
      @booked="onEdited"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import api from '../services/api'

const appointments = ref<Array<any>>([])
const enriched = ref<Array<any>>([])
const serviceMap = ref<Record<string,string>>({})
const branchMap = ref<Record<string,string>>({})
const branchInfoMap = ref<Record<string,{address?:string,phone?:string,email?:string}>>({})
const timeslotMap = ref<Record<string,string>>({})
const loading = ref(false)
const error = ref('')
const deletingId = ref<string | null>(null)
let userId = ''

import BookAppointment from './BookAppointment.vue'
const showEditModal = ref(false)
const editAppointment = ref<any | null>(null)
const successMsg = ref<string | null>(null)

const activeTab = ref<'active' | 'archived'>('active')

function parseStart(a: any) {
  const cand = a.startTime || a.timeSlotStart || a.start || a.timeSlot?.startTime || a.timeSlotStartTime || a.time_slot_start || null
  if (!cand) return null
  try { const d = new Date(cand); if (isNaN(d.getTime())) return null; return d } catch { return null }
}

const activeAppointments = computed(() => {
  const startOfToday = new Date(); startOfToday.setHours(0,0,0,0)
  return enriched.value.filter((a: any) => {
    const d = parseStart(a)
    if (!d) return true 
    return d.getTime() >= startOfToday.getTime()
  })
})

const archivedAppointments = computed(() => {
  const startOfToday = new Date(); startOfToday.setHours(0,0,0,0)
  return enriched.value.filter((a: any) => {
    const d = parseStart(a)
    if (!d) return false
    return d.getTime() < startOfToday.getTime()
  })
})

function openEdit(a: any) {
  
  const id = getAppointmentId(a)
  let orig = null
  if (id) orig = appointments.value.find((ap: any) => (ap.id || ap._id || ap.appointmentId) === id)
  if (orig) {
    
    const bid = orig.branchId || orig.branch || a.branchId || a.branch || null
    const merged = {
      ...orig,
      branchName: orig.branchName || orig.branchDisplay || (bid ? branchMap.value[bid] : null) || a.branchDisplay || bid || '',
      branchAddress: orig.branchAddress || orig.address || (bid ? branchInfoMap.value[bid]?.address : '') || a.branchAddress || '',
      branchPhone: orig.branchPhone || orig.phone || (bid ? branchInfoMap.value[bid]?.phone : '') || a.branchPhone || '',
      branchEmail: orig.branchEmail || orig.email || (bid ? branchInfoMap.value[bid]?.email : '') || a.branchEmail || ''
    }
    editAppointment.value = merged
  } else {
    
    editAppointment.value = a
  }
  showEditModal.value = true
}

function getAppointmentId(a: any) {
  return a?.id || a?._id || a?.appointmentId || a?._id || null
}

const branchForEdit = computed(() => {
  const a = editAppointment.value
  if (!a) return null
  const bid = a.branchId || a.branch || null
  const bname = a.branchName || a.branchDisplay || bid || ''
  return { branchId: bid, branchName: bname, address: a.branchAddress || a.address || '', phoneNumber: a.branchPhone || a.phone || '', email: a.branchEmail || a.email || '' }
})

async function onEdited() {
  showEditModal.value = false
  
  await loadAppointments()
  successMsg.value = 'Appointment updated.'
  setTimeout(() => { successMsg.value = null }, 3000)
}

function resolveUserId(storedUser: any) {
  return storedUser?.UUID || storedUser?.userId || storedUser?.id || storedUser?._id || storedUser?.uuid || ''
}

function timeLabel(a: any) {
  
  const tryPair = (sRaw: any, eRaw: any) => {
    if (!sRaw || !eRaw) return null
    try {
      const s = new Date(sRaw)
      const e = new Date(eRaw)
      if (isNaN(s.getTime()) || isNaN(e.getTime())) return null
      return `${s.toLocaleDateString()} ${s.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })} - ${e.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`
    } catch { return null }
  }

  
  const direct = tryPair(a.startTime || a.start || a.timeSlotStart, a.endTime || a.end || a.timeSlotEnd)
  if (direct) return direct

  
  if (a.timeSlot && (a.timeSlot.startTime || a.timeSlot.start)) {
    const nested = tryPair(a.timeSlot.startTime || a.timeSlot.start, a.timeSlot.endTime || a.timeSlot.end)
    if (nested) return nested
  }

  
  const alt = tryPair(a.timeSlotStart || a.timeSlot_start || a.start_time, a.timeSlotEnd || a.timeSlot_end || a.end_time)
  if (alt) return alt

  
  return a.time || a.slot || a.timeSlotId || a.timeSlot || a.timeSlot?.slot || '—'
}

async function loadAppointments() {
  try {
    const raw = localStorage.getItem('user')
    const storedUser = raw ? JSON.parse(raw) : null
    userId = resolveUserId(storedUser)
    if (!userId) return
    loading.value = true
    
    const res = await api.get(`/appointment/user/${userId}`)
    console.debug('appointments response', res && res.data)
    let items: any[] = []
    const d = res?.data
    if (!d) items = []
    else if (Array.isArray(d)) items = d
    else if (typeof d === 'object') {
      if (Array.isArray(d.appointments)) items = d.appointments
      else items = [d]
    }

    
    const getCreated = (a: any) => a?.createdAt || a?.created || a?.created_at || a?.timestamp || a?.date || null
    let ordered = items.slice()
    if (ordered.length && ordered.every(it => !!getCreated(it))) {
      ordered.sort((x: any, y: any) => {
        const dx = new Date(getCreated(x)).getTime() || 0
        const dy = new Date(getCreated(y)).getTime() || 0
        return dy - dx
      })
    } else {
      
      ordered = ordered.reverse()
    }

    appointments.value = ordered
    
    await loadLookupsIfNeeded(ordered)
    buildEnriched(ordered)
  } catch (e: any) {
    console.error('Failed loading appointments', e)
    error.value = e?.response?.data?.message || 'Failed to load appointments'
  } finally {
    loading.value = false
  }
}

function goBack() {
  window.history.back()
}

onMounted(() => {
  loadAppointments()
})

async function loadLookupsIfNeeded(items: any[]) {
  
  const branchIds = new Set<string>()
  for (const a of items) {
    const bid = a.branchId || a.branch || null
    if (bid) branchIds.add(bid)
  }

  
  const haveServices = Object.keys(serviceMap.value).length > 0
  const haveBranches = Array.from(branchIds).every(id => !!branchMap.value[id]) && Object.keys(branchMap.value).length > 0
  if (haveServices && haveBranches && Object.keys(timeslotMap.value).length) {
    
    await loadTimeslotsForBranches(Array.from(branchIds))
    return
  }

  try {
    const [sRes, bRes] = await Promise.all([
      api.get('/service/find-all').catch(() => ({ data: [] })),
      api.get('/branch/find-all').catch(() => ({ data: [] })),
    ])
    const sItems = Array.isArray(sRes.data) ? sRes.data : (sRes.data?.services || [])
  const bItems = Array.isArray(bRes.data) ? bRes.data : (bRes.data?.branches || [])
    const sMap: Record<string,string> = {}
    for (const s of sItems) {
      const id = s.id || s.serviceId || s.uuid || s.name || s.title
      if (id) sMap[id] = s.name || s.title || String(id)
    }
  const bMap: Record<string,string> = {}
    for (const b of bItems) {
      const id = b.branchId || b.id || b._id || b.uuid
      if (id) bMap[id] = b.branchName || b.name || String(id)
      
      if (id) {
        branchInfoMap.value[id] = {
          address: b.branchAddress || b.address || b.location || '',
          phone: b.phoneNumber || b.phone || b.branchPhone || '',
          email: b.email || b.branchEmail || ''
        }
      }
    }
    serviceMap.value = sMap
    branchMap.value = bMap

  
  await loadTimeslotsForBranches(Array.from(branchIds))
  } catch (e) {
    
  }
}

async function loadTimeslotsForBranches(branchIds: string[]) {
  const map: Record<string,string> = {}
  for (const bid of branchIds) {
    try {
      const res = await api.get(`/timeslot/branch/${bid}`)
      const items = Array.isArray(res.data) ? res.data : (res.data?.timeslots || [])
      for (const it of items) {
        const id = it.id || it.slot || String(it)
        let label = ''
        if (it.startTime && it.endTime) {
          try {
            const s = new Date(it.startTime)
            const e = new Date(it.endTime)
            const date = s.toLocaleDateString()
            const st = s.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
            const et = e.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
            label = `${date} ${st} - ${et}`
          } catch {
            label = it.slot || it.time || String(it)
          }
        } else if (it.startTime) {
          const s = new Date(it.startTime)
          label = `${s.toLocaleDateString()} ${s.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`
        } else {
          label = it.slot || it.time || String(it)
        }
        if (id) map[id] = label
      }
    } catch {
      
    }
  }
  
  timeslotMap.value = { ...(timeslotMap.value || {}), ...map }
}

function buildEnriched(items: any[]) {
  enriched.value = items.map((a: any) => {
    const sid = a.serviceId || a.service || null
    const bid = a.branchId || a.branch || null
    const tsidRaw = a.timeSlotId || a.timeSlot || a.slot || (a.timeSlot && (a.timeSlot.id || a.timeSlot.slot)) || null
    const tsid = tsidRaw != null ? String(tsidRaw) : null
    const serviceName = a.serviceName || (sid ? serviceMap.value[String(sid)] : null) || sid || '—'
    const branchName = a.branchName || (bid ? branchMap.value[String(bid)] : null) || bid || '—'
    const timeFromMap = tsid ? (timeslotMap.value[String(tsid)] || null) : null
    const time = timeFromMap || timeLabel(a)
    const branchAddress = a.branchAddress || a.address || (bid ? branchInfoMap.value[String(bid)]?.address : '') || ''
    const branchPhone = a.branchPhone || a.phone || (bid ? branchInfoMap.value[String(bid)]?.phone : '') || ''
    const branchEmail = a.branchEmail || a.email || (bid ? branchInfoMap.value[String(bid)]?.email : '') || ''
    return { ...a, serviceDisplay: serviceName, branchDisplay: branchName, branchAddress, branchPhone, branchEmail, timeDisplay: time }
  })
}

async function confirmDelete(a: any) {
  const id = getAppointmentId(a)
  if (!id) {
    alert('Unable to determine appointment id')
    return
  }
  const ok = window.confirm('Are you sure you want to delete this appointment?')
  if (!ok) return
  await deleteAppointment(id)
}

async function deleteAppointment(appointmentId: string) {
  try {
    if (!appointmentId) {
      throw new Error('Invalid appointment id')
    }
    deletingId.value = appointmentId
    console.log('Deleting appointment id=', appointmentId)
    const resp = await api.delete(`/appointment/delete-by/${appointmentId}`)
    console.log('Delete response', resp && resp.data)
    
    await loadAppointments()
  } catch (e: any) {
    console.error('Failed to delete appointment', e)
    
    const status = e?.response?.status
    const msg = e?.response?.data?.message || e?.response?.data || e?.message || 'Failed to delete appointment'
    error.value = msg
    console.log('Delete error status', status, 'body', e?.response?.data)
  } finally {
    deletingId.value = null
  }
}
</script>

<style scoped>
:root{
  --card-bg: #ffffff;
  --muted: #6b7280;
  --accent: var(--capitec-blue,#0066cc);
  --surface-shadow: 0 10px 30px rgba(12,18,38,0.06);
  --danger: #c82333;
}

.appointments-root{
  padding:28px 20px;
  max-width:1100px;
  margin:18px auto;
  font-family: Inter, system-ui, -apple-system, 'Segoe UI', Roboto, Arial;
  color:#0f1724;
}

.appointments-header{display:flex;align-items:center;justify-content:space-between;margin-bottom:16px}
.header-left{display:flex;align-items:center;gap:14px}
.header-icon{height:48px;border-radius:12px}
.page-title{margin:0;font-size:22px;font-weight:700}
.page-subtitle{margin:2px 0 0;font-size:13px;color:var(--muted)}

.appointments-card{background:var(--card-bg);border-radius:12px;padding:16px;border:1px solid rgba(15,23,42,0.04);box-shadow:var(--surface-shadow)}

.appointments-list{display:flex;flex-direction:column;margin-top:8px}

.appointment-row{display:grid;grid-template-columns:2.2fr 1.5fr 1.7fr 0.9fr;align-items:center;padding:14px 16px;border-bottom:1px solid rgba(15,23,42,0.03);gap:8px}
.appointment-row:hover{background:linear-gradient(90deg, rgba(2,6,23,0.02), rgba(255,255,255,0));}
.appointment-row:last-child{border-bottom:none}

.col{display:flex;flex-direction:column}
.col.service .strong{font-weight:700}
.col .muted{color:var(--muted);font-size:13px}
.col.time .value{font-weight:600}
.col.reason .value{color:#111827}

.col.actions{display:flex;justify-content:flex-end;gap:8px}
.icon-btn{background:#fff;border:1px solid #eef4ff;padding:8px;border-radius:8px;cursor:pointer;display:inline-flex;align-items:center;justify-content:center}
.icon-btn:hover{box-shadow:0 8px 20px rgba(2,6,23,0.06)}
.icon-btn.danger{background:linear-gradient(180deg, rgba(200,25,51,0.06), #fff);border-color:rgba(200,25,51,0.12)}

.text-red{color:var(--danger)}
.text-green{color:#059669}

.appointments-footer{margin-top:18px;padding:14px 0;color:var(--muted)}

.value{font-size:14px;color:#111827}
.value.strong{font-weight:600}
.small{font-size:12px}
.muted{color:var(--muted)}

.icon-btn{border:1px solid #e5e7eb;background:#ffffff;border-radius:8px;padding:6px 8px}
.icon-btn:hover{background:#f3f4f6}
.icon-btn.danger{color:var(--danger)}

.appointments-footer{max-width:720px;margin:28px auto 40px;padding-top:16px;border-top:1px solid #e5e7eb}
.appointments-footer h3{margin:0 0 6px;font-size:16px}

.text-red{color:#b00020}
.text-green{color:#047857;margin:10px 16px}

.btn.secondary{border:1px solid #d1d5db;padding:8px 14px;border-radius:10px;background:#ffffff;cursor:pointer}

@media (max-width:880px){
  .appointments-root{padding:18px}
  .appointment-row{grid-template-columns:1fr;grid-auto-rows:auto;padding:12px 10px}
  .col.actions{justify-content:flex-start;margin-top:8px}
}

</style>
