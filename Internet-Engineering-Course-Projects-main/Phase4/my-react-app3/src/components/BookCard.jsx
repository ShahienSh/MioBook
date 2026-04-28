import React from 'react';
import bookImage from '../assets/images/book-image.png';

function BookCard() {
  return (
    <div className="col">
      <div className="card border-0 shadow-sm">
        <img src={bookImage} className="book-image card-img-top img-fluid" alt="Book" />
        <div className="card-body text-center">
          <h6 className="fw-bold">Book Title</h6>
          <p className="text-muted m-0">Author McName</p>
          <div className="d-flex justify-content-center align-items-center mt-2">
            <div className="text-warning">
              &#9733; &#9733; &#9733; &#9733; <span className="text-secondary">&#9734;</span>
            </div>
            <span className="ms-2 fw-bold">$10.25</span>
          </div>
          <button className="btn btn-success mt-2">Add to Cart</button>
        </div>
      </div>
    </div>
  );
}

export default BookCard;