export function resolveApiError(err: unknown): string {
  const resp = (err as any)?.response?.data;
  if (!resp) return (err as any)?.message ?? 'Operation failed';
  if (typeof resp === 'string') return resp;
  return resp.message ?? resp.error ?? JSON.stringify(resp);
}
