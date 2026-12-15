import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useToast } from '../context/ToastContext.jsx';
import { config } from '../config.js';

export default function GoodbyeCruelWorld() {
  const navigate = useNavigate();
  const { success, error: toastError } = useToast();

  useEffect(() => {
    const deleteAll = async () => {
      try {
        const token = sessionStorage.getItem('oakridgeToken');
        if (!token) {
          toastError('Not authenticated');
          navigate('/');
          return;
        }

        const response = await fetch(`${config.apiBaseUrl}/submissions`, {
          method: 'DELETE',
          headers: {
            'Authorization': `Bearer ${token}`,
          },
        });
        const data = await response.json();
        if (data.success) {
          success(`Deleted ${data.deleted} submissions. Dashboard cleared.`);
        } else {
          toastError(data.error || 'Failed to delete submissions');
        }
      } catch (err) {
        toastError('Failed to delete submissions');
      } finally {
        navigate('/');
      }
    };

    deleteAll();
  }, [navigate, success, toastError]);

  return null;
}