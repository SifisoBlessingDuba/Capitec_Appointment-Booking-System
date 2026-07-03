import api from '../services/api';

export interface User {
  uuid: string;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber?: string;
  nationalID?: string;
  idType?: string;
  dateOfBirth?: string;
  role?: string;
}

export interface LoginPayload {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  user: User;
}

export interface SignupPayload {
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber?: string | null;
  nationalID?: string | null;
  idType?: string;
  password: string;
  role: string;
  dateOfBirth?: string | null;
}

export interface UpdateUserPayload {
  uuid: string;
  firstName?: string | null;
  lastName?: string | null;
  email?: string | null;
  phoneNumber?: string | null;
  nationalID?: string | null;
  password?: string | null;
  role?: string;
  dateOfBirth?: string | null;
}

export async function login(payload: LoginPayload): Promise<LoginResponse> {
  const res = await api.post('/user/login', payload);
  const data = res.data;
  if (typeof data === 'string') {
    return { token: data, user: {} as User };
  }
  const user = data.user ?? (typeof data === 'object' ? data : null);
  if (user?.uuid) user.userId = user.uuid;
  return { token: data.token ?? null, user };
}

export async function createUser(payload: SignupPayload): Promise<void> {
  await api.post('/user/create', payload);
}

export async function updateUser(payload: UpdateUserPayload): Promise<User> {
  const res = await api.put('/user/update', payload);
  return res.data?.user ?? res.data;
}

export async function requestOtp(email: string): Promise<void> {
  await api.post('/user/request-otp', { email });
}

export async function resetPassword(
  email: string,
  otp: string,
  newPassword: string
): Promise<void> {
  await api.post('/user/reset-password', { email, otp, newPassword });
}
