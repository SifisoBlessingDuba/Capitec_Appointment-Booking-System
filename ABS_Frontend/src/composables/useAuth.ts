import { useMutation } from '@tanstack/vue-query';
import { login, createUser, updateUser, requestOtp, resetPassword } from '../api/users';
import auth from '../services/auth';
import type { LoginPayload, SignupPayload, UpdateUserPayload } from '../api/users';

export function useLogin() {
  return useMutation({
    mutationFn: (payload: LoginPayload) => login(payload),
    onSuccess: ({ token, user }) => {
      auth.setAuth(token, user);
    },
  });
}

export function useSignup() {
  return useMutation({
    mutationFn: (payload: SignupPayload) => createUser(payload),
  });
}

export function useUpdateUser() {
  return useMutation({
    mutationFn: (payload: UpdateUserPayload) => updateUser(payload),
    onSuccess: (saved) => {
      if (saved) {
        try {
          localStorage.setItem('user', JSON.stringify(saved));
        } catch {}
      }
    },
  });
}

export function useRequestOtp() {
  return useMutation({
    mutationFn: (email: string) => requestOtp(email),
  });
}

export function useResetPassword() {
  return useMutation({
    mutationFn: ({
      email,
      otp,
      newPassword,
    }: {
      email: string;
      otp: string;
      newPassword: string;
    }) => resetPassword(email, otp, newPassword),
  });
}
