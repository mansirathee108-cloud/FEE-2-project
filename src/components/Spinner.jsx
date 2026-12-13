// CSS-only shimmer skeleton with card and list-row variants
import styles from './Spinner.module.css';

export function Spinner({ variant = 'card' }) {
  return (
    <div className={styles[`skeleton${variant.charAt(0).toUpperCase() + variant.slice(1)}`]} aria-busy="true" role="status" aria-label="Loading...">
      {variant === 'card' && (
        <>
          <div className={styles.shimmerLine} style={{ height: '120px', borderRadius: '12px' }} />
          <div className={styles.shimmerLine} style={{ height: '16px', width: '60%', marginTop: '12px' }} />
          <div className={styles.shimmerLine} style={{ height: '14px', width: '40%', marginTop: '8px' }} />
          <div className={styles.shimmerLine} style={{ height: '14px', width: '80%', marginTop: '8px' }} />
        </>
      )}
      {variant === 'list-row' && (
        <>
          <div className={styles.shimmerLine} style={{ height: '20px', width: '50%' }} />
          <div className={styles.shimmerLine} style={{ height: '14px', width: '70%', marginTop: '6px' }} />
          <div className={styles.shimmerLine} style={{ height: '14px', width: '40%', marginTop: '6px' }} />
        </>
      )}
      {variant === 'stat' && (
        <>
          <div className={styles.shimmerLine} style={{ height: '36px', width: '80px', borderRadius: '8px' }} />
          <div className={styles.shimmerLine} style={{ height: '12px', width: '60px', marginTop: '6px', borderRadius: '4px' }} />
        </>
      )}
      {variant === 'weather' && (
        <>
          <div className={styles.shimmerLine} style={{ height: '48px', width: '48px', borderRadius: '50%' }} />
          <div className={styles.shimmerLine} style={{ height: '14px', width: '80px', marginTop: '8px', borderRadius: '4px' }} />
          <div className={styles.shimmerLine} style={{ height: '12px', width: '60px', marginTop: '6px', borderRadius: '4px' }} />
        </>
      )}
    </div>
  );
}

export default Spinner;