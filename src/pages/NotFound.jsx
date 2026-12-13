// 404 page for unknown routes
import { Link } from 'react-router-dom';
import styles from './NotFound.module.css';

export default function NotFound() {
  return (
    <main className={styles.notFound} role="main">
      <h1>404</h1>
      <h2>Page not found</h2>
      <p>The page you're looking for doesn't exist or has been moved.</p>
      <Link to="/" className={styles.homeLink}>
        ← Back to Home
      </Link>
    </main>
  );
}