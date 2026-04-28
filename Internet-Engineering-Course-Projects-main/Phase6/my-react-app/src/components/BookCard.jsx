import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import bookImage from '../assets/images/book-image.png';
import AddToCartModal from './AddToCartModal'; // Import the modal component

function BookCard({ title, author, price, image, average_rating }) {
  const [showCartModal, setShowCartModal] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const encodedTitle = encodeURIComponent(title || '');

  // Create a book object from props
  const book = {
    title,
    author,
    price,
    image,
    averageRating: average_rating
  };

  return (
    <div className="col">
      <div className="card border-0 shadow-sm">
        <Link 
          to={`/review/${encodedTitle}`} 
          className="text-decoration-none text-dark"
          style={{ textDecoration: 'none' }}
        >
          <img
            src={image || bookImage}
            className="book-image card-img-top img-fluid"
            alt={title || 'Book'}
          />
          <div className="card-body text-center">
            <h6 className="fw-bold">{title || 'Untitled'}</h6>
            {author ? (
              <Link 
                to={`/author/${encodeURIComponent(author)}`} 
                className="text-muted m-0 text-decoration-none"
              >
                {author}
              </Link>
            ) : (
              <p className="text-muted m-0">Unknown Author</p>
            )}
            <div className="d-flex justify-content-center align-items-center mt-2">
              <div className="text-warning">
                {Array.from({ length: 5 }, (_, i) => (
                  <span key={i} className={i < average_rating ? 'text-warning' : 'text-secondary'}>
                    ★
                  </span>
                ))}
              </div>
              <span className="ms-2 fw-bold">${(price || 0).toFixed(2)}</span>
            </div>
          </div>
        </Link>
        
        {/* Add to Cart section */}
        <div className="card-body text-center pt-0">
          <button 
            className="btn btn-success mt-2"
            onClick={(e) => {
              e.stopPropagation();
              setShowCartModal(true);
            }}
          >
            Add to Cart
          </button>
        </div>
      </div>

      {/* Error message display */}
      {errorMessage && (
        <div className="alert alert-danger mt-2" role="alert">
          {errorMessage}
        </div>
      )}

      {/* Cart modal */}
      <AddToCartModal
        book={book}
        show={showCartModal}
        onClose={() => {
          setShowCartModal(false);
          setErrorMessage('');
        }}
        onError={(message) => setErrorMessage(message)}
      />
    </div>
  );
}

export default BookCard;