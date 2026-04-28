import React, { useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import logo from '../Static/images/logo.png';
import bookImage from '../Static/images/book-image.png';
import '../Static/css/bootstrap-5.3.3-dist/bootstrap.css';
import '../Static/css/styles.css';

function SearchResults() {
  const location = useLocation();
  const searchParams = new URLSearchParams(location.search);
  const searchQuery = searchParams.get('q') || '[search param]';
  const searchCategory = searchParams.get('category') || 'Author';

  // Sample book data - replace with your actual data fetching logic
  const [books] = useState([
    { id: 1, title: "Book Title 1", author: "Author McName", price: 10.25, rating: 4 },
    { id: 2, title: "Book Title 2", author: "Author McName", price: 12.99, rating: 3 },
    { id: 3, title: "Book Title 3", author: "Author McName", price: 8.50, rating: 5 },
    { id: 4, title: "Book Title 4", author: "Author McName", price: 15.75, rating: 4 },
    { id: 5, title: "Book Title 5", author: "Author McName", price: 9.99, rating: 2 },
    // Add more books as needed
  ]);

  const handleAddToCart = (bookId) => {
    // Handle add to cart logic
    console.log(`Added book ${bookId} to cart`);
  };

  return (
    <div className="search-results-page">
      {/* Navbar */}
      <nav className="navbar bg-white">
        <div className="container-fluid d-flex align-items-center nav-con">
          {/* Left elements (Logo) */}
          <div className="d-flex ps-5">
            <Link className="navbar-brand me-2 mb-1" to="/">
              <img className="logo-img" src={logo} alt="Logo" />
            </Link>
          </div>

          {/* Centered Search Bar with Dropdown */}
          <div className="d-flex justify-content-center align-items-center search-bar-btn">
            {/* Dropdown for Search Category */}
            <div className="dropdown me-2">
              <button 
                className="btn btn-secondary dropdown-toggle" 
                type="button" 
                id="dropdownMenuButton" 
                data-bs-toggle="dropdown" 
                aria-expanded="false"
              >
                {searchCategory}
              </button>
              <ul className="dropdown-menu" aria-labelledby="dropdownMenuButton">
                <li><Link className="dropdown-item" to="?category=Author">Author</Link></li>
                <li><Link className="dropdown-item" to="?category=Book">Book</Link></li>
              </ul>
            </div>

            {/* Search Bar */}
            <form className="input-group w-auto my-auto d-none d-sm-flex search-bar">
              <input
                autoComplete="off"
                type="search"
                className="form-control rounded w-25"
                placeholder="Search"
                defaultValue={searchQuery}
              />
              <span className="input-group-text border-0 d-none d-lg-flex">
                <i className="fas fa-search"></i>
              </span>
            </form>
          </div>

          {/* Right elements */}
          <div>
            <Link to="/checkout" className="form-control buy-now btn">
              Buy now
            </Link>
          </div>
        </div>
      </nav>

      {/* Search Results */}
      <div className="container mt-5">
        <h3 className="mb-3 text-left">Results Search for "{searchQuery}"</h3>
        
        {/* First Row of Books */}
        <div className="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-5 g-3 mb-4">
          {books.slice(0, 5).map(book => (
            <BookCard 
              key={book.id}
              book={book}
              image={bookImage}
              onAddToCart={handleAddToCart}
            />
          ))}
        </div>

        {/* Second Row of Books */}
        <div className="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-5 g-3">
          {books.slice(0, 5).map(book => (
            <BookCard 
              key={`second-${book.id}`}
              book={book}
              image={bookImage}
              onAddToCart={handleAddToCart}
            />
          ))}
        </div>
      </div>

    </div>
  );
}

// Book Card Component
function BookCard({ book, image, onAddToCart }) {
  return (
    <div className="col">
      <div className="card border-0 shadow-sm">
        <img src={image} className="book-image card-img-top img-fluid" alt={book.title} />
        <div className="card-body text-center">
          <h6 className="fw-bold">{book.title}</h6>
          <p className="text-muted m-0">{book.author}</p>
          <div className="d-flex justify-content-center align-items-center mt-2">
            <div className="text-warning">
              {Array.from({ length: 5 }).map((_, i) => (
                i < book.rating ? '★' : '☆'
              ))}
            </div>
            <span className="ms-2 fw-bold">${book.price.toFixed(2)}</span>
          </div>
          <button 
            className="btn btn-success mt-2"
            onClick={() => onAddToCart(book.id)}
          >
            Add to Cart
          </button>
        </div>
      </div>
    </div>
  );
}

export default SearchResults;


// /* Search Results Page Specific Styles */
// .search-results-page {
//     min-height: 100vh;
//     display: flex;
//     flex-direction: column;
//   }
  
//   .book-image {
//     height: 200px;
//     object-fit: contain;
//     padding: 1rem;
//   }
  
//   /* Navbar adjustments */
//   .nav-con {
//     padding: 1rem 0;
//   }
  
//   .logo-img {
//     height: 40px;
//     width: auto;
//   }
  
//   .search-bar {
//     min-width: 300px;
//   }
  
//   /* Footer styling */
//   footer {
//     background-color: #f8f9fa;
//     margin-top: auto;
//   }