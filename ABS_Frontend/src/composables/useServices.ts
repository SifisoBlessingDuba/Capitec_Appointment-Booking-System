import { useQuery } from '@tanstack/vue-query';
import { fetchServices } from '../api/services';

export function useServices() {
  return useQuery({
    queryKey: ['services'],
    queryFn: fetchServices,
    staleTime: 10 * 60 * 1000,
  });
}
