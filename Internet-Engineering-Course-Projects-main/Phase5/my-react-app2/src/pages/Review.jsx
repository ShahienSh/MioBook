import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import axios from 'axios';  // Importing axios to make the API request
import logo from '../Static/images/logo.png';
import bookCover from '../Static/images/book-image.png';
import '../Static/css/bootstrap-5.3.3-dist/bootstrap.css';
import '../Static/css/styles.css';
import '../Static/css/addReview.css';



import AddToCartModal from '../components/AddToCartModal';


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

  // Fetch book details and reviews when the component mounts
  useEffect(() => {
    axios.get(`http://127.0.0.1:8080/api/books/${decodedBookTitle}`)
      .then(response => {
        if (response.data.success === "true") {
          setBook(response.data.data);  // Store book details in the state
        }
      })
      .catch(error => {
        console.error("Error fetching book details:", error);
      });

    // Fetch book reviews
    axios.get(`http://127.0.0.1:8080/api/books/${decodedBookTitle}/reviews`)
      .then(response => {
        if (response.data.success === "true") {
          setReviews(response.data.data.reviews);  // Set the reviews data
        }
      })
      .catch(error => {
        console.error("Error fetching reviews:", error);
      });
  }, [decodedBookTitle]);  // Dependency array to refetch if bookTitle changes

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

  const handleSubmitReview = () => {
    if (reviewText.trim() && rating > 0) {
      // Prepare the data to send in the POST request
      const newReview = {
        rate: rating,
        comment: reviewText,
      };

      // Make the POST request to add the review
      axios.post(`http://127.0.0.1:8080/api/books/${decodedBookTitle}/reviews`, newReview)
        .then(response => {
          if (response.data.success === "true") {
            // If the review was successfully added, update the reviews in state
            const addedReview = {
              username: "Current User", // You can replace this with the actual username if you have authentication
              comment: reviewText,
              rate: rating,
            };

            setReviews([...reviews, addedReview]); // Update the reviews array
            setShowReviewForm(false);  // Close the review form modal
            setReviewText('');  // Clear the review text
            setRating(0);  // Reset the rating
            setErrorMessage(''); // Clear any previous error message
          } else {
            setErrorMessage(response.data.message); // Set the error message if status is "false"
          }
        })
        .catch(error => {
          console.error("Error adding review:", error);
          setErrorMessage('An error occurred while submitting the review.'); // Set a generic error message
        });
    }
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
              {book && <img src={book.imageCover} className="img-fluid rounded" alt="Book Cover" />}
            </div>
            <div className="col-md-8">
              {book ? (
                <>
                  <h2>{book.title}</h2>
                  <p className="text-warning">
                    {renderRatingStars(Math.round(book.averageRating))} <strong>{book.averageRating.toFixed(1)}</strong>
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
                <p>Loading book details...</p>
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
              {reviews.map((review, index) => (
                <div key={index} className="list-group-item d-flex justify-content-between align-items-start">
                  <div className="ms-2 me-auto">
                    <div className="fw-bold">{review.username}</div>
                    {review.comment}
                  </div>
                  <div className="d-flex flex-column align-items-end">
                    <small className="text-muted">{new Date().toLocaleDateString()}</small>
                    <span className="text-warning ms-3">
                      {renderRatingStars(review.rate)}
                    </span>
                  </div>
                </div>
              ))}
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