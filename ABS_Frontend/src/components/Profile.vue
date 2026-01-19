<template>
  <div class="profile-root">
    <header class="profile-header">
      <div style="display:flex;align-items:center;gap:12px">
        <img src="/src/assets/images/Icon.png" alt="logo" class="small-logo" />
        <h2>My Profile</h2>
      </div>
      <div style="display:flex;gap:8px">
        <button class="btn secondary" @click="goBack">Back</button>
      </div>
    </header>

    <div class="profile-body">
      <div v-if="!user" class="empty-state card">You must be signed in to view your profile.</div>
      <div v-else class="profile-grid">
        <aside class="profile-card card">
          <div class="profile-avatar">
            <div class="initial">{{ (user.name || user.firstName || 'U').charAt(0).toUpperCase() }}</div>
          </div>
          <h3 class="profile-name">{{ user.firstName ? (user.firstName + (user.lastName ? ' ' + user.lastName : '')) : (user.name || 'User') }}</h3>
          <div class="profile-meta muted">{{ user.email || '' }}</div>
          <div class="profile-meta muted" style="margin-top:6px">{{ user.phoneNumber || '' }}</div>
          <div style="margin-top:12px">
            <button class="btn primary" @click="startEdit">Edit profile</button>
            <button class="btn danger" style="margin-left:8px" @click="signOut">Sign out</button>
          </div>
        </aside>

        <section class="profile-panel card">
          <h3 style="margin-top:0">Account details</h3>
          <div class="details-grid">
            <div class="detail-key">Date of birth</div>
            <div class="detail-val">
              <div v-if="!editing">{{ user.dateOfBirth || '—' }}</div>
              <div v-else><input v-model="form.dateOfBirth" type="date" class="input" /></div>
            </div>

            <div class="detail-key">Email</div>
            <div class="detail-val">
              <div v-if="!editing">{{ user.email || '—' }}</div>
              <div v-else><input v-model="form.email" type="email" class="input" /></div>
            </div>

            <div class="detail-key">First name</div>
            <div class="detail-val">
              <div v-if="!editing">{{ user.firstName || '—' }}</div>
              <div v-else><input v-model="form.firstName" class="input" /></div>
            </div>

            <div class="detail-key">Last name</div>
            <div class="detail-val">
              <div v-if="!editing">{{ user.lastName || '—' }}</div>
              <div v-else><input v-model="form.lastName" class="input" /></div>
            </div>

            <div class="detail-key">National ID</div>
            <div class="detail-val">
              <div v-if="!editing">{{ user.nationalID || '—' }}</div>
              <div v-else><input v-model="form.nationalID" class="input" /></div>
            </div>

            <div class="detail-key">Phone number</div>
            <div class="detail-val">
              <div v-if="!editing">{{ user.phoneNumber || '—' }}</div>
              <div v-else><input v-model="form.phoneNumber" class="input" /></div>
            </div>
          </div>

          <div style="margin-top:14px;display:flex;justify-content:flex-end;gap:8px">
            <button v-if="!editing" class="btn secondary" @click="startEdit">Edit</button>
            <div v-else style="display:flex;gap:8px">
              <button class="btn primary" @click="save" :disabled="saving">{{ saving ? 'Saving...' : 'Save' }}</button>
              <button class="btn secondary" @click="cancel">Cancel</button>
            </div>
          </div>

          <div v-if="confirming" class="confirm-modal">
            <div class="confirm-box card">
              <h4>Confirm profile update</h4>
              <p>Please enter your password to confirm these changes.</p>
              <input v-model="confirmPassword" type="password" class="input" placeholder="Current password" />
              <p v-if="profileError" class="text-red" style="margin-top:8px">{{ profileError }}</p>
              <div style="margin-top:12px;display:flex;gap:8px;justify-content:flex-end">
                <button class="btn primary" @click="doSave" :disabled="saving">{{ saving ? 'Saving...' : 'Confirm' }}</button>
                <button class="btn secondary" @click="cancelConfirm" :disabled="saving">Cancel</button>
              </div>
            </div>
          </div>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import api from '../services/api'

const user = ref<any | null>(null)
const editing = ref(false)
const form = ref<any>({})
const saving = ref(false)
const confirming = ref(false)
const confirmPassword = ref('')
const profileError = ref('')

onMounted(() => {
  try { const raw = localStorage.getItem('user'); if (raw) user.value = JSON.parse(raw) } catch { user.value = null }
})

function startEdit() {
  editing.value = true
  form.value = {
    dateOfBirth: user.value?.dateOfBirth || '',
    email: user.value?.email || '',
    firstName: user.value?.firstName || '',
    lastName: user.value?.lastName || '',
    nationalID: user.value?.nationalID || '',
    phoneNumber: user.value?.phoneNumber || '',
  }
}

function cancel() {
  editing.value = false
  form.value = {}
}

async function save() {
  profileError.value = ''
  saving.value = true
  confirming.value = true
  saving.value = false
}

function cancelConfirm() {
  confirming.value = false
  confirmPassword.value = ''
}

