// Jobs data hook using shared useFetch with search, filter, and pagination
import { useState, useMemo, useEffect, useCallback } from 'react';
import useFetch from './useFetch.js';

async function fetchJobs(signal) {
  const response = await fetch('https://remotive.com/api/remote-jobs', { signal });
  if (!response.ok) throw new Error(`HTTP ${response.status}`);
  const data = await response.json();
  return Array.isArray(data.jobs) ? data.jobs : [];
}

const ITEMS_PER_PAGE = 10;

export default function useJobs() {
  const { data: allJobs = [], loading, error, retry } = useFetch(fetchJobs, []);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('all');
  const [currentPage, setCurrentPage] = useState(1);

  // Extract unique categories from jobs
  const categories = useMemo(() => {
    const cats = new Set(allJobs.map((job) => job.category).filter(Boolean));
    return ['all', ...Array.from(cats).sort()];
  }, [allJobs]);

  // Filter and search jobs
  const filteredJobs = useMemo(() => {
    const query = searchQuery.trim().toLowerCase();
    return allJobs.filter((job) => {
      const matchesCategory = selectedCategory === 'all' || job.category === selectedCategory;
      const matchesSearch =
        !query ||
        job.title?.toLowerCase().includes(query) ||
        job.company_name?.toLowerCase().includes(query) ||
        job.category?.toLowerCase().includes(query) ||
        job.candidate_required_location?.toLowerCase().includes(query);
      return matchesCategory && matchesSearch;
    });
  }, [allJobs, searchQuery, selectedCategory]);

  // Reset to page 1 when filters change
  useEffect(() => {
    setCurrentPage(1);
  }, [searchQuery, selectedCategory]);

  // Pagination
  const totalPages = Math.ceil(filteredJobs.length / ITEMS_PER_PAGE) || 1;
  const paginatedJobs = useMemo(() => {
    const start = (currentPage - 1) * ITEMS_PER_PAGE;
    return filteredJobs.slice(start, start + ITEMS_PER_PAGE);
  }, [filteredJobs, currentPage]);

  const goToPage = useCallback((page) => {
    setCurrentPage(Math.max(1, Math.min(page, totalPages)));
  }, [totalPages]);

  const nextPage = useCallback(() => goToPage(currentPage + 1), [currentPage, goToPage]);
  const prevPage = useCallback(() => goToPage(currentPage - 1), [currentPage, goToPage]);

  return {
    jobs: paginatedJobs,
    allJobsCount: filteredJobs.length,
    loading,
    error,
    retry,
    // Search
    searchQuery,
    setSearchQuery,
    // Category filter
    categories,
    selectedCategory,
    setSelectedCategory,
    // Pagination
    currentPage,
    totalPages,
    goToPage,
    nextPage,
    prevPage,
    hasNext: currentPage < totalPages,
    hasPrev: currentPage > 1,
  };
}