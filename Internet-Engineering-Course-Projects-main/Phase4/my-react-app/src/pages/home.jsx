// src/pages/Home.jsx
import React from 'react';

function Home() {
  return (
    <>
      {/* Navbar */}
      <nav className="navbar bg-white">
        <div className="container-fluid d-flex align-items-center nav-con">
          {/* Left elements (Logo) */}
          <div className="d-flex ps-5">
            <a className="navbar-brand me-2 mb-1" href="#">
              <img className="logo-img" src="/images/logo.png" alt="Logo" />
            </a>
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
                <li><a className="dropdown-item" href="#">Author</a></li>
                <li><a className="dropdown-item" href="#">Book</a></li>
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
            <button type="button" className="form-control buy-now">
              Buy now
            </button>
          </div>
        </div>
      </nav>

      <br />
      <br />
      
      {/* Welcome Section */}
      <div className="container welcome">
        <div className="row">
          {/* Paragraph on the Left */}
          <div className="col-md-8 p-2">
            <p className="text-left text-dark">
              Welcome to MioBook – the online bookstore where you can buy or borrow books with ease. <br /><br />
              Whether you're looking for the latest bestseller, a classic novel, or a niche title, MioBook has you covered. <br /><br />
              Here, you can quickly find books by title, author, and genre. And if you're not sure to buy? Try borrowing instead! Rent a book for just a fraction of the price and enjoy full access for a set period. <br /><br />
              Your next great read is just a click away. Visit MioBook today and let the perfect book find you! 📚✨
            </p>
          </div>

          {/* Picture on the Right */}
          <div className="col-md-4">
            <img className="img-fluid" src="/images/Picture.png" alt="Welcome" />
          </div>
        </div>
      </div>

      {/* New Releases */}
      <div className="container mt-5">
        <h3 className="mb-3 text-left">New Releases</h3>
        <div className="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-5 g-3">
          {[...Array(5)].map((_, i) => (
            <BookCard key={`new-${i}`} />
          ))}
        </div>
      </div>

      {/* Top Rated */}
      <div className="container mt-5">
        <h3 className="mb-3 text-left">Top Rated</h3>
        <div className="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-5 g-3">
          {[...Array(5)].map((_, i) => (
            <BookCard key={`top-${i}`} />
          ))}
        </div>
      </div>

      {/* Footer */}
      <footer className="mt-5 py-3">
        <div className="container text-center">
          Copyright © 2025 - MioBook
        </div>
      </footer>
    </>
  );
}

// Reusable Book Card Component
function BookCard() {
  return (
    <div className="col">
      <div className="card border-0 shadow-sm">
        <img src="/images/book-image.png" className="book-image card-img-top img-fluid" alt="Book" />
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

export default Home;