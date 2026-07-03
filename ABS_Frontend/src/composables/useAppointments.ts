import { computed } from 'vue';
import type { Ref, MaybeRef } from 'vue';
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query';
import {
  fetchUserAppointments,
  bookAppointment,
  updateAppointment,
  deleteAppointment,
} from '../api/appointments';
import type { BookPayload } from '../api/appointments';

export function useUserAppointments(userId: MaybeRef<string | null | undefined>) {
  const id = computed(
    () =>
      (typeof userId === 'string' ? userId : (userId as Ref<string | null | undefined>).value) ?? ''
  );
  return useQuery({
    queryKey: computed(() => ['appointments', id.value]),
    queryFn: () => fetchUserAppointments(id.value),
    enabled: computed(() => !!id.value),
    staleTime: 30 * 1000,
  });
}

export function useBookAppointment() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (payload: BookPayload) => bookAppointment(payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['appointments'] }),
  });
}

export function useUpdateAppointment() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, payload }: { id: string; payload: BookPayload }) =>
      updateAppointment(id, payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['appointments'] }),
  });
}

export function useDeleteAppointment() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (appointmentId: string) => deleteAppointment(appointmentId),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['appointments'] }),
  });
}
