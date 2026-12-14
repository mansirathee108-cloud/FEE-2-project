import { useCallback, useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { config } from '../config.js';
import { resolveLocation } from '../store/locationSlice.js';
import { WeatherContext } from './weatherContext.js';

export function WeatherProvider({ children }) {
  const dispatch = useDispatch();
  const coordinates = useSelector((state) => state.location.coordinates);
  const locationStatus = useSelector((state) => state.location.status);
  const locationError = useSelector((state) => state.location.error);
  const [weatherState, setWeatherState] = useState({ weather: null, status: 'loading', error: null });

  const loadWeather = useCallback(async (signal) => {
    if (!coordinates) {
      if (locationStatus === 'failed') {
        setWeatherState({
          weather: null,
          status: 'failed',
          error: locationError || 'Could not determine your location.',
        });
      } else {
        setWeatherState({ weather: null, status: 'loading', error: null });
      }
      return;
    }
    setWeatherState({ weather: null, status: 'loading', error: null });
    try {
      const response = await fetch(
        `https://api.openweathermap.org/data/2.5/weather?lat=${coordinates.lat}&lon=${coordinates.lon}&units=metric&appid=${config.weatherApiKey}`,
        { signal },
      );
      if (!response.ok) throw new Error('Weather is currently unavailable.');

      const data = await response.json();
      if (!data.weather?.[0] || !data.main) throw new Error('Weather data was incomplete.');

      setWeatherState({
        weather: {
          city: data.name,
          condition: data.weather[0].main,
          iconUrl: `https://openweathermap.org/img/wn/${data.weather[0].icon}.png`,
          temperatureC: Math.trunc(data.main.temp),
          humidity: data.main.humidity,
          windKph: Math.round((data.wind?.speed ?? 0) * 3.6),
          visibilityKm: data.visibility == null ? null : data.visibility / 1000,
        },
        status: 'succeeded',
        error: null,
      });
    } catch (error) {
      if (error.name !== 'AbortError') {
        setWeatherState({ weather: null, status: 'failed', error: error.message });
      }
    }
  }, [coordinates, locationError, locationStatus]);

  useEffect(() => {
    const controller = new AbortController();
    loadWeather(controller.signal);
    return () => controller.abort();
  }, [loadWeather]);

  const retry = useCallback(() => {
    if (!coordinates) {
      if (locationStatus !== 'loading') dispatch(resolveLocation());
      return;
    }
    const controller = new AbortController();
    loadWeather(controller.signal);
  }, [coordinates, dispatch, loadWeather, locationStatus]);

  const value = {
    weather: weatherState.weather,
    status: weatherState.status,
    error: weatherState.error,
    loading: weatherState.status === 'loading',
    retry,
  };

  return <WeatherContext.Provider value={value}>{children}</WeatherContext.Provider>;
}