import React, { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import logo from '../Static/images/logo.png';
import bookCover from '../Static/images/book-image.png';
import '../Static/css/bootstrap-5.3.3-dist/bootstrap.css';
import '../Static/css/styles.css';

function BookReview() {
  const { bookId } = useParams();
  const [reviews, setReviews] = useState([
    {
      id: 1,
      reviewer: "The Person",
      comment: "I bought it 3 weeks ago and now come back just to say 'Awesome'. I really enjoyed it.",
      date: "February 20, 2025",
      rating: 4
    },
    {
      id: 2,
      reviewer: "Book Lover",
      comment: "One of the best books I've read this year! Highly recommended.",
      date: "February 15, 2025",
      rating: 5
    }
  ]);

  const [currentPage, setCurrentPage] = useState(1);
  const reviewsPerPage = 5;
  const totalReviews = 130;

  // Sample book data - replace with actual data fetching
  const book = {
    id: bookId || "1",
    title: "Book Title",
    author: "Author McName",
    publisher: "The Publishers",
    year: "2025",
    about: "Lorem ipsum dolor sit amet, consectetur adipiscing elit...",
    price: 18.99,
    rating: 4.5
  };

  const handleAddReview = () => {
    // Implement review modal or form
    console.log("Add review clicked");
  };

  const handleAddToCart = () => {
    // Implement add to cart logic
    console.log("Added to cart:", book.id);
  };

  const renderRatingStars = (rating) => {
    return (
      <>
        {[...Array(5)].map((_, i) => (
          i < rating ? '★' : '☆'
        ))}
      </>
    );
  };

  return (
    <div className="book-review-page">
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
                Author
              </button>
              <ul className="dropdown-menu" aria-labelledby="dropdownMenuButton">
                <li><Link className="dropdown-item" to="#">Author</Link></li>
                <li><Link className="dropdown-item" to="#">Book</Link></li>
              </ul>
            </div>

            {/* Search Bar */}
            <form className="input-group w-auto my-auto d-none d-sm-flex search-bar">
              <input
                autoComplete="off"
                type="search"
                className="form-control rounded w-25"
                placeholder="Search"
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

      {/* Book Details Section */}
      <div className="container my-3">
        <div className="card p-4">
          <div className="row g-4">
            <div className="col-md-4">
              <img src={bookCover} className="img-fluid rounded" alt="Book Cover" />
            </div>
            <div className="col-md-8">
              <h2>{book.title}</h2>
              <p className="text-warning">
                {renderRatingStars(Math.round(book.rating))} <strong>{book.rating.toFixed(1)}</strong>
              </p>
              <p><strong>Author:</strong> {book.author}</p>
              <p><strong>Publisher:</strong> {book.publisher}</p>
              <p><strong>Year:</strong> {book.year}</p>
              <p><strong>About:</strong> {book.about}</p>
              <h4 className="text-success">${book.price.toFixed(2)}</h4>
              <button className="btn btn-success" onClick={handleAddToCart}>
                Add to Cart
              </button>
            </div>
          </div>
        </div>
      </div>

      {/* Reviews Section */}
      <div className="container my-3 mb-5">
        <div className="card p-4">
          <div className="mt-2">
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h4>Reviews <span className="badge bg-secondary">{totalReviews}</span></h4>
              <button className="btn btn-outline-primary" onClick={handleAddReview}>
                Add Review
              </button>
            </div>                
            
            <div className="list-group">
              {reviews.map(review => (
                <div key={review.id} className="list-group-item d-flex justify-content-between align-items-start">
                  <div className="ms-2 me-auto">
                    <div className="fw-bold">{review.reviewer}</div>
                    {review.comment}
                  </div>
                  <div className="d-flex flex-column align-items-end">
                    <small className="text-muted">{review.date}</small>
                    <span className="text-warning ms-3">
                      {renderRatingStars(review.rating)}
                    </span>
                  </div>
                </div>
              ))}
            </div>
            
            {/* Pagination */}
            <nav aria-label="Page navigation" className="mt-4">
              <ul className="pagination d-flex justify-content-center">
                <li className="page-item">
                  <button 
                    className="page-link" 
                    onClick={() => setCurrentPage(prev => Math.max(prev - 1, 1))}
                    disabled={currentPage === 1}
                  >
                    &laquo;
                  </button>
                </li>
                {[...Array(5)].map((_, i) => (
                  <li key={i} className={`page-item ${currentPage === i + 1 ? 'active' : ''}`}>
                    <button className="page-link" onClick={() => setCurrentPage(i + 1)}>
                      {i + 1}
                    </button>
                  </li>
                ))}
                <li className="page-item">
                  <button 
                    className="page-link" 
                    onClick={() => setCurrentPage(prev => prev + 1)}
                    disabled={currentPage === 5}
                  >
                    &raquo;
                  </button>
                </li>
              </ul>
            </nav>                
          </div>
        </div>
      </div>
      
    </div>
  );
}

export default BookReview;


// /* Book Review Page Specific Styles */
// .book-review-page {
//     min-height: 100vh;
//     display: flex;
//     flex-direction: column;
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
  
//   /* Book details card */
//   .book-details-card {
//     box-shadow: 0 0.5rem 1rem rgba(0, 0, 0, 0.1);
//   }
  
//   /* Review list items */
//   .list-group-item {
//     transition: background-color 0.2s;
//   }
//   .list-group-item:hover {
//     background-color: #f8f9fa;
//   }
  
//   /* Footer styling */
//   footer {
//     background-color: #f8f9fa;
//     margin-top: auto;
//   }
  
//   /* Rating stars */
//   .text-warning {
//     color: #ffc107;
//   }