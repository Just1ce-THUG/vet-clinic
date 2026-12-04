import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { getPetHistory, savePetHistory } from '../../api/pets';
import type { MedicalHistory, Pet } from '../../api/pets';

type PetHistoryProps = {
  pet: Pet;
  onClose: () => void;
};

export default function PetHistory({ pet, onClose }: PetHistoryProps) {
  const [history, setHistory] = useState<MedicalHistory | null | undefined>();
  const [editing, setEditing] = useState(false);
  const [diagnosis, setDiagnosis] = useState('');
  const [drug, setDrug] = useState('');
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const petId = pet.id;

  useEffect(() => {
    const controller = new AbortController();

    void getPetHistory(petId, controller.signal)
      .then(setHistory)
      .catch((error: Error) => {
        if (!controller.signal.aborted) {
          setError(error.message);
        }
      });

    return () => controller.abort();
  }, [petId]);

  function openForm() {
    // При изменении подставляем сохранённые значения, при добавлении оставляем поля пустыми.
    setDiagnosis(history?.diagnosis ?? '');
    setDrug(history?.drug ?? '');
    setEditing(true);
  }

  function cancelEdit() {
    setEditing(false);
    setError('');
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (saving) return;

    const input = { diagnosis: diagnosis.trim(), drug: drug.trim() };
    if (!input.diagnosis || !input.drug) {
      setError('Укажи диагноз и препарат.');
      return;
    }

    setSaving(true);
    setError('');
    try {
      const savedHistory = await savePetHistory(petId, input);
      setHistory(savedHistory);
      setEditing(false);
    } catch (error) {
      setError(error instanceof Error ? error.message : 'Не удалось сохранить историю.');
    } finally {
      setSaving(false);
    }
  }

  return (
    <section className="card card-body mt-3" aria-labelledby="pet-history-title">
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <h3 className="h5 mb-0" id="pet-history-title">Медицинская история · {pet.name}</h3>
        <div className="d-flex gap-2">
          {history !== undefined && !editing && (
            <button type="button" className="btn btn-sm btn-outline-primary" onClick={openForm}>
              {history ? 'Изменить' : 'Добавить историю'}
            </button>
          )}
          <button type="button" className="btn btn-sm btn-outline-secondary" onClick={onClose} disabled={saving}>
            Закрыть
          </button>
        </div>
      </div>
      {error && <p className="alert alert-danger" role="alert">{error}</p>}
      {!error && history === undefined && <p className="mb-0" role="status">Загрузка истории…</p>}

      {editing ? (
        <form onSubmit={handleSubmit}>
          <fieldset disabled={saving}>
            <div className="mb-3">
              <label className="form-label" htmlFor="history-diagnosis">Диагноз</label>
              <input
                id="history-diagnosis"
                className="form-control"
                value={diagnosis}
                onChange={(event) => setDiagnosis(event.target.value)}
                maxLength={255}
                required
              />
            </div>
            <div className="mb-3">
              <label className="form-label" htmlFor="history-drug">Препарат</label>
              <input
                id="history-drug"
                className="form-control"
                value={drug}
                onChange={(event) => setDrug(event.target.value)}
                maxLength={255}
                required
              />
            </div>
            <div className="d-flex gap-2">
              <button type="submit" className="btn btn-primary">
                {saving ? 'Сохранение…' : 'Сохранить'}
              </button>
              <button type="button" className="btn btn-outline-secondary" onClick={cancelEdit}>
                Отмена
              </button>
            </div>
          </fieldset>
        </form>
      ) : history ? (
        <dl className="mb-0">
          <dt>Диагноз</dt>
          <dd>{history.diagnosis}</dd>
          <dt>Препарат</dt>
          <dd className="mb-0">{history.drug || 'Не указан'}</dd>
        </dl>
      ) : history === null && (
        <p className="text-body-secondary mb-0">Медицинской записи пока нет.</p>
      )}
    </section>
  );
}
