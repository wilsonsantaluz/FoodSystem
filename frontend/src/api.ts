export interface Category { id: string; name: string }
export interface Product { id: string; code: string; name: string; categoryId: string; category: string; unit: string; priceCents: string; active: boolean; visible: boolean; version: string }
export interface ProductPage { items: Product[]; totalPages: number; totalItems: string }
export interface Receipt { id: string; createdAt: string; totalCents: string; receivedCents: string; changeCents: string; method: string }
export const PRODUCT_FIELDS = 'id code name categoryId category unit priceCents active visible version';
export async function graphql<T>(query: string, variables: Record<string, unknown> = {}): Promise<T> {
  const response = await fetch('/graphql', {method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify({query, variables})});
  if (!response.ok) throw new Error('Servidor indisponível. Tente novamente.');
  const result = await response.json();
  if (result.errors?.length) throw new Error(result.errors[0].message);
  return result.data as T;
}
