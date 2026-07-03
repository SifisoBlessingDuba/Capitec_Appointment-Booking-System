import { useQuery } from '@tanstack/vue-query';
import { fetchBranches } from '../api/branches';

export function useBranches() {
  return useQuery({
    queryKey: ['branches'],
    queryFn: fetchBranches,
    staleTime: 5 * 60 * 1000,
  });
}
