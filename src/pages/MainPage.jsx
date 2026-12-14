import styles from './Main.module.css';
import { Link } from 'react-router-dom';
import { useEffect, useRef, useState } from 'react';
import { useSelector } from 'react-redux';
import { getCurrentUserSync } from '../modules/auth.js';
import useWeather from '../context/useWeather.js';
import Spinner from '../components/Spinner.jsx';
import ErrorMessage from '../components/ErrorMessage.jsx';
import EmptyState from '../components/EmptyState.jsx';

export default function Main() {
  const pageRef = useRef(null);
  const submissions = useSelector((state) => state.city.submissions);
  const panicAlert = useSelector((state) => state.city.panicActive);
  const { weather, loading: weatherLoading, error: weatherError, retry: weatherRetry } = useWeather();
  const user = getCurrentUserSync();
  const [safetyIndex, setSafetyIndex] = useState(94);
  const [greenScore, setGreenScore] = useState(96);
  const [trafficLevel, setTrafficLevel] = useState(32);
  const [aqi, setAqi] = useState(72);
  const visibleSubmissions = submissions.filter((submission) => {
    if (user?.username === 'mayor') return true;
    if (user?.username === 'police') {
      return (
        submission.source.includes('FIR') ||
        submission.source.includes('Bribery') ||
        submission.source === 'Security'
      );
    }
    if (user?.username === 'restaurant') return submission.source === 'Food Review';
    return false;
  });

  // Animate stat numbers on mount
  useEffect(() => {
    const animateValue = (setter, target, duration = 1500) => {
      const start = 0;
      const startTime = performance.now();
      const animate = (currentTime) => {
        const elapsed = currentTime - startTime;
        const progress = Math.min(elapsed / duration, 1);
        const eased = 1 - Math.pow(1 - progress, 3); // ease-out cubic
        setter(Math.round(start + (target - start) * eased));
        if (progress < 1) requestAnimationFrame(animate);
      };
      requestAnimationFrame(animate);
    };
    animateValue(setSafetyIndex, 75);
    animateValue(setGreenScore, 80);
    animateValue(setTrafficLevel, 15);
    animateValue(setAqi, 72);
  }, []);

  useEffect(() => {
    const page = pageRef.current;
    if (!page) return;

    const observer =
      typeof IntersectionObserver === 'undefined'
        ? null
        : new IntersectionObserver(
            (entries) => {
              entries.forEach((entry) => {
                if (entry.isIntersecting) {
                  entry.target.style.opacity = '1';
                  entry.target.style.transform = 'translateY(0px)';
                  observer.unobserve(entry.target);
                }
              });
            },
            { threshold: 0.15 },
          );

    const cards = page.querySelectorAll(
      '.card,.dept,.stat-card,.service,.event-card,.emergency',
    );
    cards.forEach((card) => {
      if (!observer) return;
      card.style.opacity = '0';
      card.style.transform = 'translateY(50px)';
      card.style.transition = '.8s';
      observer.observe(card);
    });

    return () => {
      observer?.disconnect();
    };
  }, []);

  return (
    <div className={styles.mainPage} ref={pageRef}>
      {panicAlert && (
        <div className={styles.panicAlert} role="alert">
          🚨 Security panic mode was activated. Emergency services have been alerted.
        </div>
      )}
      <section className={styles.hero}>
        <div className="container">
          <div className={styles.heroGrid}>
            <div className={`${styles.card} card ${styles.welcome}`}>
              <div className={styles.tag}>SMART • SAFE • SUSTAINABLE</div>
              <h1>
                Welcome to
                <span> Oakridge </span>
                Smart City
              </h1>
              <p>
                Discover a city where innovation meets sustainability. Explore smart governance,
                healthcare, education, tourism, food services and public safety through one
                integrated digital platform.
              </p>
              <div className={styles.buttons}>
                <a href="#main" className={`${styles.btn} primary ${styles.primary}`}>
                  Explore City
                </a>
                {/* <a href="#" className={`${styles.btn} ${styles.secondary}`}>Learn More</a> */}
              </div>
            </div>
            <div className={`${styles.card} card ${styles.mayor}`}>
              <img src="mayor.jpg" alt="Mayor" />
              <h2>Himanshi</h2>
              <h4>Mayor of Oakridge</h4>
              <p className={styles.quote}>
                "Working together to build a smarter, cleaner, and safer tomorrow—because every
                citizen deserves a world that stands strong."
              </p>
              <div className={styles.miniStats}>
                <div className={styles.mini}>
                  <p>Population</p>
                  <span>1.8M</span>
                </div>
                <div className={styles.mini}>
                  <p>Safety Index</p>
                  <span>94%</span>
                </div>
                <div className={styles.mini}>
                  <p>Green Score</p>
                  <span>96%</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
      <section className={`${styles.dashboard} dashboard`} id="main">
        <div className="container">
          <h2 className={styles.sectionTitle}>City Dashboard</h2>
          <div className={styles.statsGrid}>
            <div className={`${styles.statCard} stat-card ${styles.blue}`}>
              <div className={styles.icon}>👥</div>
              <h1>12.3M</h1>
              <p>Population</p>
            </div>
            <div className={`${styles.statCard} stat-card ${styles.green}`}>
              <div className={styles.icon}>🛡️</div>
              <h1>{safetyIndex}%</h1>
              <p>Safety Index</p>
            </div>
            <div className={`${styles.statCard} stat-card ${styles.orange}`}>
              <div className={styles.icon}>🌿</div>
              <h1>{greenScore}%</h1>
              <p>Green Score</p>
            </div>
            <div className={`${styles.statCard} stat-card ${styles.yellow}`}>
              <div className={styles.icon}>🌤️</div>
              <h1>{aqi}</h1>
              <p>AQI</p>
            </div>
            <div className={`${styles.statCard} stat-card ${styles.purple}`}>
              <div className={styles.icon}>🚦</div>
              <h1>{trafficLevel}%</h1>
              <p>Traffic</p>
            </div>
          </div>
          <div className={styles.newsWeather}>
            <div className={`${styles.card} card ${styles.news}`}>
              <h2>Live Updates</h2>
              <div id="news-container" className={styles.newsContainer}>
                <ul>
                  <li>New Metro Line Phase-II inaugurated.</li>
                  <li>Free Health Camp this Sunday.</li>
                  <li>Smart Parking System launched downtown.</li>
                  <li>Education Scholarship Portal now open.</li>
                  <li>Tourism Festival begins next week.</li>
                  <li>New EV charging hubs completed in 12 neighborhoods.</li>
                  <li>City library extends hours for summer study.</li>
                  <li>Smart waste bins now live across central districts.</li>
                  <li>Night market returns with local artisans.</li>
                  <li>Water conservation app hits 100k downloads.</li>
                  <li>City safety camera network expands to 30 new junctions.</li>
                  <li>Urban garden plots available for residents.</li>
                  <li>Solar streetlights activated in West Oakridge.</li>
                  <li>Stand user sighted near downtown murals.</li>
                  <li>Stone Ocean art installation opens by the river.</li>
                </ul>
              </div>
            </div>
            <div className={`${styles.card} card ${styles.weather}`}>
              <h2>
                <span className={styles.weatherIcon}>☀</span>
                Live Weather
              </h2>
              <div className={styles.weatherBox}>
                {weatherLoading && (
                  <div className={styles.weatherLoading}>
                    <Spinner variant="weather" />
                    <p>Fetching Rajpura weather...</p>
                  </div>
                )}
                {weatherError && <ErrorMessage message={weatherError} onRetry={weatherRetry} />}
                {weather && (
                  <>
                    <div className={`${styles.temp} temp changeTemp`}>
                      <span className={styles.tempValue}>{weather.temperatureC}°</span>
                      <span className={styles.tempUnit}>C</span>
                    </div>
                    <div className={styles.weatherMain}>
                      <div className={styles.conditionBadge}>
                        <img
                          src={weather.iconUrl}
                          alt={weather.condition}
                          className={styles.conditionIcon}
                        />
                        <span className={styles.conditionText}>{weather.condition}</span>
                      </div>
                      <p className={styles.cityName}>{weather.city}</p>
                    </div>
                    <div className={styles.weatherDetails}>
                      <div className={styles.detailItem}>
                        <span className={styles.detailIcon}>💧</span>
                        <span className={styles.detailLabel}>Humidity</span>
                        <span className={styles.detailValue}>{weather.humidity}%</span>
                      </div>
                      <div className={styles.detailItem}>
                        <span className={styles.detailIcon}>💨</span>
                        <span className={styles.detailLabel}>Wind</span>
                        <span className={styles.detailValue}>{weather.windKph} km/h</span>
                      </div>
                      <div className={styles.detailItem}>
                        <span className={styles.detailIcon}>👁</span>
                        <span className={styles.detailLabel}>Visibility</span>
                        <span className={styles.detailValue}>{weather.visibilityKm ?? '--'} km</span>
                      </div>
                    </div>
                  </>
                )}
              </div>
            </div>
          </div>
          {user?.username !== 'citizen' && (
            <div className={`${styles.card} card ${styles.complaints}`}>
              <h2>Recent Submissions</h2>
              {visibleSubmissions.length === 0 ? (
                <EmptyState message="No complaints submitted yet." icon="📋" />
              ) : (
                <ul>
                  {visibleSubmissions.map((submission) => (
                    <li key={submission.id}>
                      <strong>{submission.source}</strong>
                      <span>{submission.text}</span>
                    </li>
                  ))}
                </ul>
              )}
            </div>
          )}
        </div>
      </section>
      <section className={styles.extras}>
        <div className="container">
          <h2 className={styles.sectionTitle}>Quick Services</h2>
          <div className={styles.services}>
            <Link style={{ color: 'inherit', 'text-decoration': 'none' }} to="/food#complaint">
              <div className={`${styles.service} service`}>
                <h2>🍕</h2>
                <p>File a food complaint</p>
              </div>
            </Link>
            <Link style={{ color: 'inherit', 'text-decoration': 'none' }} to="/health#vac">
              <div className={`${styles.service} service`}>
                <h2>💉</h2>
                <p>Book Vaccination Appointment</p>
              </div>
            </Link>
            <Link style={{ color: 'inherit', 'text-decoration': 'none' }} to="/tourism">
              <div className={`${styles.service} service`}>
                <h2>🚆</h2>
                <p>Plan Your Next Trip</p>
              </div>
            </Link>
            <Link style={{ color: 'inherit', 'text-decoration': 'none' }} to="/education">
              <div className={`${styles.service} service`}>
                <h2>🎓</h2>
                <p>Education</p>
              </div>
            </Link>
            <Link style={{ color: 'inherit', 'text-decoration': 'none' }} to="/security">
              <div className={`${styles.service} service`}>
                <h2>🛡️</h2>
                <p>Security</p>
              </div>
            </Link>
            <Link style={{ color: 'inherit', 'text-decoration': 'none' }} to="/health">
              <div className={`${styles.service} service`}>
                <h2>🩺</h2>
                <p>Health</p>
              </div>
            </Link>
          </div>
        </div>
      </section>
    </div>
  );
}
