// [retry]
export const sleep = (ms: number) => new Promise<void>(done => setTimeout(done, ms));

export async function retry<T>(work: () => Promise<T>, tries = 3, wait = 200): Promise<T> {
  for (let i = 1; ; i++) {
    try {
      return await work();                            // without await, the catch below sees nothing
    } catch (error) {
      if (i >= tries) throw error;
      await sleep(wait * 2 ** (i - 1) * (0.5 + Math.random() / 2));  // longer each time, and random
    }
  }
}
// [/retry]
// [api]
type Order = { id: string; status: 'new' | 'paid' | 'sent'; cents: number };
type Result<T> = { ok: true; data: T } | { ok: false; error: string };

function isOrder(x: unknown): x is Order {           // types are gone at run time, so look yourself
  if (typeof x !== 'object' || x === null) return false;
  const o = x as Partial<Order>;
  return typeof o.id === 'string' && Number.isInteger(o.cents)
    && (o.status === 'new' || o.status === 'paid' || o.status === 'sent');
}

export async function getOrder(id: string): Promise<Result<Order>> {
  try {
    const url = `/v1/orders/${encodeURIComponent(id)}`;
    const answer = await fetch(url, { signal: AbortSignal.timeout(5000) });
    if (!answer.ok) return { ok: false, error: `status ${answer.status}` };    // 404 doesn't throw
    const body: unknown = await answer.json();
    return isOrder(body) ? { ok: true, data: body } : { ok: false, error: 'unexpected answer' };
  } catch (e) {
    return { ok: false, error: e instanceof Error ? e.name : 'unknown' };    // no network, too slow
  }
}

export function label(status: Order['status']): string {
  switch (status) {
    case 'new': return 'Waiting for payment';
    case 'paid': return 'Paid';
    case 'sent': return 'On its way';
    default: return status satisfies never;            // forget a new status, and it won't compile
  }
}
// [/api]
// [generic]
export function groupBy<T, K extends string>(items: readonly T[], key: (item: T) => K) {
  const groups: Partial<Record<K, T[]>> = {};
  for (const item of items) (groups[key(item)] ??= []).push(item);
  return groups;
}
// [/generic]
