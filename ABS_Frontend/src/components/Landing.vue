<template>
  <div class="landing-root">
    <header class="landing-header">
      <div class="logo-wrap">
        <img src="/src/assets/images/Icon.png" alt="logo" class="logo-img" />
        <h1 class="brand">ABS Client Portal</h1>
      </div>
      <div v-if="user" class="profile-area">
        <div class="profile-info">
          <div class="profile-initial" title="My Profile" @click="goProfile">
            {{ displayName ? displayName.charAt(0).toUpperCase() : 'U' }}
          </div>
          <div class="profile-name" @click="goProfile">
            <font-awesome-icon icon="user" style="margin-right: 5px; opacity: 0.7" />{{
              displayName
            }}
          </div>
        </div>
      </div>
      <div v-else class="profile-area"></div>
    </header>

    <section class="hero">
      <div class="hero-content">
        <h2 class="hero-title">Find and book appointments at nearby branches</h2>
        <p class="hero-sub">
          Search branches, view details and available slots, then book a convenient time.
        </p>
        <div class="search-row">
          <input
            v-model="query"
            placeholder="Search by suburb or branch name"
            class="search-input"
          />
          <button class="btn primary search-btn" title="Search">
            <font-awesome-icon icon="magnifying-glass" />
          </button>
        </div>
        <div style="margin-top: 12px">
          <button class="btn primary" @click="navigateToAppointments()">
            <font-awesome-icon icon="calendar-days" style="margin-right: 7px" />View my appointments
          </button>
        </div>
      </div>
      <div class="hero-visual"></div>
    </section>

    <section id="features" class="features">
      <h3 class="section-title">All branches</h3>
      <div class="branch-grid">
        <div v-for="branch in pagedBranches" :key="branch.branchId" class="branch-card">
          <div class="branch-left">
            <h4 class="branch-name">{{ branch.branchName }}</h4>
            <div class="muted">
              <font-awesome-icon icon="location-dot" class="card-icon" />{{ branch.address }}
            </div>
            <div class="muted" style="margin-top: 8px">
              <font-awesome-icon icon="phone" class="card-icon" />{{
                branch.phoneNumber
              }}&nbsp;&nbsp;<font-awesome-icon
                icon="envelope"
                class="card-icon"
                style="margin-left: 4px"
              />{{ branch.email }}
            </div>
          </div>
          <div class="branch-right">
            <div class="slots">
              Next available: <strong>{{ branch.nextAvailable }}</strong>
            </div>
            <div class="card-actions">
              <button class="btn secondary" @click="viewBranch(branch)">View</button>
              <button class="btn primary" @click="bookBranch(branch)">Book</button>
            </div>
          </div>
        </div>
      </div>
      <div v-if="isLoading" style="margin-top: 12px">Loading branches…</div>
      <div v-else-if="isError" style="margin-top: 12px; color: #b00020">
        Failed to load branches.
      </div>
      <div v-else-if="filteredBranches.length === 0" style="margin-top: 12px">
        No matching branches found.
      </div>

      <div v-if="totalPages > 1" class="pagination">
        <button
          class="page-btn"
          :disabled="currentPage === 0"
          title="Previous"
          @click="currentPage--"
        >
          <font-awesome-icon icon="chevron-left" />
        </button>
        <span class="page-info">{{ currentPage + 1 }} / {{ totalPages }}</span>
        <button
          class="page-btn"
          :disabled="currentPage >= totalPages - 1"
          title="Next"
          @click="currentPage++"
        >
          <font-awesome-icon icon="chevron-right" />
        </button>
      </div>
    </section>

    <footer class="site-footer">
      <div>© 2025 ABS. All rights reserved.</div>
    </footer>
    <div v-if="confirmation" class="confirm-backdrop" @click.self="confirmation = null">
      <div class="confirm-card">
        <h4>Booking Confirmed</h4>
        <p><strong>Branch:</strong> {{ confirmation.branchName }}</p>
        <p v-if="confirmation.branchAddress">
          <strong>Address:</strong> {{ confirmation.branchAddress }}
        </p>
        <p v-if="confirmation.time"><strong>When:</strong> {{ confirmation.time }}</p>
        <p v-if="confirmation.serviceName">
          <strong>Service:</strong> {{ confirmation.serviceName }}
        </p>
        <p v-if="confirmation.reason"><strong>Notes:</strong> {{ confirmation.reason }}</p>
        <div style="margin-top: 12px; text-align: right">
          <button class="btn secondary" @click="confirmation = null">Close</button>
        </div>
      </div>
    </div>
    <BranchView
      v-if="showModal"
      :branch="selectedBranch"
      @close="showModal = false"
      @book="bookBranch"
    />
    <BookAppointment
      v-if="showBookModal"
      :branch="bookSelected"
      @close="showBookModal = false"
      @booked="handleBooked"
    />
    <ViewMyAppointments v-if="showAppointments" @close="showAppointments = false" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import { useRouter } from 'vue-router';
