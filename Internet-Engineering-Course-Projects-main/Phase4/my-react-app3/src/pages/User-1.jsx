import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import logo from '../Static/images/logo.png';
import userIcon from '../Static/images/user1-Icon.png';
import emailIcon from '../Static/images/email-Icon.png';
import bookImage from '../Static/images/Avatar.png';
import '../Static/css/bootstrap-5.3.3-dist/bootstrap.css';
import '../Static/css/styles.css';

function CartCheckout() {
  const [creditAmount, setCreditAmount] = useState('');
  const [cartItems, setCartItems] = useState([
    {
      id: 1,
      title: "The Design of Books",
      author: "Debbie Berne",
      price: 18.00,
      quantity: 1
    },
    {
      id: 2,
      title: "Another Book Title",
      author: "Author Name",
      price: 22.50,
      quantity: 1
    }
  ]);

  const [purchaseHistory, setPurchaseHistory] = useState([
    {
      id: 3,
      title: "Previously Purchased Book",
      author: "Previous Author",
      price: 15.99,
      quantity: 1,
      date: "2025-02-15"
    }
  ]);

  const handleQuantityChange = (id, change) => {
    setCartItems(cartItems.map(item => {
      if (item.id === id) {
        const newQuantity = item.quantity + change;
        return {
          ...item,
          quantity: newQuantity > 0 ? newQuantity : 1
        };
      }
      return item;
    }));
  };

  const handlePurchase = () => {
    // Move cart items to purchase history
    const newHistory = [...purchaseHistory, ...cartItems.map(item => ({
      ...item,
      date: new Date().toISOString().split('T')[0]
    }))];
    
    setPurchaseHistory(newHistory);
    setCartItems([]);
    alert('Purchase successful!');
  };

  const calculateTotal = () => {
    return cartItems.reduce((total, item) => total + (item.price * item.quantity), 0);
  };

  return (
    <div className="cart-checkout-page">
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

      {/* Main Content */}
      <div className="container my-5">
        <div className="row g-4">
          {/* Credit Balance */}
          <div className="col-md-8">
            <div className="card p-4">
              <h2>${calculateTotal().toFixed(2)}</h2>
              <input 
                type="number" 
                className="form-control my-2" 
                placeholder="$Amount"
                value={creditAmount}
                onChange={(e) => setCreditAmount(e.target.value)}
              />
              <button className="btn btn-secondary w-100" disabled>
                Add more credit
              </button>
            </div>
          </div>
          
          {/* User Info */}
          <div className="col-md-4">
            <div className="card p-4 text-center">
              <div className="d-flex align-items-center justify-content-center mb-2">
                <img src={userIcon} className="icon me-2" alt="User" />
                <h5 className="mb-0">SanaNavaei</h5>
              </div>

              <div className="d-flex align-items-center justify-content-center">
                <img src={emailIcon} className="icon me-2" alt="Email" />
                <p className="mb-0">sana.savaie@gmail.com</p>
              </div>
              <button className="btn btn-light mt-3">Logout</button>
            </div>
          </div>
        </div>
        
        {/* Cart Section */}
        <div className="card p-4 mt-4">
          <h3><i className="bi bi-cart"></i> Cart ({cartItems.length})</h3>
          <table className="table">
            <thead>
              <tr>
                <th>Image</th>
                <th>Name</th>
                <th>Author</th>
                <th>Price</th>
                <th>Quantity</th>
                <th>Total</th>
              </tr>
            </thead>
            <tbody>
              {cartItems.map(item => (
                <tr key={item.id}>
                  <td><img src={bookImage} alt="Book" width="50" /></td>
                  <td>{item.title}</td>
                  <td>{item.author}</td>
                  <td>${item.price.toFixed(2)}</td>
                  <td>
                    <button 
                      className="btn btn-outline-secondary"
                      onClick={() => handleQuantityChange(item.id, -1)}
                    >
                      -
                    </button>
                    <span className="mx-2">{item.quantity}</span>
                    <button 
                      className="btn btn-outline-secondary"
                      onClick={() => handleQuantityChange(item.id, 1)}
                    >
                      +
                    </button>
                  </td>
                  <td>${(item.price * item.quantity).toFixed(2)}</td>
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
        
        {/* History Section */}
        {purchaseHistory.length > 0 && (
          <div className="card p-4 mt-4">
            <h3><i className="bi bi-clock-history"></i> History</h3>
            <table className="table">
              <thead>
                <tr>
                  <th>Image</th>
                  <th>Name</th>
                  <th>Author</th>
                  <th>Price</th>
                  <th>Quantity</th>
                  <th>Date</th>
                </tr>
              </thead>
              <tbody>
                {purchaseHistory.map(item => (
                  <tr key={`history-${item.id}`}>
                    <td><img src={bookImage} alt="Book" width="50" /></td>
                    <td>{item.title}</td>
                    <td>{item.author}</td>
                    <td>${item.price.toFixed(2)}</td>
                    <td>{item.quantity}</td>
                    <td>{item.date}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
      
    </div>
  );
}

export default CartCheckout;




// /* Cart & Checkout Page Specific Styles */
// .cart-checkout-page {
//     min-height: 100vh;
//     display: flex;
//     flex-direction: column;
//   }
  
//   .icon {
//     width: 24px;
//     height: 24px;
//     object-fit: contain;
//   }
  
//   .table img {
//     border-radius: 4px;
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
  
//   /* Card styling */
//   .card {
//     box-shadow: 0 0.125rem 0.25rem rgba(0, 0, 0, 0.075);
//   }
  
//   /* Quantity buttons */
//   .btn-outline-secondary {
//     width: 30px;
//     padding: 0.25rem;
//   }