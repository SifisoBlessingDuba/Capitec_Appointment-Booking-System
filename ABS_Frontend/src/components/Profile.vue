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

  <div class="profile-body card">
      <div v-if="!user">You must be signed in to view your profile.</div>
      <div v-else>
        <div class="profile-large">
          <div class="initial">{{ (user.name || user.firstName || user.email || 'U').charAt(0).toUpperCase() }}</div>
        </div>
        <div class="user-details">
          <h3>Account details</h3>
          <table>
            <tbody>
                    <!-- password removed per request -->
              <tr>
                <td class="key">Date of birth</td>
                <td class="val">
                  <div v-if="!editing">{{ user.dateOfBirth || user.dateofbirth || user.dob || '—' }}</div>
                  <div v-else><input v-model="form.dateOfBirth" type="date" class="input" /></div>
                </td>
              </tr>
              <tr>
                <td class="key">Email</td>
                <td class="val">
                  <div v-if="!editing">{{ user.email || '—' }}</div>
                  <div v-else><input v-model="form.email" type="email" class="input" /></div>
                </td>
              </tr>
              <tr>
                <td class="key">First name</td>
                <td class="val">
                  <div v-if="!editing">{{ user.firstName || user.firstname || user.givenName || '—' }}</div>
                  <div v-else><input v-model="form.firstName" class="input" /></div>
                </td>
              </tr>
              <tr>
                <td class="key">Last name</td>
                <td class="val">
                  <div v-if="!editing">{{ user.lastName || user.lastname || user.familyName || '—' }}</div>
                  <div v-else><input v-model="form.lastName" class="input" /></div>
                </td>
              </tr>
              <tr>
                <td class="key">National ID</td>
                <td class="val">
                  <div v-if="!editing">{{ user.nationalID || user.nationalId || user.idNumber || '—' }}</div>
                  <div v-else><input v-model="form.nationalID" class="input" /></div>
                </td>
              </tr>
              <tr>
                <td class="key">Phone number</td>
                <td class="val">
                  <div v-if="!editing">{{ user.phoneNumber || user.phone || '—' }}</div>
                  <div v-else><input v-model="form.phoneNumber" class="input" /></div>
                </td>
              </tr>
              <!-- password inputs removed -->
            </tbody>
          </table>
          <div style="margin-top:12px">
            <button v-if="!editing" class="btn primary" @click="startEdit">Edit</button>
            <div v-else style="display:flex;gap:8px">
              <button class="btn primary" @click="save" :disabled="saving">{{ saving ? 'Saving...' : 'Save' }}</button>
              <button class="btn secondary" @click="cancel">Cancel</button>
            </div>
          </div>
          <!-- confirmation modal shown after Save is clicked -->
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
          <div style="margin-top:18px;text-align:center">
            <button class="btn danger" @click="signOut">Sign out</button>
          </div>
        </div>
        
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import api from '../services/api'

const user = ref<any | null>(null)
const editing = ref(false)
const  form = ref<any>({})
const saving = ref(false)
const confirming = ref(false)
const confirmPassword = ref('')
const profileError = ref('')
// manual fields are displayed; no auto-format helpers required

onMounted(() => {
  try {
    const raw = localStorage.getItem('user')
    if (raw) user.value = JSON.parse(raw)
  } catch { user.value = null }
  // nothing else to prepare
})

function startEdit() {
  editing.value = true
  form.value = {
    dateOfBirth: user.value?.dateOfBirth || user.value?.dateofbirth || user.value?.dob || '',
    email: user.value?.email || '',
    firstName: user.value?.firstName || user.value?.firstname || user.value?.givenName || '',
    lastName: user.value?.lastName || user.value?.lastname || user.value?.familyName || '',
    nationalID: user.value?.nationalID || user.value?.nationalId || user.value?.idNumber || '',
    phoneNumber: user.value?.phoneNumber || user.value?.phone || '',
  }
}

function cancel() {
  editing.value = false
  form.value = {}
}

async function save() {
  profileError.value = ''
  saving.value = true
  // instead of immediately sending, show confirmation modal to collect password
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
  // resolve uuid from common fields (UUID, uuid, userId, id, _id, or nested user)
  const resolvedUuid = user.value?.UUID || user.value?.uuid || user.value?.userId || user.value?.id || user.value?._id || (user.value?.user && (user.value.user.UUID || user.value.user.uuid || user.value.user.userId || user.value.user.id || user.value.user._id)) || null
  if (!resolvedUuid) {
    profileError.value = 'User ID (uuid) is required for update.'
    saving.value = false
    return
  }

  // include the entered password in the payload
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
    if (saved) {
      user.value = saved
      try { localStorage.setItem('user', JSON.stringify(saved)) } catch {}
    } else {
      user.value = {
        ...(user.value || {}),
        dateOfBirth: form.value.dateOfBirth,
        email: form.value.email,
        firstName: form.value.firstName,
        lastName: form.value.lastName,
        nationalID: form.value.nationalID,
        phoneNumber: form.value.phoneNumber,
      }
      try { localStorage.setItem('user', JSON.stringify(user.value)) } catch {}
    }
    editing.value = false
    confirming.value = false
    confirmPassword.value = ''
    console.debug('Profile saved', saved || user.value)
  } catch (e: any) {
    console.error('Failed saving profile', e)
    // extract a helpful server message
    let msg = 'Failed to save profile'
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
      } else if (e?.message) msg = e.message
    } catch (xx) {
      msg = e?.message || msg
    }
    // include HTTP status when available for clearer diagnostics
    const status = e?.response?.status
    profileError.value = status ? `Server ${status}: ${msg}` : msg
    // log full response body for debugging
    try { console.debug('Profile save response body:', e?.response?.data) } catch (xx) {}
  } finally {
    saving.value = false
  }
}

function goBack() { window.history.back() }

function signOut() {
  try { localStorage.removeItem('token'); localStorage.removeItem('user') } catch (err) { /* ignore */ }
  window.location.href = '/login'
}
</script>

<style scoped>
.profile-root{padding:20px;max-width:720px;margin:20px auto}
.profile-header{display:flex;align-items:center;justify-content:space-between}
.small-logo{width:40px;height:auto}
.btn.secondary{border:1px solid #ddd;padding:8px 12px;border-radius:8px}
.btn.primary{background:#0066cc;color:#fff;padding:8px 12px;border-radius:8px}
.btn.danger{background:#c82333;color:#fff;padding:8px 12px;border-radius:8px;border:1px solid rgba(0,0,0,0.08)}
.profile-large{display:flex;justify-content:center;margin:18px 0}
.initial{width:96px;height:96px;border-radius:50%;background:#0066cc;color:#fff;display:flex;align-items:center;justify-content:center;font-size:40px}
.user-details{margin:12px 0}
.user-details table{width:100%;border-collapse:collapse}
.user-details td{padding:6px 8px;border-bottom:1px solid #f0f0f0}
.user-details .key{width:30%;color:#666}
.user-details .val{white-space:pre-wrap}
.card{background:#fff;padding:18px;border-radius:10px;box-shadow:0 6px 18px rgba(0,0,0,0.04)}
</style>
