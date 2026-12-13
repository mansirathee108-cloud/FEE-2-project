// Error display with retry button
import styles from './ErrorMessage.module.css';

export default function ErrorMessage({ message, onRetry, children }) {
  return (
    <div className={styles.error} role="alert" aria-live="polite">
      <p className={styles.message}>{message || 'Something went wrong. Please try again.'}</p>
      {onRetry && (
        <button className={styles.retryBtn} type="button" onClick={onRetry}>
          Retry
        </button>
      )}
      {children}
    </div>
  );
}