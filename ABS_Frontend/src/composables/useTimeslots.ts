import { computed } from 'vue';
import type { Ref, MaybeRef } from 'vue';
import { useQuery } from '@tanstack/vue-query';
import { fetchAvailableTimeslots } from '../api/timeslots';

export function useAvailableTimeslots(branchId: MaybeRef<string | null | undefined>) {
  const id = computed(
    () =>
      (typeof branchId === 'string'
        ? branchId
        : (branchId as Ref<string | null | undefined>).value) ?? ''
  );
  return useQuery({
    queryKey: computed(() => ['timeslots', 'available', id.value]),
    queryFn: () => fetchAvailableTimeslots(id.value),
    enabled: computed(() => !!id.value),
    staleTime: 60 * 1000,
  });
}