import BranchView from './BranchView.vue';
import BookAppointment from './BookAppointment.vue';
import ViewMyAppointments from './ViewMyAppointments.vue';
import { useBranches } from '../composables/useBranches';
import type { Branch } from '../api/branches';
import auth from '../services/auth';

const router = useRouter();
const query = ref('');

const user = ref(auth.getUser());

const displayName = computed(() => {
  if (!user.value) return '';
  return `${user.value.firstName} ${user.value.lastName ?? 'User'}`;
});

const { data: branches, isLoading, isError } = useBranches();

const filteredBranches = computed(() => {
  const q = query.value.trim().toLowerCase();
  if (!q) return branches.value ?? [];
  return (branches.value ?? []).filter((branch) =>
    `${branch.branchName} ${branch.email} ${branch.address}`.toLowerCase().includes(q)
  );
});

const PAGE_SIZE = 6;
const currentPage = ref(0);

watch(query, () => {
  currentPage.value = 0;
});

const totalPages = computed(() => Math.ceil(filteredBranches.value.length / PAGE_SIZE));

const pagedBranches = computed(() => {
  const start = currentPage.value * PAGE_SIZE;
  return filteredBranches.value.slice(start, start + PAGE_SIZE);
});

const selectedBranch = ref<Branch | null>(null);
const showModal = ref(false);
const showBookModal = ref(false);
const bookSelected = ref<Branch | null>(null);
const showAppointments = ref(false);
const confirmation = ref<any | null>(null);

function viewBranch(branch: Branch) {
  selectedBranch.value = branch;
  showModal.value = true;
}

function bookBranch(branch: Branch) {
  showModal.value = false;
  bookSelected.value = branch;
  showBookModal.value = true;
}

function handleBooked(p: any) {
  showBookModal.value = false;
  confirmation.value =
    p?.branchName || p?.time
      ? p
      : { branchName: p?.branchId ?? '', time: p?.timeSlotId ?? '', reason: p?.reason ?? '' };
}

function goProfile() {
  router.push('/profile');
}
function navigateToAppointments() {
  router.push('/appointments');
}
</script>

<style scoped>
:root {
  --capitec-blue: #0066cc;
  --capitec-blue-soft: #e8f1fb;
  --text: #0f172a;
  --muted: #64748b;
  --border: #e5e9f2;
  --bg: #f6f8fc;
  --card: #ffffff;
  --shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.landing-root {
  min-height: 100vh;
  background: var(--bg);
  font-family:
    Inter,
    system-ui,
    -apple-system,
    Segoe UI,
    Roboto;
  color: var(--text);
}

.landing-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 32px;
  background: #fff;
  border-bottom: 1px solid var(--border);
}

.logo-wrap {
  display: flex;
  align-items: center;
  gap: 14px;
}

.logo-img {
  width: 48px;
}

.brand {
  font-size: 18px;
  font-weight: 700;
  margin: 0;
  color: var(--capitec-blue);
}

.profile-initial {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--capitec-blue);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(0, 102, 204, 0.3);
}

