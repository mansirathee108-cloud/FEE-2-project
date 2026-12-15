import { lazy, Suspense, useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { BrowserRouter, Route, Routes, useLocation } from 'react-router-dom';
import { validateForm } from './api/validator.js';
import './App.css';
import ErrorBoundary from './components/ErrorBoundary.jsx';
import FormField from './components/FormField.jsx';
import { ToastProvider, useToast } from './context/ToastContext.jsx';
import { WeatherProvider } from './context/WeatherContext.jsx';
import { getCurrentUserSync, login, logout } from './modules/auth.js';
import Footer from './modules/Footer.jsx';
import Sidebar from './modules/Sidebar.jsx';
import { resolveLocation } from './store/locationSlice.js';
import Header from '/src/modules/Header.jsx';

const Main = lazy(() => import('./pages/MainPage.jsx'));
const Health = lazy(() => import('./pages/HealthPage.jsx'));
const Food = lazy(() => import('./pages/FoodPage.jsx'));
const Education = lazy(() => import('./pages/EducationPage.jsx'));
const Security = lazy(() => import('./pages/SecurityPage.jsx'));
const Tourism = lazy(() => import('./pages/TourismPage.jsx'));
const GoodbyeCruelWorld = lazy(() => import('./pages/GoodbyeCruelWorld.jsx'));
const NotFound = lazy(() => import('./pages/NotFound.jsx'));

function Login({ onLogin }) {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});
  const [loading, setLoading] = useState(false);

  async function submit(event) {
    event.preventDefault();
    setError('');
    setFieldErrors({});
    setLoading(true);

    try {
      const result = await validateForm({ username, password });

      if (!result.success) {
        // Collect field-specific errors
        const errors = {};
        result.results.forEach(r => {
          if (!r.valid) errors[r.field] = r.message;
        });
        setFieldErrors(errors);
        setError('Please fix the validation errors below.');
        return;
      }

      // If validation passes, proceed with existing login logic
      const user = login(username, password);
      if (!user) {
        setError('Incorrect username or password.');
        return;
      }
      onLogin(user);
    } catch {
      setError('Validation service unavailable. Please try again.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <main style={{ maxWidth: '420px', margin: '10vh auto', padding: '32px', textAlign: 'center' }}>
      <h1>Oakridge Smart City</h1>
      <p>Sign in to access city services.</p>
      <form onSubmit={submit} style={{ display: 'grid', gap: '12px' }}>
        <FormField
          id="login-username"
          label="Username"
          autoComplete="username"
          placeholder="Username"
          value={username}
          onChange={(event) => setUsername(event.target.value)}
          required
          error={fieldErrors.username}
        />
        <FormField
          id="login-password"
          label="Password"
          type="password"
          autoComplete="current-password"
          placeholder="Password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          required
          error={fieldErrors.password}
        />
        <button type="submit" disabled={loading}>
          {loading ? 'Validating...' : 'Sign in'}
        </button>
      </form>
      {error && <p role="alert" style={{ color: 'red' }}>{error}</p>}
      <small>Accounts: mayor, police, restaurant, citizen</small>
    </main>
  );
}

function App() {
  const [user, setUser] = useState(() => getCurrentUserSync());

  if (!user) {
    return <Login onLogin={setUser} />;
  }

  return (
    <ToastProvider>
      <BrowserRouter>
        <PageLayout
          user={user}
          onLogout={() => {
            logout();
            setUser(null);
          }}
        />
      </BrowserRouter>
    </ToastProvider>
  );
}

function PageLayout({ user, onLogout }) {
  const { pathname } = useLocation();
  const dispatch = useDispatch();
  const locationStatus = useSelector((state) => state.location.status);
  const { success } = useToast();

  useEffect(() => {
    if (locationStatus === 'idle') dispatch(resolveLocation());
  }, [dispatch, locationStatus]);

  useEffect(() => {
    const page =
      {
        '/': 'main',
        '/main': 'main',
        '/health': 'health',
        '/food': 'food',
        '/education': 'education',
        '/security': 'security',
        '/tourism': 'tourism',
        '/goodbyecruelworld': 'goodbyecruelworld',
      }[pathname] || 'main';

    document.body.dataset.page = page;

    return () => {
      delete document.body.dataset.page;
    };
  }, [pathname]);

  const handleLogout = () => {
    onLogout();
    success('Logged out successfully');
  };

  return (
    <WeatherProvider>
      <>
        <Header user={user} onLogout={handleLogout} />
        <ErrorBoundary>
          <Suspense fallback={<main aria-busy="true" className="route-loading" />}>
            <Routes>
              <Route path="/" element={<Main />} />
              <Route path="/health" element={<Health />} />
              <Route path="/food" element={<Food />} />
              <Route path="/education" element={<Education />} />
              <Route path="/tourism" element={<Tourism />} />
              <Route path="/security" element={<Security />} />
              <Route path="/goodbyecruelworld" element={<GoodbyeCruelWorld />} />
              <Route path="*" element={<NotFound />} />
            </Routes>
          </Suspense>
        </ErrorBoundary>
        <Footer />
        <Sidebar />
      </>
    </WeatherProvider>
  );
}

export default App;
