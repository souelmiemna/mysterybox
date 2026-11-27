import { Link } from 'react-router-dom';
import { socialService } from '../services/socialService';
import { errorMessage } from '../services/api';
import useFetch from '../hooks/useFetch';
import CaseCard from '../components/cases/CaseCard';
import Loader from '../components/common/Loader';
import ErrorBox from '../components/common/ErrorBox';
import EmptyState from '../components/common/EmptyState';
import { useToast } from '../context/ToastContext';

export default function FavoritesPage() {
  const toast = useToast();
  const { data, setData, loading, error, reload } = useFetch(() => socialService.favorites(), []);

  const remove = async (item) => {
    try {
      await socialService.removeFavorite(item.id);
      setData((list) => list.filter((c) => c.id !== item.id));
      toast.success('Removed from favorites');
    } catch (e) {
      toast.error(errorMessage(e));
    }
  };

  return (
    <div className="container page">
      <p className="eyebrow">Your shelf</p>
      <h1 className="page-title">Favorite cases</h1>
      {loading && <Loader />}
      {error && <ErrorBox message={error.message} onRetry={reload} />}
      {data && data.length === 0 && (
        <EmptyState
          title="No favorites yet"
          action={<Link to="/cases" className="btn btn-primary btn-sm">Browse cases</Link>}
        >
          Tap the heart on a case to keep it close.
        </EmptyState>
      )}
      {data && data.length > 0 && (
        <div className="grid grid-3">
          {data.map((c) => <CaseCard key={c.id} item={c} onToggleFavorite={remove} />)}
        </div>
      )}
    </div>
  );
}
