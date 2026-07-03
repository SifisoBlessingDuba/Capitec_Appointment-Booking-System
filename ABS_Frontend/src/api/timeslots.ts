import api from '../services/api';

export interface TimeSlot {
  id: string;
  startTime: string;
  endTime: string;
  available: boolean;
  dateIso: string;
  label: string;
}

function parseSlot(it: any, branchId: string, idx: number): TimeSlot {
  const id = it.id ?? it.slot ?? (it.startTime ? `${branchId}::${it.startTime}` : `ts_${idx}`);
  let label = '';
  let dateIso = '';
  if (it.startTime && it.endTime) {
    const startDate = new Date(it.startTime);
    const endDate = new Date(it.endTime);
    dateIso = startDate.toISOString().slice(0, 10);
    label = `${startDate.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })} - ${endDate.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`;
  } else if (it.startTime) {
    const startDate = new Date(it.startTime);
    dateIso = startDate.toISOString().slice(0, 10);
    label = startDate.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  } else {
    label = it.slot ?? it.time ?? String(it);
  }
  return {
    id,
    startTime: it.startTime ?? '',
    endTime: it.endTime ?? '',
    available: !!it.available,
    dateIso,
    label,
  };
}

function extractItems(data: any): any[] {
  if (Array.isArray(data)) return data;
  for (const key of ['timeslots', 'available', 'data', 'slots']) {
    if (Array.isArray(data?.[key])) return data[key];
  }
  return [];
}

export async function fetchAvailableTimeslots(branchId: string): Promise<TimeSlot[]> {
  const res = await api.get(`/timeslot/branch/${branchId}/available`);
  return extractItems(res.data)
    .filter((it) => it?.available === true)
    .map((it, idx) => parseSlot(it, branchId, idx));
}
