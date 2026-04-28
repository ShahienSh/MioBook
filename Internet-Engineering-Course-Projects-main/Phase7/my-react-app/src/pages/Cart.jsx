import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import fallbackImage from '../Static/images/Avatar.png';
import '../Static/css/bootstrap-5.3.3-dist/bootstrap.css';
import '../Static/css/styles.css';
import auth from '../utils/auth';

function CartCheckout() {
  const navigate = useNavigate();

  const [cartItems, setCartItems] = useState([]);
  const [purchaseHistory, setPurchaseHistory] = useState([]);
  const [errorMessage, setErrorMessage] = useState('');

  useEffect(() => {
    const fetchCartItems = async () => {
      try {
        const response = await auth.api.get("/carts");
        const result = response.data;

        if (result.success === "true") {
          const fetchedItems = result.data.items.map((item, index) => ({
            id: index + 1,
            title: item.title,
            author: item.author,
            price: item.price,
            originalPrice: item.originalPrice || item.price,
            finalPrice: item.price,
            image: item.image || fallbackImage,
            isBorrowed: item.isBorrow,
            borrowDays: item.isBorrow ? item.days : 'Not Borrowed',
          }));
          
          setCartItems(fetchedItems);
        } else {
          setErrorMessage(result.message || "Failed to fetch cart data.");
          console.error("Failed to fetch cart data:", result.message);
        }
      } catch (error) {
        setErrorMessage("Error loading cart. Please check your connection.");
        console.error("Error fetching cart data:", error);
      }
    };

    fetchCartItems();
  }, []);

  const handleRemove = async (titleToRemove) => {
    try {
      const response = await auth.api.delete("/carts", {
        data: { title: titleToRemove }
      });
  
      const result = response.data;
  
      if (result.success === "true") {
        setCartItems(prev => prev.filter(item => item.title !== titleToRemove));
        setErrorMessage('');
      } else {
        setErrorMessage(result.message || "Failed to remove item.");
      }
    } catch (error) {
      console.error("Remove error:", error);
      setErrorMessage("An error occurred while removing the item.");
    }
  };
  

  const handlePurchase = async () => {
    setErrorMessage('');
    try {
      const response = await auth.api.post("/purchase");
      const result = response.data;

      if (result.success === "true") {
        navigate('/customer');
        setCartItems([]);
        setErrorMessage('');
      } else {
        setErrorMessage(result.message || "Purchase failed.");
      }
    } catch (error) {
      console.error("Purchase error:", error);
      if (error.response && error.response.data && error.response.data.message) {
        setErrorMessage(error.response.data.message);
      } else {
        setErrorMessage("An error occurred while processing your purchase.");
      }
    }
  };

  const calculateTotal = () => {
    return cartItems.reduce((total, item) => {
      const priceToUse = item.isBorrowed ? item.finalPrice : item.price;
      return total + priceToUse;
    }, 0);
  };
  
  

  return (
    <div className="cart-checkout-page">
      <div className="container my-5">
        {/* Styled Error Message */}
        {errorMessage && (
          <div className="alert alert-danger" role="alert">
            {errorMessage}
          </div>
        )}

        <div className="card p-4 mt-4">
          <h3><i className="bi bi-cart"></i> Cart ({cartItems.length})</h3>
          <table className="table">
            <thead>
              <tr>
                <th>Image</th>
                <th>Name</th>
                <th>Author</th>
                <th>Price</th>
                <th>Borrow Days</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {cartItems.map(item => (
                <tr key={item.id}>
                  <td>
                    <img
                      onClick={() => navigate(`/Review/${item.title}`)}
                      src={item.image}
                      alt={item.title}
                      width="50"
                      style={{ borderRadius: '4px', objectFit: 'cover' , cursor: 'pointer'}}
                      onError={(e) => { e.target.src = fallbackImage }}
                    />
                  </td>
                  <td>{item.title}</td>
                  <td>{item.author}</td>
                  <td>
                    {item.isBorrowed ? (
                      <>
                        <span style={{ textDecoration: 'line-through', color: '#888' }}>
                          ${item.originalPrice.toFixed(2)}
                        </span>
                        <span style={{ marginLeft: '8px', fontWeight: 'bold' }}>
                          ${item.finalPrice.toFixed(2)}
                        </span>
                      </>
                    ) : (
                      <>${item.price.toFixed(2)}</>
                    )}
                  </td>
                  <td>{item.borrowDays}</td>
                  <td>
                    <button
                      className="btn btn-sm btn-warning"
                      onClick={() => handleRemove(item.title)}
                    >
                      Remove
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="d-flex justify-content-between align-items-center mt-3">
            <h4>Total: ${calculateTotal().toFixed(2)}</h4>
            <button
              className="btn btn-dark"
              onClick={handlePurchase}
              disabled={cartItems.length === 0}
            >
              Purchase
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}

export default CartCheckout;