.profile-info {
  display: flex;
  align-items: center;
  gap: 10px;
}
.profile-name {
  font-weight: 600;
  color: var(--text);
  cursor: pointer;
}

.hero {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 32px;
  padding: 56px 40px;
  max-width: 1200px;
  margin: 0 auto;
}

.hero-content {
  background: #fff;
  padding: 36px;
  border-radius: 20px;
  box-shadow: var(--shadow);
}

.hero-title {
  font-size: 30px;
  font-weight: 800;
  margin: 0 0 12px;
}

.hero-sub {
  font-size: 15px;
  color: var(--muted);
  margin-bottom: 22px;
  line-height: 1.6;
}

.search-row {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
}

.search-input {
  flex: 1;
  padding: 12px 14px;
  border-radius: 10px;
  border: 1px solid var(--border);
  background: #f9fbff;
}

.search-input:focus {
  outline: none;
  border-color: var(--capitec-blue);
  box-shadow: 0 0 0 3px rgba(0, 102, 204, 0.12);
}

.hero-visual {
  border-radius: 20px;
  background: linear-gradient(135deg, var(--capitec-blue), #004fa3);
  box-shadow: 0 20px 40px rgba(0, 102, 204, 0.35);
}

.btn {
  padding: 12px 18px;
  border-radius: 10px;
  font-weight: 600;
  cursor: pointer;
}

.btn.primary {
  background: var(--capitec-blue);
  color: #fff;
  border: none;
}

.search-btn {
  padding: 12px 16px;
  min-width: 44px;
}

.card-icon {
  margin-right: 5px;
  color: var(--capitec-blue);
  opacity: 0.8;
  font-size: 11px;
}

.btn.secondary {
  background: #fff;
  border: 1px solid var(--border);
  color: var(--text);
}

.features {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px;
}

.section-title {
  font-size: 22px;
  font-weight: 800;
  margin-bottom: 20px;
  color: var(--capitec-blue);
}

.branch-grid {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.branch-card {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 20px;
  background: var(--card);
  padding: 20px 22px;
  border-radius: 16px;
  border: 1px solid var(--border);
  box-shadow: var(--shadow);
  transition:
    transform 0.12s ease,
    box-shadow 0.12s ease;
}

.branch-card:hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.08);
}

.branch-name {
  margin: 0 0 6px;
  font-size: 16px;
  font-weight: 700;
}

.muted {
  font-size: 13px;
  color: var(--muted);
}

.branch-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: space-between;
}

.slots {
  font-size: 13px;
  color: var(--muted);
}

.card-actions {
  display: flex;
  gap: 10px;
}

.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14px;
  margin-top: 28px;
}

.page-btn {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  border: 1px solid var(--border);
  background: #fff;
  color: var(--text);
  font-size: 14px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition:
    background 0.12s ease,
    border-color 0.12s ease,
    color 0.12s ease;
}

.page-btn:hover:not(:disabled) {
  background: var(--capitec-blue-soft);
  border-color: var(--capitec-blue);
  color: var(--capitec-blue);
}

.page-btn:disabled {
  opacity: 0.35;
  cursor: default;
}

.page-info {
  font-size: 14px;
  font-weight: 600;
  color: var(--muted);
  min-width: 52px;
  text-align: center;
}

.site-footer {
  margin-top: 60px;
  padding: 24px;
  text-align: center;
  font-size: 13px;
  color: var(--muted);
  border-top: 1px solid var(--border);
  background: #fff;
}

.confirm-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 120;
}
.confirm-card {
  background: #fff;
  padding: 18px;
  border-radius: 12px;
  max-width: 420px;
  width: 90%;
  box-shadow: 0 14px 36px rgba(2, 6, 23, 0.12);
}

@media (max-width: 900px) {
  .hero {
    grid-template-columns: 1fr;
    padding: 32px 20px;
  }
  .profile-name {
    display: none;
  }

  .features {
    padding: 28px 20px;
  }

  .branch-card {
    grid-template-columns: 1fr;
  }

  .branch-right {
    align-items: flex-start;
  }
}
</style>
