<template>
  <div class="page-root">
    <div class="login-shell">
      <div class="branding">
        <div>
          <h2 class="form-title">Password reset</h2>
          <p class="mt-4 text-sm opacity-90 max-w-xs">Enter your email and we'll send you an OTP pin to reset.</p>
        </div>
      </div>

      <div class="form-area">
        <form @submit.prevent="submit">
          <label for="email" class="label">Email</label>
          <input id="email" v-model="email" type="email" class="input" required />

          <div style="margin-top:12px">
            <button class="btn" :disabled="loading">{{ loading ? 'Sending...' : 'Send OTP pin' }}</button>
          </div>

          <p v-if="message" class="text-sm text-green-600" style="margin-top:12px">{{ message }}</p>
          <p v-if="error" class="text-sm text-red-600" style="margin-top:12px">{{ error }}</p>

          <div style="margin-top:12px">
            <a href="#" @click.prevent="backToLogin" class="/">Back to login</a>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import api from '../services/api'

const email = ref('')
const loading = ref(false)
const message = ref<string | null>(null)
const error = ref<string | null>(null)

function backToLogin() {
  // navigate back to the login page
  try { window.location.href = '/login' } catch { window.location.hash = '' }
}

async function submit() {
  loading.value = true
  error.value = null
  message.value = null
  try {
    // Request an OTP for password reset. Backend should accept { email, purpose: 'password_reset' }
    await api.post('/user/request-otp', { email: email.value, purpose: 'password_reset' })
    message.value = 'If that email exists we sent an OTP to your inbox. Use it to reset your password.'
  } catch (e: any) {
    error.value = e?.response?.data?.message || 'Request failed'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ===== PAGE ROOT ===== */
.page-root {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f4f7fb, #eef2f7);
  font-family: system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
}

/* ===== SHELL (CARD) ===== */
.login-shell {
  width: 100%;
  max-width: 760px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  background: #ffffff;
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.12);
}

/* ===== BRANDING SIDE ===== */
.branding {
  background: linear-gradient(135deg, #004aad, #0066cc);
  color: #ffffff;
  padding: 42px 36px;
  display: flex;
  align-items: center;
}

.form-title {
  margin: 0;
  font-size: 26px;
  font-weight: 700;
}

.branding p {
  margin-top: 12px;
  font-size: 14px;
  line-height: 1.6;
  opacity: 0.9;
  max-width: 280px;
}

/* ===== FORM AREA ===== */
.form-area {
  padding: 40px 36px;
  display: flex;
  align-items: center;
}

form {
  width: 100%;
}

/* ===== LABEL ===== */
.label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 6px;
}

/* ===== INPUT ===== */
.input {
  width: 100%;
  padding: 12px 14px;
  border-radius: 10px;
  border: 1px solid #dbe3f0;
  background: #fbfdff;
  font-size: 14px;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.input:focus {
  outline: none;
  border-color: #0066cc;
  box-shadow: 0 6px 18px rgba(0, 102, 204, 0.15);
}

/* ===== BUTTON ===== */
.btn {
  width: 100%;
  padding: 12px;
  border-radius: 12px;
  background: #0066cc;
  color: #ffffff;
  font-size: 15px;
  font-weight: 600;
  border: none;
  cursor: pointer;
}

.btn:hover:not(:disabled) {
  background: #005bb5;
}

.btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* ===== FEEDBACK ===== */
.text-green-600 {
  color: #047857;
  font-size: 13px;
}

.text-red-600 {
  color: #b00020;
  font-size: 13px;
}

/* ===== LINK ===== */
a {
  color: #0066cc;
  font-size: 13px;
  text-decoration: none;
}

a:hover {
  text-decoration: underline;
}

/* ===== RESPONSIVE ===== */
@media (max-width: 768px) {
  .login-shell {
    grid-template-columns: 1fr;
  }

  .branding {
    padding: 28px 24px;
  }

  .form-area {
    padding: 28px 24px;
  }
}

</style>
