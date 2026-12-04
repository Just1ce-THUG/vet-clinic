import { useState } from 'react';
import type { FormEvent } from 'react';
import type { Pet, PetInput } from '../../api/pets';

type PetFormProps = {
  pet: Pet | null;
  onSave: (input: PetInput) => Promise<void>;
  onCancel: () => void;
};

export default function PetForm({ pet, onSave, onCancel }: PetFormProps) {
  // При редактировании заполняем поля данными выбранного питомца.
  const [name, setName] = useState(pet?.name ?? '');
  const [kind, setKind] = useState(pet?.kind ?? '');
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (saving) { //Завершает работу если выполняется сохранение
      return;
    }

    const input = { name: name.trim(), kind: kind.trim() };
    if (!input.name || !input.kind) {
      setError('Введите кличку и вид питомца.');
      return;
    }

    setError('');
    setSaving(true);
    try {
      await onSave(input);
    } catch (error) {
      setError(error instanceof Error ? error.message : 'Не удалось сохранить питомца.');
      setSaving(false);
    }
  }

  return (
    <form className="card card-body mb-3" onSubmit={handleSubmit} aria-labelledby="pet-form-title">
      <h3 className="h5 mb-3" id="pet-form-title">
        {pet ? 'Редактирование питомца' : 'Новый питомец'}
      </h3>

      {error && <div className="alert alert-danger" role="alert">{error}</div>}

      <fieldset disabled={saving}>
        <div className="row g-3 mb-3">
          <div className="col-sm-6">
            <label className="form-label" htmlFor="pet-name">Кличка</label>
            <input
              className="form-control"
              id="pet-name"
              value={name}
              onChange={(event) => setName(event.target.value)}
              required
            />
          </div>
          <div className="col-sm-6">
            <label className="form-label" htmlFor="pet-kind">Вид</label>
            <input
              className="form-control"
              id="pet-kind"
              value={kind}
              onChange={(event) => setKind(event.target.value)}
              required
            />
          </div>
        </div>

        <div className="d-flex flex-wrap gap-2">
          <button type="submit" className="btn btn-primary">
            {saving ? 'Сохранение…' : pet ? 'Сохранить изменения' : 'Добавить'}
          </button>
          <button type="button" className="btn btn-outline-secondary" onClick={onCancel}>
            Отмена
          </button>
        </div>
      </fieldset>
    </form>
  );
}