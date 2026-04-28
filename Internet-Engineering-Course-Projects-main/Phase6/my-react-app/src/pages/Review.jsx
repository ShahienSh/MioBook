import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import logo from '../Static/images/logo.png';
import bookCover from '../Static/images/book-image.png';
import '../Static/css/bootstrap-5.3.3-dist/bootstrap.css';
import '../Static/css/styles.css';
import '../Static/css/addReview.css';

import AddToCartModal from '../components/AddToCartModal';
import auth from '../utils/auth';

function BookReview() {
  const [showCartModal, setShowCartModal] = useState(false);
  const { bookTitle } = useParams();
  const decodedBookTitle = decodeURIComponent(bookTitle);
  
  const [book, setBook] = useState(null);  // State for book details
  const [reviews, setReviews] = useState([]);  // State for reviews
  const [showReviewForm, setShowReviewForm] = useState(false);
  const [reviewText, setReviewText] = useState('');
  const [rating, setRating] = useState(0);
  const [errorMessage, setErrorMessage] = useState(''); // State for error message
  const [isLoading, setIsLoading] = useState(true);

  // Fetch book details and reviews when the component mounts
  useEffect(() => {
    const fetchBookData = async () => {
      try {
        setIsLoading(true);
        
        // Fetch book details
        const bookResponse = await auth.api.get(`/books/${decodedBookTitle}`);
        if (bookResponse.data.success === "true") {
          setBook(bookResponse.data.data);
        }
        
        // Fetch book reviews
        const reviewsResponse = await auth.api.get(`/books/${decodedBookTitle}/reviews`);
        if (reviewsResponse.data.success === "true") {
          setReviews(reviewsResponse.data.data.reviews);
        }
        
        setErrorMessage('');
      } catch (error) {
        console.error("Error fetching book data:", error);
        setErrorMessage('Failed to load book details. Please try again later.');
      } finally {
        setIsLoading(false);
      }
    };
    
    fetchBookData();
  }, [decodedBookTitle]);

  // Handling the star rating input
  const StarRatingInput = ({ rating, setRating }) => {
    return (
      <div className="star-rating mb-3">
        {[1, 2, 3, 4, 5].map((star) => (
          <button
            key={star}
            type="button"
            className={`btn btn-link p-0 ${star <= rating ? 'text-warning' : 'text-secondary'}`}
            onClick={() => setRating(star)}
          >
            ★
          </button>
        ))}
      </div>
    );
  };

  const handleSubmitReview = async () => {
    if (reviewText.trim() && rating > 0) {
      try {
        // Prepare the data to send in the POST request
        const newReview = {
          rate: rating,
          comment: reviewText,
        };

        // Make the POST request to add the review
        const response = await auth.api.post(`/books/${decodedBookTitle}/reviews`, newReview);
        
        if (response.data.success === "true") {
          // If the review was successfully added, update the reviews in state
          const addedReview = {
            username: "Current User", // Will be replaced by the server with actual username
            comment: reviewText,
            rating: rating, // Using rating instead of rate to match the field used in display
          };

          setReviews([...reviews, addedReview]); // Update the reviews array
          setShowReviewForm(false);  // Close the review form modal
          setReviewText('');  // Clear the review text
          setRating(0);  // Reset the rating
          setErrorMessage(''); // Clear any previous error message
        } else {
          setErrorMessage(response.data.message); // Set the error message if status is "false"
        }
      } catch (error) {
        console.error("Error adding review:", error);
        if (error.response?.status === 500) {
          setErrorMessage('You cannot add multiple reviews for the same book. Please edit your existing review instead.');
        } else {
          setErrorMessage(error.response?.data?.message || 'An error occurred while submitting the review.');
        }
        setShowReviewForm(false); // Close the form on error
      }
    }
  };

  const renderRatingStars = (rating) => {
    // Ensure rating is treated as a number
    const numRating = Number(rating) || 0;
    return (
      <>
        {[...Array(5)].map((_, i) => (
          <span key={i} className="star">{i < numRating ? '★' : '☆'}</span>
        ))}
      </>
    );
  };

  return (
    <div className="book-review-page">
      {/* Error Message Section */}
      {errorMessage && (
        <div className="alert alert-danger" role="alert">
          {errorMessage}
        </div>
      )}

      {/* Book Details Section */}
      <div className="container my-3">
        <div className="card p-4">
          <div className="row g-4">
            <div className="col-md-4">
              {/* Display book cover if available */}
              {book && <img src={book.imageCover} className="img-fluid rounded" alt="Book Cover" onError={(e) => { e.target.src = bookCover }} />}
            </div>
            <div className="col-md-8">
              {isLoading ? (
                <p>Loading book details...</p>
              ) : book ? (
                <>
                  <h2>{book.title}</h2>
                  <p className="text-warning">
                    {renderRatingStars(book.averageRating)} <strong>{Number(book.averageRating).toFixed(1)}</strong>
                  </p>
                  <p>
                    <strong>Author:</strong>{' '}
                    <a href={`/author/${encodeURIComponent(book.author)}`} className="text-decoration-none">
                      {book.author}
                    </a>
                  </p>
                  <p><strong>Publisher:</strong> {book.publisher}</p>
                  <p><strong>Year:</strong> {book.year}</p>
                  <p><strong>Genres:</strong> {book.genres.join(', ')}</p>
                  <p><strong>About:</strong> {book.synopsis}</p>
                  <div className="d-flex flex-column align-items-center mb-3">
                    <h4 className="text-success">${book.price.toFixed(2)}</h4>
                    <button 
                    className="btn btn-success mt-2" 
                    onClick={() => setShowCartModal(true)}
                    >
                      Add to Cart
                    </button>                 
                  </div>
                </>
              ) : (
                <p>Book not found</p>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Reviews Section */}
      <div className="container my-3 mb-5">
        <div className="card p-4">
          <div className="mt-2">
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h4>Reviews <span className="badge bg-secondary">{reviews.length}</span></h4>
              <button 
                className="btn btn-outline-primary" 
                onClick={() => setShowReviewForm(true)}
              >
                Add Review
              </button>
            </div>                 

            <div className="list-group">
              {reviews.length === 0 ? (
                <p className="text-muted">No reviews yet. Be the first to review!</p>
              ) : (
                reviews.map((review, index) => (
                  <div key={index} className="list-group-item d-flex justify-content-between align-items-start">
                    <div className="ms-2 me-auto">
                      <div className="fw-bold">{review.username}</div>
                      {review.comment}
                    </div>
                    <div className="d-flex flex-column align-items-end">
                      <small className="text-muted">{new Date().toLocaleDateString()}</small>
                      <span className="text-warning ms-3">
                        {renderRatingStars(review.rating)}
                      </span>
                    </div>
                  </div>
                ))
              )}
            </div>

            {showCartModal && (
              <AddToCartModal 
                book={book}
                show={showCartModal}
                onClose={() => setShowCartModal(false)}
                onError={(message) => setErrorMessage(message)}
              />
            )}

            {/* Review Form Modal */}
            {showReviewForm && (
              <div className="modal-overlay">
                <div className="modal-content">
                  <div className="modal-header">
                    <h5 className="modal-title">Add Review</h5>
                    <button 
                      type="button" 
                      className="btn-close" 
                      onClick={() => setShowReviewForm(false)}
                    ></button>
                  </div>
                  <div className="modal-body">
                    <StarRatingInput rating={rating} setRating={setRating} />
                    <textarea
                      className="form-control mb-3"
                      rows="5"
                      placeholder="Type your review..."
                      value={reviewText}
                      onChange={(e) => setReviewText(e.target.value)}
                    ></textarea>
                  </div>
                  <div className="modal-footer">
                    <button 
                      type="button" 
                      className="btn btn-secondary" 
                      onClick={() => setShowReviewForm(false)}
                    >
                      Cancel
                    </button>
                    <button 
                      type="button" 
                      className="btn btn-primary" 
                      onClick={handleSubmitReview}
                      disabled={!reviewText.trim() || rating === 0}
                    >
                      Submit Review
                    </button>
                  </div>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

export default BookReview;