async function doSave() {
  if (!confirmPassword.value) {
    alert('Please enter your password to confirm')
    return
  }
  saving.value = true
  const resolvedUuid = user.value?.uuid || null
  if (!resolvedUuid) {
    profileError.value = 'User ID (uuid) is required for update.'
    saving.value = false
    return
  }
  const payload: any = {
    uuid: resolvedUuid,
    firstName: form.value.firstName || null,
    lastName: form.value.lastName || null,
    email: form.value.email || null,
    phoneNumber: form.value.phoneNumber || null,
    nationalID: form.value.nationalID || null,
    password: confirmPassword.value || null,
    role: (user.value && user.value.role) || 'USER',
    dateOfBirth: form.value.dateOfBirth || null,
  }
  try {
    const res = await api.put('/user/update', payload)
    const saved = res?.data?.user || res?.data || null
    if (saved) { user.value = saved; 
      try { localStorage.setItem('user', JSON.stringify(saved)) } catch { } }
    else { user.value = {
      ...(user.value || {}), 
      dateOfBirth: form.value.dateOfBirth, 
      email: form.value.email, 
      firstName: form.value.firstName, 
      lastName: form.value.lastName, 
      nationalID: form.value.nationalID, 
      phoneNumber: form.value.phoneNumber 
    }; 
      try { localStorage.setItem('user', JSON.stringify(user.value)) } catch { } }
    editing.value = false; confirming.value = false; confirmPassword.value = ''
  } catch (e: any) {
    let msg = 'Failed to save profile'
    try { const resp = e?.response?.data; if (resp) msg = typeof resp === 'string' ? resp : (resp.message || resp.error || JSON.stringify(resp)) } catch { }
    const status = e?.response?.status
    profileError.value = status ? `Server ${status}: ${msg}` : msg
  } finally { saving.value = false }
}

function goBack() { window.history.back() }

function signOut() {
  try { localStorage.removeItem('token'); localStorage.removeItem('user') } catch (err) {  }
  window.location.href = '/login'
}
</script>

<style scoped>
:root{
  --capitec-blue:#0066cc;
  --capitec-blue-soft:#e8f1fb;
  --card-bg:#ffffff;
  --muted:#6b7280;
  --border:#e5e9f2;
  --surface-shadow:0 8px 24px rgba(15,23,42,0.06);
  --danger:#c82333;
}

/* =========================
   PAGE LAYOUT
========================= */

.profile-root{
  max-width:1200px;
  margin:24px auto;
  padding:24px;
  font-family:Inter,system-ui,-apple-system,Segoe UI,Roboto;
  color:#0f172a;
  background:#f6f8fc;
  border-radius:16px;
}

.profile-header{
  display:flex;
  align-items:center;
  justify-content:space-between;
  padding-bottom:16px;
  margin-bottom:24px;
  border-bottom:1px solid var(--border);
}

.small-logo{width:42px}

/* =========================
   GRID STRUCTURE
========================= */

.profile-grid{
  display:grid;
  grid-template-columns:340px 1fr;
  gap:28px;
  align-items:start;
}

/* =========================
   LEFT PROFILE CARD
========================= */

.profile-card{
  background:linear-gradient(
    180deg,
    var(--capitec-blue) 0%,
    #004fa3 100%
  );
  color:#fff;
  padding:28px;
  border-radius:18px;
  box-shadow:0 12px 28px rgba(0,102,204,0.25);
  text-align:center;
}

.profile-avatar{
  display:flex;
  justify-content:center;
  margin-bottom:12px;
}

.initial{
  width:96px;
  height:96px;
  border-radius:50%;
  background:#fff;
  color:var(--capitec-blue);
  font-size:40px;
  font-weight:800;
  display:flex;
  align-items:center;
  justify-content:center;
}

.profile-name{
  font-size:20px;
  font-weight:700;
  margin:10px 0 4px;
}

.profile-meta{
  font-size:13px;
  opacity:0.9;
}

.profile-card .btn{
  width:100%;
  margin-top:10px;
}

/* =========================
   RIGHT PANEL
========================= */

.profile-panel{
  background:var(--card-bg);
  border-radius:18px;
  padding:28px;
  box-shadow:var(--surface-shadow);
  border:1px solid var(--border);
}

/* Section title */
.profile-panel h3{
  font-size:18px;
  font-weight:700;
  margin-bottom:20px;
  color:var(--capitec-blue);
}

/* =========================
   DETAILS GRID
========================= */

.details-grid{
  display:grid;
  grid-template-columns:220px 1fr;
  row-gap:18px;
  column-gap:24px;
}

.detail-key{
  font-size:13px;
  font-weight:600;
  color:#475569;
}

.detail-val{
  font-size:15px;
  padding-bottom:12px;
  border-bottom:1px dashed var(--border);
}

/* =========================
   INPUTS
========================= */

.input{
  padding:10px 12px;
  border-radius:10px;
  border:1px solid var(--border);
  width:100%;
  max-width:420px;
  background:#f9fbff;
  transition:border-color .15s ease, box-shadow .15s ease;
}

.input:focus{
  outline:none;
  border-color:var(--capitec-blue);
  box-shadow:0 0 0 3px rgba(0,102,204,0.12);
}

/* =========================
   BUTTONS
========================= */

.btn{
  padding:10px 16px;
  border-radius:10px;
  font-weight:600;
  cursor:pointer;
}

.btn.primary{
  background:var(--capitec-blue);
  color:#fff;
  border:none;
}

.btn.secondary{
  background:#fff;
  border:1px solid var(--border);
  color:#0f172a;
}

.btn.danger{
  background:var(--danger);
  color:#fff;
  border:none;
}

/* =========================
   CONFIRM MODAL
========================= */

.confirm-modal{
  position:fixed;
  inset:0;
  background:rgba(15,23,42,0.55);
  display:flex;
  align-items:center;
  justify-content:center;
  z-index:80;
}

.confirm-box{
  background:#fff;
  padding:24px;
  border-radius:16px;
  width:100%;
  max-width:480px;
  box-shadow:0 20px 40px rgba(0,0,0,0.2);
}

/* =========================
   RESPONSIVE
========================= */

@media (max-width:900px){
  .profile-grid{
    grid-template-columns:1fr;
  }

  .details-grid{
    grid-template-columns:1fr;
  }

  .profile-card{
    text-align:left;
    display:flex;
    gap:16px;
    align-items:center;
  }
}

</style>
