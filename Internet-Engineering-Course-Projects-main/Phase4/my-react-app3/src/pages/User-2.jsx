import React from 'react';
import { Link } from 'react-router-dom';
import logo from '../Static/images/logo.png';
import userIcon from '../Static/images/user1-Icon.png';
import emailIcon from '../Static/images/email-Icon.png';
import emptyCartImage from '../Static/images/NoCart.png';
import emptyHistoryImage from '../Static/images/NoResult.png';
import '../Static/css/bootstrap-5.3.3-dist/bootstrap.css';
import '../Static/css/styles.css';

function EmptyCart() {
  return (
    <div className="empty-cart-page">
      {/* Navbar */}
      <nav className="navbar bg-white">
        <div className="container-fluid d-flex align-items-center nav-con">
          {/* Left elements (Logo) */}
          <div className="d-flex ps-5">
            <Link className="navbar-brand me-2 mb-1" to="/">
              <img className="logo-img" src={logo} alt="MioBook Logo" />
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
                className="form-control rounded"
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
              <h2>$0.00</h2>
              <input 
                type="number" 
                className="form-control my-2" 
                placeholder="$Amount"
                disabled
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
                <img src={userIcon} className="icon me-2" alt="User profile" />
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
        
        {/* Empty Cart Section */}
        <div className="card p-4 mt-4">
          <h3><i className="bi bi-cart"></i> Cart</h3>
          <div className="text-center text-muted py-5">
            <img 
              src={emptyCartImage} 
              alt="Empty shopping cart" 
              className="img-fluid"
              style={{ maxHeight: '200px' }}
            />
            <p className="mt-3 fs-5">Your cart is empty</p>
            <Link to="/" className="btn btn-primary mt-3">
              Continue Shopping
            </Link>
          </div>
        </div>

        {/* Empty History Section */}
        <div className="card p-4 mt-4">
          <h3><i className="bi bi-clock-history"></i> Purchase History</h3>
          <div className="text-center text-muted py-5">
            <img 
              src={emptyHistoryImage} 
              alt="No purchase history" 
              className="img-fluid"
              style={{ maxHeight: '200px' }}
            />
            <p className="mt-3 fs-5">No purchases yet</p>
          </div>
        </div>
      </div>
      
    </div>
  );
}

export default EmptyCart;


// /* Empty States Page Specific Styles */
// .empty-cart-page {
//     min-height: 100vh;
//     display: flex;
//     flex-direction: column;
//   }
  
//   /* Icon styling */
//   .icon {
//     width: 24px;
//     height: 24px;
//     object-fit: contain;
//   }
  
//   /* Empty state containers */
//   .text-center.text-muted {
//     padding: 3rem 0;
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
//     border-radius: 0.5rem;
//   }
  
//   /* Empty state images */
//   .empty-state-img {
//     max-height: 200px;
//     opacity: 0.7;
//   }