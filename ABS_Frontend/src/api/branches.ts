import api from '../services/api';

export interface Branch {
  branchId: string;
  branchName: string;
  address: string;
  email: string;
  phoneNumber: string;
  nextAvailable?: string;
  operatingHours?: Array<{
    dayOfWeek: string;
    open: string;
    close: string;
  }>;
}

export async function fetchBranches(): Promise<Branch[]> {
  const res = await api.get('/branch/find-all');
  return Array.isArray(res.data) ? res.data : (res.data?.branches ?? []);
}
