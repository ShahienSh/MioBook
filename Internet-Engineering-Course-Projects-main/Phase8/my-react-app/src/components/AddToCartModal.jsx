import React, { useState } from 'react';
import auth from '../utils/auth';

const AddToCartModal = ({ book, show, onClose, onError }) => {
  const [borrowDays, setBorrowDays] = useState(0);
  const [isBorrowing, setIsBorrowing] = useState(false);
  const [isLoading, setIsLoading] = useState(false);

  const handleAddToCart = async () => {
    if (!book) return;
    
    setIsLoading(true);
    try {
      if (isBorrowing) {
        if (borrowDays > 0) {
          const borrowPayload = {
            title: book.title,
            days: borrowDays,
          };

          const response = await auth.api.post("/carts/borrow", borrowPayload);
          
          if (response.data.success === "true" || response.data.status === "true") {
            onClose();
          } else {
            onError(response.data.message || "Borrow request failed.");
          }
        }
      } else {
        const buyPayload = { title: book.title };
        
        const response = await auth.api.post("/carts", buyPayload);
        
        if (response.data.success === "true" || response.data.status === "true") {
          onClose();
        } else {
          onError(response.data.message || "Failed to add book to cart.");
        }
      }
    } catch (error) {
      console.error("Add to cart error:", error);
      onError(error.response?.data?.message || "An error occurred. Please try again.");
    } finally {
      setIsLoading(false);
    }
  };

  if (!show) return null;

  return (
    <div className="modal-overlay">
      <div className="modal-content">
        <div className="modal-header d-flex justify-content-between align-items-center pb-2">
          <h5 className="modal-title m-0">Would you like to buy or borrow this book?</h5>
          <button 
            type="button" 
            className="btn-close ms-3" 
            onClick={() => {
              onClose();
              setIsBorrowing(false);
              setBorrowDays(0);
            }}
          ></button>
        </div>
        
        <div className="modal-body mt-3">
          <div className="form-check mb-3">
            <input 
              className="form-check-input" 
              type="checkbox" 
              id="borrowCheckbox" 
              checked={isBorrowing}
              onChange={(e) => {
                setIsBorrowing(e.target.checked);
                if(!e.target.checked) setBorrowDays(0);
              }}
            />
            <label className="form-check-label" htmlFor="borrowCheckbox">
              Borrow this book
            </label>
          </div>

          {isBorrowing && (
            <>
              <div className="days-grid mb-3">
                <div className="row row-cols-3 g-2">
                  {[1, 2, 3, 4, 5, 6, 7, 8, 9].map((day) => (
                    <div key={day} className="col">
                      <button
                        className={`btn w-100 ${
                          borrowDays === day ? 'btn-primary' : 'btn-outline-primary'
                        }`}
                        onClick={() => setBorrowDays(day)}
                      >
                        {day} Day{day !== 1 && 's'}
                      </button>
                    </div>
                  ))}
                </div>
              </div>

              <div className="d-flex align-items-center justify-content-between mt-3">
                <span className="fw-bold">
                  Final Price: ${(book.price * 0.1 * borrowDays).toFixed(2)}
                </span>
                <button 
                  className="btn btn-success"
                  onClick={handleAddToCart}
                  disabled={borrowDays === 0 || isLoading}
                >
                  {isLoading ? 'Adding...' : 'Add'}
                </button>
              </div>
            </>
          )}

          {!isBorrowing && (
            <div className="d-flex align-items-center justify-content-between mt-3">
              <span className="fw-bold">Price: ${book.price.toFixed(2)}</span>
              <button 
                className="btn btn-success"
                onClick={handleAddToCart}
                disabled={isLoading}
              >
                {isLoading ? 'Adding...' : 'Add'}
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default AddToCartModal;