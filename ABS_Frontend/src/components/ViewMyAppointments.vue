<template>
  <div class="appointments-root">
    <header class="appointments-header">
      <div style="display:flex;align-items:center;gap:12px">
        <img src="/src/assets/images/Icon.png" alt="appointments" class="header-icon" />
        <h2>My Appointments</h2>
      </div>
      <button class="btn secondary" @click="goBack">Back</button>
    </header>

    <div class="appointments-body">
      <p v-if="!userId" class="muted">You must be signed in to view your appointments.</p>
      <div v-if="loading">Loading...</div>
      <div v-if="error" class="text-red">{{ error }}</div>

      <div v-if="enriched.length" class="appt-grid">
        <div v-for="a in enriched" :key="a.id || a._id || a.appointmentId" class="appt-card card">
          <div class="appt-kv">
            <!-- Appointment ID intentionally hidden from UI -->
            <div class="k">Service</div>
            <div class="v">{{ a.serviceDisplay }}</div>
            <div class="k">Branch</div>
            <div class="v">{{ a.branchDisplay }} <div class="muted" style="margin-top:4px">{{ a.branchAddress || a.address || '' }} {{ a.branchPhone ? '• ' + a.branchPhone : '' }}</div></div>
            <div class="k">Time</div>
            <div class="v">{{ a.timeDisplay }}</div>
            <div class="k">Reason</div>
            <div class="v">{{ a.reason || '—' }}</div>
            <div class="k">Created</div>
            <div class="v muted">{{ fmtDate(a.createdAt || a.created || a.created_at) }}</div>
          </div>
        </div>
      </div>

      <div v-else-if="!loading">No appointments found.</div>
    </div>
    
    <div class="appointments-footer" style="max-width:720px;margin:18px auto 40px;padding:12px;border-top:1px solid #eee">
      <h3>How to cancel a timeslot</h3>
      <p>
        If you need to cancel a booked timeslot, please do so at least one hour before the scheduled start time.
        To cancel, send an email to <strong>ABS@Capitecbank.co.za</strong> with the branch name, date and time of the timeslot you wish to cancel and any booking reference you have.
        Cancellations requested less than one hour before the start time may not be accepted.
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import api from '../services/api'

const appointments = ref<Array<any>>([])
const enriched = ref<Array<any>>([])
const serviceMap = ref<Record<string,string>>({})
const branchMap = ref<Record<string,string>>({})
const timeslotMap = ref<Record<string,string>>({})
const loading = ref(false)
const error = ref('')
let userId = ''

function resolveUserId(storedUser: any) {
  return storedUser?.UUID || storedUser?.userId || storedUser?.id || storedUser?._id || storedUser?.uuid || ''
}

function timeLabel(a: any) {
  if (a.startTime && a.endTime) {
    try {
      const s = new Date(a.startTime)
      const e = new Date(a.endTime)
      return `${s.toLocaleDateString()} ${s.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })} - ${e.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`
    } catch { }
  }
  return a.time || a.slot || a.timeSlotId || '—'
}

async function loadAppointments() {
  try {
    const raw = localStorage.getItem('user')
    const storedUser = raw ? JSON.parse(raw) : null
    userId = resolveUserId(storedUser)
    if (!userId) return
    loading.value = true
    // backend: GET /appointment/user/{userId} — returns either a single appointment object or an array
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

    // prefer to display newest appointments first
    const getCreated = (a: any) => a?.createdAt || a?.created || a?.created_at || a?.timestamp || a?.date || null
    let ordered = items.slice()
    if (ordered.length && ordered.every(it => !!getCreated(it))) {
      ordered.sort((x: any, y: any) => {
        const dx = new Date(getCreated(x)).getTime() || 0
        const dy = new Date(getCreated(y)).getTime() || 0
        return dy - dx
      })
    } else {
      // fall back to reversing the array so last-entered appears first
      ordered = ordered.reverse()
    }

    appointments.value = ordered
    // load lookup maps (services, branches, timeslots) to show names instead of ids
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
  // if maps already present, skip
  if (Object.keys(serviceMap.value).length && Object.keys(branchMap.value).length && Object.keys(timeslotMap.value).length) return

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
    }
    serviceMap.value = sMap
    branchMap.value = bMap

    // load timeslots for branches present in the appointments so we can map timeslotId -> label
    const branchIds = new Set<string>()
    for (const a of items) {
      const bid = a.branchId || a.branch || null
      if (bid) branchIds.add(bid)
    }
    await loadTimeslotsForBranches(Array.from(branchIds))
  } catch (e) {
    // ignore lookup failures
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
      // ignore per-branch failures
    }
  }
  timeslotMap.value = map
}

function buildEnriched(items: any[]) {
  enriched.value = items.map((a: any) => {
    const sid = a.serviceId || a.service || null
    const bid = a.branchId || a.branch || null
    const tsid = a.timeSlotId || a.timeSlot || a.slot || null
    const serviceName = a.serviceName || (sid ? serviceMap.value[sid] : null) || sid || '—'
    const branchName = a.branchName || (bid ? branchMap.value[bid] : null) || bid || '—'
    const timeFromMap = tsid ? (timeslotMap.value[tsid] || null) : null
    const time = timeFromMap || timeLabel(a)
    return { ...a, serviceDisplay: serviceName, branchDisplay: branchName, timeDisplay: time }
  })
}

function fmtDate(v: any) {
  if (!v) return '—'
  try {
    const d = new Date(v)
    if (isNaN(d.getTime())) return String(v)
    return d.toLocaleString()
  } catch {
    return String(v)
  }
}
</script>

<style scoped>
.appointments-root{padding:20px;max-width:920px;margin:20px auto}
.appointments-header{display:flex;align-items:center;justify-content:space-between}
.appt-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(260px,1fr));gap:12px;margin-top:12px}
.appt-card{padding:12px;border-radius:8px;border:1px solid #eee;background:#fff}
.appt-row{display:flex;justify-content:space-between;align-items:center;gap:8px}
.appt-title{font-weight:600}
.appt-branch{color:#666;font-size:0.9rem}
.appt-time{margin-top:8px;color:#333}
.appt-reason{margin-top:8px;color:#444;font-size:0.95rem}
.header-icon{height:40px;border-radius:8px;object-fit:cover}
.appt-kv{display:grid;grid-template-columns:120px 1fr;gap:6px 12px;align-items:start}
.appt-kv .k{color:#666;font-size:0.9rem}
.appt-kv .v{font-size:0.95rem}
.text-red{color:#b00020}
.muted{color:#666}
.btn.secondary{border:1px solid #ddd;padding:8px 12px;border-radius:8px}
</style>
