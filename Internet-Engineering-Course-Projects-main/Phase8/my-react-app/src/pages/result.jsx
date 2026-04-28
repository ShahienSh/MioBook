import React, { useState, useEffect } from 'react';
import { useLocation } from 'react-router-dom';
import logo from '../Static/images/logo.png';
import bookImage from '../Static/images/book-image.png';
import '../Static/css/bootstrap-5.3.3-dist/bootstrap.css';
import '../Static/css/filter.css';
import BookCard from '../components/BookCard';
import auth from '../utils/auth';

function SearchResults() {
  const location = useLocation();
  const searchParams = new URLSearchParams(location.search);
  let searchBy = searchParams.get('by') || 'author';
  const searchQuery = searchParams.get('query') || '';
  let searchKey = "name";
  if (searchBy === 'book') {
    searchKey = "title";
    searchBy = "title";
  }

  const [books, setBooks] = useState([]);
  const [filteredBooks, setFilteredBooks] = useState([]);
  const [isFilterOpen, setIsFilterOpen] = useState(false);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  const [filters, setFilters] = useState({
    title: '',
    author: '',
    genre: '',
    year: '',
    sortBy: '',
    order: '',
  });

  useEffect(() => {
    setIsLoading(true);
    const apiUrl = `/search/${searchBy}?${searchKey}=${encodeURIComponent(searchQuery)}`;

    auth.api.get(apiUrl)
      .then(response => {
        if (response.data.success === "true" && response.data.data?.books) {
          setBooks(response.data.data.books);
          setFilteredBooks(response.data.data.books); // Start with all books
        } else {
          setBooks([]);
          setFilteredBooks([]);
        }
      })
      .catch(err => {
        console.error('Error fetching books:', err);
        setError('Failed to load search results. Please try again.');
        setBooks([]);
        setFilteredBooks([]);
      })
      .finally(() => {
        setIsLoading(false);
      });
  }, [searchBy, searchQuery, searchKey]);

  const applyFilters = () => {
    let result = [...books];

    // Apply filter fields
    if (filters.title) {
      result = result.filter(book => book.title?.toLowerCase().includes(filters.title.toLowerCase()));
    }
    if (filters.author) {
      result = result.filter(book => book.author?.toLowerCase().includes(filters.author.toLowerCase()));
    }
    if (filters.genre) {
      result = result.filter(book => 
        book.genres?.some(genre => 
          genre.toLowerCase().includes(filters.genre.toLowerCase())
        )
      );
    }
    if (filters.year) {
      result = result.filter(book => String(book.year).includes(filters.year));
    }

    // Apply sorting
    if (filters.sortBy) {
      const key = filters.sortBy === 'rating' ? 'average' : 'reviews';
      result.sort((a, b) => {
        const aVal = a[key] || 0;
        const bVal = b[key] || 0;
        return filters.order === 'asc' ? aVal - bVal : bVal - aVal;
      });
    }

    setFilteredBooks(result);
    setIsFilterOpen(false);
  };

  return (
    <div className="search-results-page">
      {isFilterOpen && (
        <>
          <div className="filter-overlay" onClick={() => setIsFilterOpen(false)} />
          <div className="filter-sidebar">
            <div className="p-3">
              <h4>Filters</h4>

              <div className="mb-4">
                <label className="form-label">Book Name:</label>
                <input
                  type="text"
                  className="form-control"
                  value={filters.title}
                  onChange={(e) => setFilters({ ...filters, title: e.target.value })}
                />
              </div>

              <div className="mb-4">
                <label className="form-label">Author Name:</label>
                <input
                  type="text"
                  className="form-control"
                  value={filters.author}
                  onChange={(e) => setFilters({ ...filters, author: e.target.value })}
                />
              </div>

              <div className="mb-4">
                <label className="form-label">Genre:</label>
                <input
                  type="text"
                  className="form-control"
                  value={filters.genre}
                  onChange={(e) => setFilters({ ...filters, genre: e.target.value })}
                />
              </div>

              <div className="mb-4">
                <label className="form-label">Published Year:</label>
                <input
                  type="text"
                  className="form-control"
                  value={filters.year}
                  onChange={(e) => setFilters({ ...filters, year: e.target.value })}
                />
              </div>

              <div className="mb-4">
                <label className="form-label">Sort By:</label>
                <div className="ms-3">
                  <div className="form-check">
                    <input
                      className="form-check-input"
                      type="radio"
                      name="sort"
                      id="rating"
                      checked={filters.sortBy === 'rating'}
                      onChange={() => setFilters({ ...filters, sortBy: 'rating' })}
                    />
                    <label className="form-check-label" htmlFor="rating">Rating</label>
                  </div>
                  <div className="form-check">
                    <input
                      className="form-check-input"
                      type="radio"
                      name="sort"
                      id="reviews"
                      checked={filters.sortBy === 'reviews'}
                      onChange={() => setFilters({ ...filters, sortBy: 'reviews' })}
                    />
                    <label className="form-check-label" htmlFor="reviews">Reviews</label>
                  </div>
                </div>
              </div>

              <div className="mb-4">
                <label className="form-label">Order:</label>
                <div className="ms-3">
                  <div className="form-check">
                    <input
                      className="form-check-input"
                      type="radio"
                      name="order"
                      id="desc"
                      checked={filters.order === 'desc'}
                      onChange={() => setFilters({ ...filters, order: 'desc' })}
                    />
                    <label className="form-check-label" htmlFor="desc">Descending</label>
                  </div>
                  <div className="form-check">
                    <input
                      className="form-check-input"
                      type="radio"
                      name="order"
                      id="asc"
                      checked={filters.order === 'asc'}
                      onChange={() => setFilters({ ...filters, order: 'asc' })}
                    />
                    <label className="form-check-label" htmlFor="asc">Ascending</label>
                  </div>
                </div>
              </div>

              <button className="btn btn-primary w-100" onClick={applyFilters}>
                Apply
              </button>
            </div>
          </div>
        </>
      )}

      <div className="container mt-5">
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h3 className="mb-0">Results for "{searchQuery}"</h3>
          <button className="btn btn-success" onClick={() => setIsFilterOpen(!isFilterOpen)}>
            <i className="bi bi-funnel-fill me-2"></i>Filter
          </button>
        </div>

        <div className="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-5 g-3 mb-4">
          {filteredBooks.map((book, index) => (
            <BookCard
              key={index}
              title={book.title}
              author={book.author}
              price={book.price}
              image={book.image || bookImage}
              average_rating={Math.round(book.average || 0)}
            />
          ))}
        </div>
      </div>
    </div>
  );
}

export default SearchResults;
