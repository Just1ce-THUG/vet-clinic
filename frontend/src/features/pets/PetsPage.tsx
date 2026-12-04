import { useEffect, useState } from 'react';
import { createPet, deletePet, getPets, updatePet } from '../../api/pets';
import type { Pet, PetInput } from '../../api/pets';
import PetForm from './PetForm';
import PetList from './PetList';
import PetHistory from './PetHistory';

type PetEditor = { mode: 'create' } | { mode: 'edit'; pet: Pet };

export default function PetsPage() {
  const [pets, setPets] = useState<Pet[]>([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState('');
  const [loadAttempt, setLoadAttempt] = useState(0);
  const [editor, setEditor] = useState<PetEditor | null>(null);
  const [historyPet, setHistoryPet] = useState<Pet | null>(null);
  const [deletingPetId, setDeletingPetId] = useState<number | null>(null);
  const [deleteError, setDeleteError] = useState('');

  useEffect(() => {
    const controller = new AbortController();

    async function loadPets() {
      try {
        const data = await getPets(controller.signal);
        if (!controller.signal.aborted) {
          setPets(data);
        }
      } catch (error) {
        if (!controller.signal.aborted) {
          setLoadError(error instanceof Error ? error.message : 'Не удалось загрузить питомцев.');
        }
      } finally {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    }

    void loadPets();

    // Отменяем запрос при уходе со страницы или при повторной загрузке.
    return () => controller.abort();
  }, [loadAttempt]);

  function retryLoad() {
    setLoadError('');
    setLoading(true);
    setLoadAttempt((attempt) => attempt + 1);
  }

  async function savePet(input: PetInput) {
    if (!editor) {
      return;
    }

    if (editor.mode === 'create') {
      const savedPet = await createPet(input);
      setPets((current) => [...current, savedPet]);
    } else {
      const savedPet = await updatePet(editor.pet.id, input);
      setPets((current) => current.map((pet) => pet.id === savedPet.id ? savedPet : pet));
    }

    setEditor(null);
  }

  async function handleDeletePet(pet: Pet) {
    if (deletingPetId !== null || !window.confirm(`Удалить питомца «${pet.name}» и его медицинскую историю?`)) {
      return;
    }

    setDeletingPetId(pet.id);
    setDeleteError('');
    try {
      await deletePet(pet.id);
      // Убираем строку только после ответа сервера.
      setPets((current) => current.filter((item) => item.id !== pet.id));
      setHistoryPet((current) => current?.id === pet.id ? null : current);
    } catch (error) {
      setDeleteError(error instanceof Error ? error.message : 'Не удалось удалить питомца.');
    } finally {
      setDeletingPetId(null);
    }
  }

  return (
    <section aria-labelledby="pets-title">
      <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
        <h2 className="h4 mb-0" id="pets-title">Питомцы</h2>
        {!loading && !loadError && !editor && (
          <button type="button" className="btn btn-primary" onClick={() => {
            setHistoryPet(null);
            setEditor({ mode: 'create' });
          }}>
            Добавить питомца
          </button>
        )}
      </div>

      {loading && <p role="status">Загрузка питомцев…</p>}
      {deleteError && <p className="alert alert-danger" role="alert">{deleteError}</p>}

      {loadError && (
        <div className="alert alert-danger">
          <p role="alert">{loadError}</p>
          <button type="button" className="btn btn-outline-danger" onClick={retryLoad}>
            Повторить
          </button>
        </div>
      )}

      {editor ? (
        <PetForm
          pet={editor.mode === 'edit' ? editor.pet : null}
          onSave={savePet}
          onCancel={() => setEditor(null)}
        />
      ) : !loading && !loadError && (
        <>
          <PetList
            pets={pets}
            onDelete={handleDeletePet}
            deletingPetId={deletingPetId}
            onEdit={(pet) => {
              setHistoryPet(null);
              setEditor({ mode: 'edit', pet });
            }}
            onShowHistory={(pet) => setHistoryPet(historyPet?.id === pet.id ? null : pet)}
          />
          {historyPet && (
            <PetHistory key={historyPet.id} pet={historyPet} onClose={() => setHistoryPet(null)} />
          )}
        </>
      )}
    </section>
  );
}
