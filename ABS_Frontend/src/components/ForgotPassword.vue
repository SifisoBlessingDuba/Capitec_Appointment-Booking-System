<template>
  <div class="page-root">
    <div class="login-shell">
      <div class="branding">
        <div>
          <h2 class="form-title">{{ step === 1 ? 'Password reset' : 'Set new password' }}</h2>
          <p class="branding-sub">
            {{
              step === 1
                ? "Enter your email and we'll send you a 6-digit OTP to reset your password."
                : 'Enter the OTP from your email and choose a new password.'
            }}
          </p>
        </div>
      </div>

      <div class="form-area">
        <form v-if="step === 1" @submit.prevent="submitEmail">
          <label for="email" class="label"
            ><font-awesome-icon icon="envelope" class="field-icon" />Email</label
          >
          <input id="email" v-model="email" type="email" class="input" required />
          <div style="margin-top: 12px">
            <button class="btn" :disabled="otpPending">
              <font-awesome-icon v-if="!otpPending" icon="paper-plane" style="margin-right: 7px" />
              {{ otpPending ? 'Sending...' : 'Send OTP' }}
            </button>
          </div>
          <p v-if="error" class="text-red" style="margin-top: 12px">
            <font-awesome-icon icon="circle-exclamation" style="margin-right: 5px" />{{ error }}
          </p>
          <div style="margin-top: 16px">
            <a href="#" @click.prevent="backToLogin"
              ><font-awesome-icon icon="arrow-left" style="margin-right: 5px" />Back to login</a
            >
          </div>
        </form>

        <form v-else @submit.prevent="submitReset">
          <label for="otp" class="label"
            ><font-awesome-icon icon="key" class="field-icon" />OTP (check your email)</label
          >
          <input
            id="otp"
            v-model="otp"
            type="text"
            inputmode="numeric"
            maxlength="6"
            class="input"
            required
            placeholder="6-digit code"
          />

          <label for="newPassword" class="label" style="margin-top: 12px"
            ><font-awesome-icon icon="lock" class="field-icon" />New password</label
          >
          <input id="newPassword" v-model="newPassword" type="password" class="input" required />

          <label for="confirmPassword" class="label" style="margin-top: 12px"
            ><font-awesome-icon icon="lock" class="field-icon" />Confirm password</label
          >
          <input
            id="confirmPassword"
            v-model="confirmPassword"
            type="password"
            class="input"
            required
          />

          <div style="margin-top: 12px">
            <button class="btn" :disabled="resetPending">
              {{ resetPending ? 'Saving...' : 'Reset password' }}
            </button>
          </div>
          <p v-if="error" class="text-red" style="margin-top: 12px">
            <font-awesome-icon icon="circle-exclamation" style="margin-right: 5px" />{{ error }}
          </p>
          <p v-if="success" class="text-green" style="margin-top: 12px">
            <font-awesome-icon icon="circle-check" style="margin-right: 5px" />{{ success }}
          </p>
          <div style="margin-top: 16px; display: flex; gap: 16px">
            <a href="#" @click.prevent="step = 1"
              ><font-awesome-icon icon="arrow-left" style="margin-right: 4px" />Back</a
            >
            <a href="#" @click.prevent="backToLogin"
              ><font-awesome-icon icon="arrow-left" style="margin-right: 4px" />Back to login</a
            >
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useRequestOtp, useResetPassword } from '../composables/useAuth';
import { resolveApiError } from '../utils/apiError';

const router = useRouter();

const step = ref(1);
const email = ref('');
const otp = ref('');
const newPassword = ref('');
const confirmPassword = ref('');
const error = ref<string | null>(null);
const success = ref<string | null>(null);

const { mutate: requestOtp, isPending: otpPending } = useRequestOtp();
const { mutate: resetPassword, isPending: resetPending } = useResetPassword();

function backToLogin() {
  router.replace('/login');
}

function submitEmail() {
  error.value = null;
  requestOtp(email.value, {
    onSuccess: () => {
      step.value = 2;
    },
    onError: (err: any) => {
      error.value = resolveApiError(err) || 'Request failed';
    },
  });
}

function submitReset() {
  error.value = null;
  success.value = null;
  if (newPassword.value !== confirmPassword.value) {
    error.value = 'Passwords do not match';
    return;
  }
  resetPassword(
    { email: email.value, otp: otp.value, newPassword: newPassword.value },
    {
      onSuccess: () => {
        success.value = 'Password reset successfully. Redirecting to login…';
        setTimeout(() => {
          router.replace('/login');
        }, 2000);
      },
      onError: (err: any) => {
        error.value = resolveApiError(err) || 'Reset failed';
      },
    }
  );
}
</script>

<style scoped>
.page-root {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f4f7fb, #eef2f7);
  font-family:
    system-ui,
    -apple-system,
    BlinkMacSystemFont,
    'Segoe UI',
    sans-serif;
}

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

.form-area {
  padding: 40px 36px;
  display: flex;
  align-items: center;
}

form {
  width: 100%;
}

.label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 6px;
}

.input {
  width: 100%;
  padding: 12px 14px;
  border-radius: 10px;
  border: 1px solid #dbe3f0;
  background: #fbfdff;
  font-size: 14px;
  transition:
    border-color 0.15s ease,
    box-shadow 0.15s ease;
}

.input:focus {
  outline: none;
  border-color: #0066cc;
  box-shadow: 0 6px 18px rgba(0, 102, 204, 0.15);
}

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

.text-green {
  color: #047857;
  font-size: 13px;
}

.text-red {
  color: #b00020;
  font-size: 13px;
}

.branding-sub {
  margin-top: 12px;
  font-size: 14px;
  line-height: 1.6;
  opacity: 0.9;
  max-width: 280px;
}

a {
  color: #0066cc;
  font-size: 13px;
  text-decoration: none;
}

a:hover {
  text-decoration: underline;
}

.field-icon {
  margin-right: 6px;
  color: #0066cc;
  opacity: 0.75;
}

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
