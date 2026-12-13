// Friendly empty state message
import styles from './EmptyState.module.css';

export default function EmptyState({ message, icon = '📭', children }) {
  return (
    <div className={styles.empty} role="status" aria-live="polite">
      <span className={styles.icon} aria-hidden="true">{icon}</span>
      <p className={styles.message}>{message || 'Nothing here yet.'}</p>
      {children}
    </div>
  );
}