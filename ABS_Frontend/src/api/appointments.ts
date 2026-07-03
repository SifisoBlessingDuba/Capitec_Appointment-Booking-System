import api from '../services/api';

export interface Appointment {
  id: string;
  userId: string;
  branchId: string;
  serviceId: string;
  timeSlotId: string;
  startTime?: string;
  endTime?: string;
  reason?: string;
  createdAt?: string;
}

export interface BookPayload {
  userId: string;
  branchId: string;
  serviceId: string;
  timeSlotId: string | null;
  startTime?: string;
  endTime?: string;
  reason: string;
}

export async function fetchUserAppointments(userId: string): Promise<Appointment[]> {
  const res = await api.get(`/appointment/user/${userId}`);
  const data = res.data;
  if (!data) return [];
  if (Array.isArray(data)) return data;
  if (Array.isArray(data.appointments)) return data.appointments;
  return [data];
}

export async function bookAppointment(payload: BookPayload): Promise<Appointment> {
  const res = await api.post('/appointment/save', payload);
  return res.data;
}

export async function updateAppointment(
  appointmentId: string,
  payload: BookPayload
): Promise<Appointment> {
  const res = await api.put(`/appointment/update/${appointmentId}`, payload);
  return res.data;
}

export async function deleteAppointment(appointmentId: string): Promise<void> {
  await api.delete(`/appointment/delete-by/${appointmentId}`);
}
