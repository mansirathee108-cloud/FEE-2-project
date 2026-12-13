import { useState, useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';

import styles from './Security.module.css';
import { saveActivity, setPanicAlert, getPanicAlert } from '../modules/storage.js';
import { getCurrentUserSync, canAccess } from '../modules/auth.js';
import { panicModeSet } from '../store/citySlice.js';
import FormField from '../components/FormField.jsx';
import useSafetyIndex from '../hooks/safetyIndex.js';
import Spinner from '../components/Spinner.jsx';
import ErrorMessage from '../components/ErrorMessage.jsx';
import { useToast } from '../context/ToastContext.jsx';

export default function Security() {
  const user = getCurrentUserSync();
  const canControlPanic = canAccess(user, ['MAYOR', 'POLICE', 'mayor', 'police']);
  const canPublishReports = canAccess(user, ['MAYOR', 'POLICE', 'mayor', 'police']);
  const dispatch = useDispatch();
  const panicActive = useSelector((state) => state.city.panicActive);
  const { success, error: toastError } = useToast();

  const [firName, setFirName] = useState('');
  const [crime, setCrime] = useState('Theft');
  const [details, setDetails] = useState('');
  const [firLoading, setFirLoading] = useState(false);
  const [bribeText, setBribeText] = useState('');
  const [bribeLoading, setBribeLoading] = useState(false);

  const { data: safetyIndex, loading: safetyLoading, error: safetyError, retry: safetyRetry } = useSafetyIndex();

  // Load panic mode on mount
  useEffect(() => {
    getPanicAlert().then(active => {
      dispatch(panicModeSet(active));
    });
  }, [dispatch]);

  async function submitFIR(event) {
    event.preventDefault();
    setFirLoading(true);
    try {
      const text = `${firName} | ${crime} | ${details}`;
      const result = await saveActivity('FIR Report', text, 'complaint');
      if (result.success) {
        success(`FIR submitted for ${firName} (ID: ${result.submissionId})`);
        setFirName('');
        setDetails('');
      } else {
        toastError(`Error: ${result.error}`);
      }
    } catch {
      toastError('Failed to submit FIR.');
    }
    setFirLoading(false);
  }

  const alerts = [
    'Cyber Fraud Alert reported in Central Market Area.',
    'Vehicle theft reported near Riverside Parking Lot.',
    'Noise disturbance complaint in Green Park Colony.',
    'Suspicious vehicle detected near Metro Station.',
    'Night patrol increased in South Zone sectors.',
    'Traffic surveillance upgraded near City Mall.',
    'Online scam warning issued for fake banking links.',
  ];

  async function checkBribe(event) {
    event.preventDefault();
    setBribeLoading(true);
    try {
      const result = await saveActivity('Anti-Bribery Report', bribeText, 'complaint');
      if (result.success) {
        const text = bribeText.toLowerCase();
        if (text.includes('bribe')) {
          success('Anti-corruption department has received your report.');
        } else {
          success('Report submitted for review.');
        }
        setBribeText('');
      } else {
        toastError(`Error: ${result.error}`);
      }
    } catch {
      toastError('Failed to submit report.');
    }
    setBribeLoading(false);
  }

  async function panicMode() {
    if (!canControlPanic) {
      toastError('Only authorized personnel can perform this action.');
      return;
    }
    const nextState = !panicActive;

    try {
      const result = await setPanicAlert(nextState);
      if (result.success) {
        if (nextState) {
          success('🚨 Emergency Panic Mode Activated! Nearest police units alerted.');
        } else {
          success('Emergency Panic Mode Deactivated.');
          document.body.style.background = '';
        }
      } else {
        toastError(`Error: ${result.error}`);
      }
    } catch {
      toastError('Failed to toggle panic mode.');
    }
  }

  return (
    <div className={styles.securityPage}>
      <h1 className={styles.header}>
        <svg xmlns="http://www.w3.org/2000/svg" width="4rem" height="4rem" viewBox="0 0 48 48">
          <path d="M0 0h48v48H0z" fill="none" />
          <g fill="none" stroke-linejoin="round" stroke-width="4">
            <path
              fill="#2F88FF"
              stroke="#000"
              d="M6 9.25564L24.0086 4L42 9.25564V20.0337C42 31.3622 34.7502 41.4194 24.0026 45.0005C13.2521 41.4195 6 31.36 6 20.0287V9.25564Z"
            />
            <path stroke="#fff" stroke-linecap="round" d="M15 23L22 30L34 18" />
          </g>
        </svg>
        Security
      </h1>

      <div className={styles.grid}>
        <div className={styles.card}>
          <h2>👮 Police Headquarters</h2>

          <img
            src="https://images.unsplash.com/photo-1552664730-d307ca884978?auto=format&fit=crop&w=900&q=80"
            alt="Police headquarters"
          />

          <p className={styles.small}>
            Oakridge Smart Police Headquarters monitors city safety, cybercrime prevention,
            emergency response systems and smart surveillance across all sectors of the city.
          </p>
        </div>

        <div className={styles.card}>
          <h2>🚨 Emergency Helplines</h2>

          <div className={styles.helpline}>
            <p>
              <span className={styles.highlight}>Police Emergency:</span> 100
            </p>

            <p>
              <span className={styles.highlight}>National Emergency:</span> 112
            </p>

            <p>
              <span className={styles.highlight}>Women Helpline:</span> 1091
            </p>

            <p>
              <span className={styles.highlight}>Cyber Crime:</span> 1930
            </p>

            <p>
              <span className={styles.highlight}>Ambulance:</span> 108
            </p>
          </div>
        </div>

        {canPublishReports && (
          <div className={styles.card}>
            <h2>📝 FIR Complaint Form</h2>
            <form onSubmit={submitFIR}>
              <FormField
                id="name"
                label="Citizen name"
                value={firName}
                onChange={(event) => setFirName(event.target.value)}
                className={styles.input}
                minLength={2}
                maxLength={100}
                required
              />
              <FormField
                id="crime"
                label="Incident type"
                as="select"
                value={crime}
                onChange={(event) => setCrime(event.target.value)}
                className={styles.input}
                required
              >
                <option>Theft</option>
                <option>Cyber Crime</option>
                <option>Harassment</option>
                <option>Assault</option>
                <option>Fraud</option>
              </FormField>
              <FormField
                id="details"
                label="Incident details"
                as="textarea"
                rows="5"
                value={details}
                onChange={(event) => setDetails(event.target.value)}
                className={styles.input}
                minLength={5}
                maxLength={1000}
                required
              />
              <button className={styles.button} type="submit" disabled={firLoading}>
                {firLoading ? 'Submitting...' : 'Submit FIR'}
              </button>
            </form>
          </div>
        )}

        <div className={styles.card}>
          <h2>🚨 Live Crime Alerts</h2>
          <div className={styles.alertBox}>
            <div className={styles.alertTrack}>
              {alerts.map((alert, i) => (
                <p key={`a-${i}`} className={styles.alertLine}>
                  {alert}
                </p>
              ))}
              {/* duplicate the list so the loop is seamless */}
              {alerts.map((alert, i) => (
                <p key={`b-${i}`} className={styles.alertLine}>
                  {alert}
                </p>
              ))}
            </div>
          </div>
        </div>

        {canPublishReports && (
          <div className={styles.card}>
            <h2>💰 Anti-Bribery Monitoring</h2>

            <p className={styles.small}>
              Report bribery or corruption you've witnessed. All submissions are reviewed by the
              Anti-Corruption Cell and can be filed anonymously.
            </p>

            <div className={styles.bribeStats}>
              <div className={styles.bribeStatItem}>
                <span className={styles.bribeStatNumber}>212</span>
                <span className={styles.bribeStatLabel}>Reports This Month</span>
              </div>
              <div className={styles.bribeStatItem}>
                <span className={styles.bribeStatNumber}>89%</span>
                <span className={styles.bribeStatLabel}>Cases Reviewed</span>
              </div>
              <div className={styles.bribeStatItem}>
                <span className={styles.bribeStatNumber}>24h</span>
                <span className={styles.bribeStatLabel}>Avg Response Time</span>
              </div>
            </div>

            <div className={styles.bribeFootnote}>
              🔒 Your identity is kept confidential unless you choose to share it.
            </div>
            <form onSubmit={checkBribe}>
              <FormField
                id="bribeText"
                label="Incident details"
                as="textarea"
                rows="5"
                minLength={5}
                maxLength={1000}
                placeholder="Describe the incident: who, where, and when it occurred"
                value={bribeText}
                onChange={(event) => setBribeText(event.target.value)}
                className={styles.input}
                required
              />
              <button className={styles.button} type="submit" disabled={bribeLoading}>
                {bribeLoading ? 'Submitting...' : 'Submit Report'}
              </button>
            </form>
          </div>
        )}

        <div className={styles.card}>
          <h2>🛡️ City Safety Index</h2>

          <img
            src="https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=900&q=80"
            alt="City safety monitoring"
          />

          <p className={styles.small}>
            Current city safety score based on police response, crime control and surveillance
            efficiency.
          </p>

          {safetyLoading && <Spinner variant="stat" />}
          {safetyError && <ErrorMessage message={`Failed to load safety index: ${safetyError}`} onRetry={safetyRetry} />}
          {safetyIndex && (
            <div className={styles.result}>
              Safety Index: {safetyIndex.safetyScore}% {safetyIndex.status}
            </div>
          )}

          <button className={styles.panic} onClick={panicMode} disabled={!canControlPanic}>
            {panicActive ? '🟢 TURN OFF EMERGENCY PANIC MODE' : '🚨 ACTIVATE EMERGENCY PANIC MODE'}
          </button>
        </div>
      </div>
    </div>
  );
}