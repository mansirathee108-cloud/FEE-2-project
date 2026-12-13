import { memo, useCallback } from 'react';
import useJobs from '../hooks/jobs.js';
import styles from './Jobs.module.css';
import Spinner from '../components/Spinner.jsx';
import ErrorMessage from '../components/ErrorMessage.jsx';
import EmptyState from '../components/EmptyState.jsx';
import FormField from '../components/FormField.jsx';

// Memoized job item - only re-renders when its specific job data changes
const JobItem = memo(function JobItem({ job }) {
  const key = job.id ?? job.url ?? `${job.title}-${job.company_name}`;
  return (
    <li className={styles.item} key={key}>
      <h2>
        <a href={job.url} target="_blank" rel="noreferrer">
          {job.title}
        </a>
      </h2>
      <p>{job.company_name}</p>
      {job.category && <p className={styles.category}>{job.category}</p>}
      {job.candidate_required_location && <p>{job.candidate_required_location}</p>}
    </li>
  );
});

export default function Jobs() {
  const {
    jobs,
    allJobsCount,
    loading,
    error,
    retry,
    searchQuery,
    setSearchQuery,
    categories,
    selectedCategory,
    setSelectedCategory,
    currentPage,
    totalPages,
    nextPage,
    prevPage,
    hasNext,
    hasPrev,
  } = useJobs();

  // Stable handlers - avoid recreating on every render
  const handleSearch = useCallback((e) => setSearchQuery(e.target.value), [setSearchQuery]);
  const handleCategory = useCallback((e) => setSelectedCategory(e.target.value), [setSelectedCategory]);

  return (
    <main className={styles.page}>
      <h1>Remote jobs</h1>

      {/* Search and Filter */}
      <div className={styles.controls}>
        <FormField
          id="jobSearch"
          label="Search jobs"
          type="search"
          placeholder="Search by title, company, category, location..."
          value={searchQuery}
          onChange={handleSearch}
          className={styles.searchInput}
        />
        <FormField
          id="jobCategory"
          label="Category"
          as="select"
          value={selectedCategory}
          onChange={handleCategory}
          className={styles.categorySelect}
        >
          {categories.map((cat) => (
            <option key={cat} value={cat}>
              {cat === 'all' ? 'All categories' : cat}
            </option>
          ))}
        </FormField>
      </div>

      {loading && <Spinner variant="list-row" />}
      {error && <ErrorMessage message={`Job listings are unavailable: ${error}`} onRetry={retry} />}
      {!loading && !error && jobs.length === 0 && <EmptyState message="No job listings match your filters." icon="💼" />}

      <ul className={styles.list}>
        {jobs.map((job) => (
          <JobItem key={job.id ?? job.url ?? `${job.title}-${job.company_name}`} job={job} />
        ))}
      </ul>

      {/* Pagination */}
      {totalPages > 1 && (
        <nav className={styles.pagination} aria-label="Job listings pagination">
          <button className={styles.pageBtn} onClick={prevPage} disabled={!hasPrev} aria-label="Previous page">
            ← Prev
          </button>
          <span className={styles.pageInfo} aria-live="polite">
            Page {currentPage} of {totalPages} ({allJobsCount} jobs)
          </span>
          <button className={styles.pageBtn} onClick={nextPage} disabled={!hasNext} aria-label="Next page">
            Next →
          </button>
        </nav>
      )}
    </main>
  );
}