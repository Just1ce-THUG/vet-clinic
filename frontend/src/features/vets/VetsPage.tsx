import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { assignPetToVet, getPets } from '../../api/pets';
import type { Pet } from '../../api/pets';
import { deleteVet, getVetPets, getVets } from '../../api/vets';
import type { Vet } from '../../api/vets';

export default function VetsPage() {
  const [vets, setVets] = useState<Vet[] | null>(null);
  const [error, setError] = useState('');
  const [selectedVet, setSelectedVet] = useState<Vet | null>(null);
  const [deletingVetId, setDeletingVetId] = useState<number | null>(null);
  const [deleteError, setDeleteError] = useState('');

  useEffect(() => {
    const controller = new AbortController();

    void getVets(controller.signal)
      .then(setVets)
      .catch((error: Error) => {
        if (!controller.signal.aborted) {
          setError(error.message);
        }
      });

    return () => controller.abort();
  }, []);

  async function handleDeleteVet(vet: Vet) {
    const message = `Удалить ветеринара «${vet.name}»? Его пациенты останутся без назначенного врача.`;
    if (deletingVetId !== null || !window.confirm(message)) {
      return;
    }

    setDeletingVetId(vet.id);
    setDeleteError('');
    try {
      await deleteVet(vet.id);
      setVets((current) => current?.filter((item) => item.id !== vet.id) ?? null);
      setSelectedVet((current) => current?.id === vet.id ? null : current);
    } catch (error) {
      setDeleteError(error instanceof Error ? error.message : 'Не удалось удалить ветеринара.');
    } finally {
      setDeletingVetId(null);
    }
  }

  return (
    <section aria-labelledby="vets-title">
      <h2 className="h4 mb-3" id="vets-title">Ветеринары</h2>
      {error && <p className="alert alert-danger" role="alert">{error}</p>}
      {deleteError && <p className="alert alert-danger" role="alert">{deleteError}</p>}
      {!error && vets === null && <p role="status">Загрузка ветеринаров…</p>}
      {vets?.length === 0 && <p className="text-body-secondary">Ветеринаров пока нет.</p>}

      {vets && vets.length > 0 && (
        <div className="table-responsive rounded-3">
          <table className="table table-hover align-middle mb-0" aria-label="Список ветеринаров">
            <thead>
              <tr>
                <th scope="col">Имя</th>
                <th scope="col">Специализация</th>
                <th scope="col" className="text-end">Действия</th>
              </tr>
            </thead>
            <tbody>
              {vets.map((vet) => (
                <tr key={vet.id}>
                  <td>{vet.name}</td>
                  <td>{vet.specialization}</td>
                  <td className="text-end">
                    <div className="d-flex flex-wrap justify-content-end gap-2">
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-primary"
                        aria-expanded={selectedVet?.id === vet.id}
                        onClick={() => setSelectedVet(selectedVet?.id === vet.id ? null : vet)}
                      >
                        Пациенты
                      </button>
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-danger"
                        aria-label={`Удалить ветеринара ${vet.name}, ID ${vet.id}`}
                        disabled={deletingVetId !== null}
                        onClick={() => handleDeleteVet(vet)}
                      >
                        {deletingVetId === vet.id ? 'Удаление…' : 'Удалить'}
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {selectedVet && <VetPatients key={selectedVet.id} vet={selectedVet} />}
    </section>
  );
}

function VetPatients({ vet }: { vet: Vet }) {
  const [patients, setPatients] = useState<Pet[] | null>(null);
  const [pets, setPets] = useState<Pet[] | null>(null);
  const [patientsError, setPatientsError] = useState('');
  const [petsError, setPetsError] = useState('');
  const [petId, setPetId] = useState('');
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState('');
  const vetId = vet.id;

  useEffect(() => {
    const controller = new AbortController();

    // Пациенты нужны для просмотра, общий список — для выбора питомца.
    void getVetPets(vetId, controller.signal)
      .then(setPatients)
      .catch((error: Error) => {
        if (!controller.signal.aborted) setPatientsError(error.message);
      });

    void getPets(controller.signal)
      .then(setPets)
      .catch((error: Error) => {
        if (!controller.signal.aborted) setPetsError(error.message);
      });

    return () => controller.abort();
  }, [vetId]);

  const availablePets = pets?.filter((pet) => !patients?.some((patient) => patient.id === pet.id));

  async function assignPet(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const pet = availablePets?.find((item) => String(item.id) === petId);

    if (saving || !pet) return;

    setSaving(true);
    setSaveError('');
    try {
      await assignPetToVet(pet.id, vetId);
      setPatients((current) => [...(current ?? []), pet]);
      setPetId('');
    } catch (error) {
      setSaveError(error instanceof Error ? error.message : 'Не удалось назначить питомца.');
    } finally {
      setSaving(false);
    }
  }

  return (
    <section className="card card-body mt-3" aria-labelledby="vet-patients-title">
      <h3 className="h5 mb-3" id="vet-patients-title">Пациенты · {vet.name}</h3>
      {patientsError && <p className="alert alert-danger" role="alert">{patientsError}</p>}
      {!patientsError && patients === null && <p role="status">Загрузка пациентов…</p>}
      {patients?.length === 0 && <p className="text-body-secondary">У этого врача пока нет пациентов.</p>}
      {patients && patients.length > 0 && (
        <ul className="list-group mb-3">
          {patients.map((pet) => (
            <li className="list-group-item" key={pet.id}>{pet.name} · {pet.kind}</li>
          ))}
        </ul>
      )}

      {petsError && <p className="alert alert-danger mb-0" role="alert">{petsError}</p>}
      {patients && !petsError && availablePets === undefined && <p role="status">Загрузка списка питомцев…</p>}
      {patients && availablePets?.length === 0 && (
        <p className="text-body-secondary mb-0">
          {pets?.length === 0 ? 'Сначала добавь питомца на странице «Питомцы».' : 'Все питомцы уже назначены этому врачу.'}
        </p>
      )}
      {patients && availablePets && availablePets.length > 0 && (
        <form onSubmit={assignPet}>
          {saveError && <p className="alert alert-danger" role="alert">{saveError}</p>}
          <fieldset disabled={saving}>
            <label className="form-label" htmlFor="vet-pet">Питомец для назначения</label>
            <div className="d-flex flex-wrap gap-2">
              <select
                id="vet-pet"
                className="form-select w-auto"
                value={petId}
                onChange={(event) => setPetId(event.target.value)}
                required
              >
                <option value="">Выбери питомца</option>
                {availablePets.map((pet) => (
                  <option value={pet.id} key={pet.id}>{pet.name} · {pet.kind} (ID {pet.id})</option>
                ))}
              </select>
              <button type="submit" className="btn btn-primary" disabled={!petId}>
                {saving ? 'Назначение…' : 'Назначить'}
              </button>
            </div>
          </fieldset>
          <p className="form-text mb-0">Если у питомца уже есть ветеринар, назначение заменит его.</p>
        </form>
      )}
    </section>
  );
}
