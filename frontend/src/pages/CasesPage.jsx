import { useEffect, useState } from 'react';
import { caseService } from '../services/caseService';
import { socialService } from '../services/socialService';
import { errorMessage } from '../services/api';
import useFetch from '../hooks/useFetch';
import CaseCard from '../components/cases/CaseCard';
import Loader from '../components/common/Loader';
import ErrorBox from '../components/common/ErrorBox';
import EmptyState from '../components/common/EmptyState';
import { CATEGORIES, DIFFICULTIES, label } from '../utils/format';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

const PAGE_SIZE = 6;

export default function CasesPage() {
  const { user } = useAuth();
  const toast = useToast();
  const [search, setSearch] = useState('');
  const [debounced, setDebounced] = useState('');
  const [category, setCategory] = useState('');
  const [difficulty, setDifficulty] = useState('');
  const [sort, setSort] = useState('newest');
  const [status, setStatus] = useState('');
  const [page, setPage] = useState(1);

  // wait 300 ms after typing before calling the API
  useEffect(() => {
    const t = setTimeout(() => setDebounced(search), 300);
    return () => clearTimeout(t);
  }, [search]);

  const { data, setData, loading, error, reload } = useFetch(
    () => caseService.list({ search: debounced || undefined, category: category || undefined, difficulty: difficulty || undefined, sort }),
    [debounced, category, difficulty, sort, user?.id]
  );

  useEffect(() => setPage(1), [debounced, category, difficulty, sort, status]);

  const toggleFavorite = async (item) => {
    try {
      if (item.favorite) await socialService.removeFavorite(item.id);
      else await socialService.addFavorite(item.id);
      setData((list) => list.map((c) => (c.id === item.id ? { ...c, favorite: !c.favorite } : c)));
      toast.success(item.favorite ? 'Removed from favorites' : 'Saved to favorites');
    } catch (e) {
      toast.error(errorMessage(e));
    }
  };

  // The "status" filter (unopened / in progress / closed) is applied here because it depends on the logged-in user.
  const filtered = (data || []).filter((c) => !status || (c.progressStatus || 'NOT_STARTED') === status);
  const pages = Math.max(1, Math.ceil(filtered.length / PAGE_SIZE));
  const visible = filtered.slice((page - 1) * PAGE_SIZE, page * PAGE_SIZE);

  return (
    <div className="container page">
      <p className="eyebrow">The Archive</p>
      <h1 className="page-title">Case Explorer</h1>

      <div className="filters paper-dark">
        <input className="filter-search" placeholder="Search a case..." value={search} onChange={(e) => setSearch(e.target.value)} aria-label="Search" />
        <select value={category} onChange={(e) => setCategory(e.target.value)} aria-label="Category">
          <option value="">All categories</option>
          {CATEGORIES.map((c) => <option key={c} value={c}>{label(c)}</option>)}
        </select>
        <select value={difficulty} onChange={(e) => setDifficulty(e.target.value)} aria-label="Difficulty">
          <option value="">All difficulties</option>
          {DIFFICULTIES.map((d) => <option key={d} value={d}>{label(d)}</option>)}
        </select>
        {user && (
          <select value={status} onChange={(e) => setStatus(e.target.value)} aria-label="Status">
            <option value="">All statuses</option>
            <option value="NOT_STARTED">Unopened</option>
            <option value="IN_PROGRESS">Under investigation</option>
            <option value="COMPLETED">Closed</option>
          </select>
        )}
        <select value={sort} onChange={(e) => setSort(e.target.value)} aria-label="Sort">
          <option value="newest">Newest first</option>
          <option value="title">Title A-Z</option>
          <option value="difficulty">Difficulty</option>
          <option value="duration">Duration</option>
        </select>
      </div>

      {loading && <Loader />}
      {error && <ErrorBox message={error.message} onRetry={reload} />}
      {!loading && !error && filtered.length === 0 && (
        <EmptyState title="No case matches your search">Try removing a filter or searching another word.</EmptyState>
      )}
      {!loading && !error && filtered.length > 0 && (
        <>
          <div className="grid grid-3">
            {visible.map((c) => <CaseCard key={c.id} item={c} onToggleFavorite={toggleFavorite} />)}
          </div>
          {pages > 1 && (
            <div className="pagination">
              <button className="btn btn-ghost btn-sm" disabled={page === 1} onClick={() => setPage(page - 1)}>← Previous</button>
              <span>Page {page} / {pages}</span>
              <button className="btn btn-ghost btn-sm" disabled={page === pages} onClick={() => setPage(page + 1)}>Next →</button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
