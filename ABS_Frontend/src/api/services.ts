import api from '../services/api';

export interface Service {
  id: string;
  name: string;
  description?: string | string[];
  requirements?: string[];
}

export async function fetchServices(): Promise<Service[]> {
  const res = await api.get('/service/find-all');
  const items: any[] = Array.isArray(res.data) ? res.data : (res.data?.services ?? []);
  return items.map((service) => ({
    id: service.id ?? service.name,
    name: service.name ?? service.title ?? String(service.id),
    description: service.description,
    requirements: service.requirements,
  }));
}
