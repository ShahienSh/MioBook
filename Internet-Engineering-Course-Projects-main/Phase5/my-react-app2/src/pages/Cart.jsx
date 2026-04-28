import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom'; // Step 2: Import useNavigate
import fallbackImage from '../Static/images/Avatar.png';
import '../Static/css/bootstrap-5.3.3-dist/bootstrap.css';
import '../Static/css/styles.css';

function CartCheckout() {

  const navigate = useNavigate();

  const [cartItems, setCartItems] = useState([]);
  const [purchaseHistory, setPurchaseHistory] = useState([]);
  const [errorMessage, setErrorMessage] = useState(''); // NEW

  useEffect(() => {
    const fetchCartItems = async () => {
      try {
        const response = await fetch("http://127.0.0.1:8080/api/carts", {
          method: "GET",
          credentials: "include",
        });
        const result = await response.json();

        if (response.ok && result.success === "true") {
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
          console.error("Failed to fetch cart data.");
        }
      } catch (error) {
        console.error("Error fetching cart data:", error);
      }
    };

    fetchCartItems();
  }, []);

  const handleRemove = async (titleToRemove) => {
    try {
      const response = await fetch("http://127.0.0.1:8080/api/carts", {
        method: "DELETE",
        credentials: "include",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ title: titleToRemove }),
      });
  
      const result = await response.json();
  
      if (response.ok && result.success === "true") {
        // Remove item from UI
        setCartItems(prev => prev.filter(item => item.title !== titleToRemove));
      } else {
        setErrorMessage(result.message || "Failed to remove item.");
      }
    } catch (error) {
      console.error("Remove error:", error);
      setErrorMessage("An error occurred while removing the item.");
    }
  };
  

  const handlePurchase = async () => {
    setErrorMessage(''); // Clear previous error
    try {
      const response = await fetch("http://127.0.0.1:8080/api/purchase", {
        method: "POST",
        credentials: "include",
      });

      const result = await response.json();

      if (response.ok && result.success === "true") {
        const newHistory = [
          ...purchaseHistory,
          ...cartItems.map(item => ({
            ...item,
            date: new Date().toISOString().split('T')[0]
          }))
        ];
        setPurchaseHistory(newHistory);
        setCartItems([]);
        setErrorMessage(''); // Clear error if success
      } else {
        setErrorMessage(result.message || "Purchase failed.");
      }
    } catch (error) {
      console.error("Purchase error:", error);
      setErrorMessage("An error occurred while processing your purchase.");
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
                <tr >
                  <td>
                    <img
                                    key={item.id} 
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
