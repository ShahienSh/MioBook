import React from 'react';
import { Link } from 'react-router-dom';
import logo from '../Static/images/logo.png';
import errorImage from '../Static/images/404.png';
import 'bootstrap/dist/css/bootstrap.min.css';
import '../Static/css/styles.css';

function NotFound() {
  return (
    <div className="not-found-page">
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

      <br />
      <br />
      
      {/* 404 Content */}
      <div className="container welcome">
        <div className="row align-items-center">
          {/* Text on the Left */}
          <div className="col-md-8 p-4">
            <h1 className="display-4 text-dark">Oops! Page Not Found</h1>
            <p className="lead">The page you're looking for doesn't exist or has been moved.</p>
            <Link to="/" className="btn btn-primary mt-3">
              Return to Home
            </Link>
          </div>

          {/* Image on the Right */}
          <div className="col-md-4">
            <img className="img-fluid p-3" src={errorImage} alt="404 Error" />
          </div>
        </div>
      </div>

    </div>
  );
}

export default NotFound;