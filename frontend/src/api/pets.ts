import { request, requestJson } from './http';

export type Pet = {
  id: number;
  name: string;
  kind: string;
};

// При создании и изменении API принимает только кличку и вид.
export type PetInput = Pick<Pet, 'name' | 'kind'>;

const petsUrl = '/api/pets';

export type MedicalHistory = {
  id: number;
  diagnosis: string;
  drug: string | null;
};

export function getPets(signal?: AbortSignal): Promise<Pet[]> {
  return requestJson(petsUrl, 'Не удалось загрузить питомцев', { signal });
}

export function createPet(pet: PetInput): Promise<Pet> { //Результат получен асинхронно, при успешном ожидается Pet
  return requestJson(petsUrl, 'Не удалось добавить питомца', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(pet),
  });
}

export function updatePet(id: number, pet: PetInput): Promise<Pet> {
  return requestJson(`${petsUrl}/${id}`, 'Не удалось сохранить изменения', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(pet),
  });
}

export async function deletePet(id: number): Promise<void> {
  await request(`${petsUrl}/${id}`, 'Не удалось удалить питомца', { method: 'DELETE' });
}

export async function getPetHistory(id: number, signal?: AbortSignal): Promise<MedicalHistory | null> {
  const response = await request(`${petsUrl}/${id}/medical-history`, 'Не удалось загрузить историю', { signal });

  // При 204 у питомца ещё нет записи, поэтому тело ответа пустое.
  return response.status === 204 ? null : response.json();
}

export function savePetHistory(
  petId: number,
  input: { diagnosis: string; drug: string },
): Promise<MedicalHistory> {
  return requestJson(`${petsUrl}/${petId}/medical-history`, 'Не удалось сохранить историю', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(input),
  });
}

export async function assignPetToVet(petId: number, vetId: number): Promise<void> {
  await request(`${petsUrl}/${petId}/vet/${vetId}`, 'Не удалось назначить питомца', { method: 'PUT' });
}
