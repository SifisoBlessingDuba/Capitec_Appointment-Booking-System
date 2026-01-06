<template>
  <div class="landing-root">
    <header class="landing-header">
      <div class="logo-wrap">
        <img src="/src/assets/images/Icon.png" alt="logo" class="logo-img" />
        <h1 class="brand">ABS Client Portal</h1>
      </div>
      <div class="profile-area" v-if="user">
        <div class="profile-info">
          <div class="profile-initial" @click="goProfile">{{ displayName ? displayName.charAt(0).toUpperCase() : 'U' }}</div>
        </div>
      </div>
      <div class="profile-area" v-else>
        <!-- no profile data available -->
      </div>
    </header>

    <section class="hero">
      <div class="hero-content">
        <h2 class="hero-title">Find and book appointments at nearby branches</h2>
        <p class="hero-sub">Search branches, view details and available slots, then book a convenient time.</p>
        <div class="search-row">
          <input v-model="query" placeholder="Search by suburb or branch name" class="search-input" />
          <button class="btn primary" @click="onSearch">Search</button>
        </div>
        <div style="margin-top:12px">
          <button class="btn primary" @click="navigateToAppointments()">View my appointments</button>
        </div>
      </div>
      <div class="hero-visual">
        <!-- visual removed per request -->
      </div>
    </section>

    <section id="features" class="features">
      <h3 class="section-title">All branches</h3>
      <div class="branch-grid">
  <div v-for="branch in filteredBranches" :key="branch.branchId" class="branch-card">
          <div class="branch-left">
            <h4 class="branch-name">{{ branch.branchName }}</h4>
            <div class="muted">{{ branch.address }}</div>
            <div class="muted" style="margin-top:8px"><strong>Phone:</strong> {{ branch.phoneNumber || '—' }}  • <strong>Email:</strong>  {{ branch.email }}</div>
          </div>
          <div class="branch-right">
            <div class="slots">Next available: <strong>{{ branch.nextAvailable }}</strong></div>
            <div class="card-actions">
              <button class="btn secondary" @click="viewBranch(branch)">View</button>
              <button class="btn primary" @click="bookBranch(branch)">Book</button>
            </div>
          </div>
        </div>
      </div>
      <div v-if="filteredBranches.length === 0" style="margin-top:12px">No matching branches found.</div>
      
    </section>

    <footer class="site-footer">
      <div>© 2025 ABS. All rights reserved.</div>
    </footer>
  <BranchView v-if="showModal" :branch="selectedBranch" @close="showModal = false" @book="bookBranch" />
  <BookAppointment v-if="showBookModal" :branch="bookSelected" @close="showBookModal = false" @booked="handleBooked" />
  <ViewMyAppointments v-if="showAppointments" @close="showAppointments = false" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
// logo moved to profile page
import BranchView from './BranchView.vue'
import BookAppointment from './BookAppointment.vue'
import ViewMyAppointments from './ViewMyAppointments.vue'
import { ref as ref2 } from 'vue'
import api from '../services/api'

interface Branch {
  branchId?: string
  branchName?: string
  address?: string
  email?: string
  phoneNumber?: string
  timeSlots?: Array<{ slot: string; available: boolean }>
  workingHours?: string[]
  nextAvailable?: string
}

const query = ref('')
// read persisted user from localStorage (if available)
const user = ref<any | null>(null)
try {
  const raw = localStorage.getItem('user')
  if (raw) user.value = JSON.parse(raw)
} catch (err) { user.value = null }

const displayName = computed(() => {
  if (!user.value) return ''
  return user.value.name || user.value.firstName || user.value.email || 'User'
})

const branches = ref<Branch[]>([])

// sample fallback data used if API fetch fails
const fallbackBranches: Branch[] = [
]

async function loadBranches() {
  try {
    const res = await api.get('/branch/find-all')
    const items = Array.isArray(res?.data) ? res.data : (res.data?.branches || [])
    branches.value = items
  } catch (err) {
    branches.value = fallbackBranches
    console.debug('Failed loading branches, using fallback', err)
  }
}

onMounted(() => { loadBranches() })

const filteredBranches = computed(() => {
  const q = query.value.trim().toLowerCase()
  if (!q) return branches.value
  return branches.value.filter(b => ((b.branchName || '') + ' ' + (b.email || '') + ' ' + (b.address || '')).toLowerCase().includes(q))
})

function onSearch() {
  // search is reactive — computed will update; keep for analytics hook
}

const selectedBranch = ref2<Branch | null>(null)
const showModal = ref2(false)
const showBookModal = ref2(false)
const bookSelected = ref2<Branch | null>(null)
const showAppointments = ref2(false)

function viewBranch(b: Branch) {
  selectedBranch.value = b
  showModal.value = true
}

function bookBranch(b: Branch) {
  bookSelected.value = b
  showBookModal.value = true
}

function handleBooked(p: { userId: string; branchId: string; serviceId: string; timeSlotId: string; reason?: string }) {
  showBookModal.value = false
  alert(`Booked ${p.branchId} @ ${p.timeSlotId}`)
}

function goProfile() {
  window.location.href = '/profile'
}

function navigateToAppointments() {
  // navigate to route /appointments
  window.location.href = '/appointments'
}

// signOut moved to Profile page

</script>

<style scoped>
.landing-root{font-family:var(--font, Inter, system-ui);color:var(--text);}
.landing-header{display:flex;align-items:center;justify-content:space-between;padding:20px 32px}
.logo-wrap{display:flex;align-items:center;gap:12px}
.logo-img{width:56px;height:auto}
.brand{font-size:18px;margin:0}
.nav{display:flex;gap:16px}
.nav-link{color:var(--muted);text-decoration:none}
.nav-link.cta{color:var(--capitec-blue);font-weight:700}
.hero{display:flex;gap:32px;align-items:center;padding:48px;}
.hero-content{flex:1}
.hero-title{font-size:28px;margin:0 0 12px}
.hero-sub{color:var(--muted);margin:0 0 18px}
.hero-actions{display:flex;gap:12px}
.btn{padding:12px 18px;border-radius:8px;text-decoration:none}
.btn.primary{background:var(--capitec-blue);color:#fff}
.btn.secondary{border:1px solid #ddd;color:var(--text)}
.hero-visual img{width:240px}
.features{background:rgba(0,0,0,0.02);padding:36px}
.section-title{font-size:20px;margin:0 0 18px}
.feature-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(220px,1fr));gap:18px}
.feature{background:#fff;padding:16px;border-radius:10px}
.branch-grid{display:flex;flex-direction:column;gap:12px}
.branch-card{display:flex;justify-content:space-between;align-items:center;background:#fff;padding:14px;border-radius:10px;border:1px solid #eee}
.branch-left{flex:1}
.branch-right{display:flex;flex-direction:column;align-items:flex-end;gap:8px}
.slots{font-size:13px;color:var(--muted)}
.card-actions{display:flex;gap:8px}
.search-row{display:flex;gap:8px;align-items:center;margin-top:12px}
.search-input{flex:1;padding:10px;border-radius:8px;border:1px solid #ddd}
.signup-cta{padding:28px;text-align:center}
.site-footer{padding:20px;text-align:center;color:var(--muted)}
@media (max-width:768px){.hero{flex-direction:column;text-align:center}.hero-visual img{width:180px}}
.profile-initial{width:36px;height:36px;border-radius:50%;background:#0066cc;color:#fff;display:flex;align-items:center;justify-content:center;font-weight:700;cursor:pointer}
</style>
