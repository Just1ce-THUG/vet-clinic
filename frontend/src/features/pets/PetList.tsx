import type { Pet } from '../../api/pets';

type PetListProps = {
  pets: Pet[];
  onEdit: (pet: Pet) => void;
  onShowHistory: (pet: Pet) => void;
  onDelete: (pet: Pet) => void;
  deletingPetId: number | null;
};

export default function PetList({ pets, onEdit, onShowHistory, onDelete, deletingPetId }: PetListProps) {
  if (pets.length === 0) {
    return <p className="text-body-secondary mb-0">Питомцев пока нет.</p>;
  }

  return (
    <div className="table-responsive rounded-3">
      <table className="table table-hover align-middle mb-0" aria-label="Список питомцев">
        <thead>
          <tr>
            <th scope="col">ID</th>
            <th scope="col">Кличка</th>
            <th scope="col">Вид</th>
            <th scope="col" className="text-end">Действия</th>
          </tr>
        </thead>
        <tbody>
          {pets.map((pet) => (
            <tr key={pet.id}>
              <td>{pet.id}</td>
              <td>{pet.name}</td>
              <td>{pet.kind}</td>
              <td className="text-end">
                <div className="d-flex flex-wrap justify-content-end gap-2">
                  <button
                    type="button"
                    className="btn btn-sm btn-outline-secondary"
                    aria-label={`Медицинская история питомца ${pet.name}, ID ${pet.id}`}
                    onClick={() => onShowHistory(pet)}
                  >
                    История
                  </button>
                  <button
                    type="button"
                    className="btn btn-sm btn-outline-primary"
                    aria-label={`Изменить питомца ${pet.name}, ID ${pet.id}`}
                    disabled={deletingPetId === pet.id}
                    onClick={() => onEdit(pet)}
                  >
                    Изменить
                  </button>
                  <button
                    type="button"
                    className="btn btn-sm btn-outline-danger"
                    aria-label={`Удалить питомца ${pet.name}, ID ${pet.id}`}
                    disabled={deletingPetId !== null}
                    onClick={() => onDelete(pet)}
                  >
                    {deletingPetId === pet.id ? 'Удаление…' : 'Удалить'}
                  </button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
