import type { Pet } from './pets';
import { request, requestJson } from './http';

export type Vet = {
  id: number;
  name: string;
  specialization: string;
};

const vetsUrl = '/api/vets';

export async function deleteVet(id: number): Promise<void> {
  await request(`${vetsUrl}/${id}`, 'Не удалось удалить ветеринара', { method: 'DELETE' });
}

export function getVets(signal?: AbortSignal): Promise<Vet[]> {
  return requestJson(vetsUrl, 'Не удалось загрузить ветеринаров', { signal });
}

export function getVetPets(vetId: number, signal?: AbortSignal): Promise<Pet[]> {
  return requestJson(`${vetsUrl}/${vetId}/pets`, 'Не удалось загрузить пациентов', { signal });
}
