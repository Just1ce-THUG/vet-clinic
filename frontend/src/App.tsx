import { useState } from 'react';
import PetsPage from './features/pets/PetsPage';

import VetsPage from './features/vets/VetsPage';

type Page = 'pets' | 'vets';

export default function App() {
  const [page, setPage] = useState<Page>('pets');

  return (
    <main className="container py-4 py-md-5">
        <h1 className="mb-4">Ветеринарная клиника</h1>
      <nav className="nav nav-pills gap-2 mb-4" aria-label="Разделы клиники">
        <button
          type="button"
          className={page === 'pets' ? 'nav-link active' : 'nav-link'}
          aria-current={page === 'pets' ? 'page' : undefined}
          onClick={() => setPage('pets')}
        >
          Питомцы
        </button>
        <button
          type="button"
          className={page === 'vets' ? 'nav-link active' : 'nav-link'}
          aria-current={page === 'vets' ? 'page' : undefined}
          onClick={() => setPage('vets')}
        >
          Ветеринары
        </button>
      </nav>
      {page === 'pets' ? <PetsPage /> : <VetsPage />}
    </main>
  );
}
