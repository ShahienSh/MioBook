import React from 'react';
import BookCard from '../components/BookCard';
import logo from '../assets/images/logo.png';
import welcomeImage from '../assets/images/Picture.png';

function Home() {
  return (
    <>
      {/* Navbar Component */}
      <Navbar />
      
      {/* Welcome Section */}
      <WelcomeSection image={welcomeImage} />
      
      {/* Book Sections */}
      <BookSection title="New Releases" />
      <BookSection title="Top Rated" />
    </>
  );
}

// Extracted Components
function Navbar() {
  return (
    <nav className="navbar bg-white">
      <div className="container-fluid d-flex align-items-center nav-con">
        {/* Logo */}
        <div className="d-flex ps-5">
          <a className="navbar-brand me-2 mb-1" href="#">
            <img className="logo-img" src={logo} alt="Logo" />
          </a>
        </div>

        {/* Search Bar */}
        <SearchBar />

        {/* Buy Now Button */}
        <div>
          <button type="button" className="form-control buy-now">
            Buy now
          </button>
        </div>
      </div>
    </nav>
  );
}

function SearchBar() {
  return (
    <div className="d-flex justify-content-center align-items-center search-bar-btn">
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
  );
}

function WelcomeSection({ image }) {
  return (
    <>
      <br /><br />
      <div className="container welcome">
        <div className="row">
          <div className="col-md-8 p-2">
            <p className="text-left text-dark">
              Welcome to MioBook – the online bookstore where you can buy or borrow books with ease. <br /><br />
              Whether you're looking for the latest bestseller, a classic novel, or a niche title, MioBook has you covered. <br /><br />
              Here, you can quickly find books by title, author, and genre. And if you're not sure to buy? Try borrowing instead! Rent a book for just a fraction of the price and enjoy full access for a set period. <br /><br />
              Your next great read is just a click away. Visit MioBook today and let the perfect book find you! 📚✨
            </p>
          </div>
          <div className="col-md-4">
            <img className="img-fluid" src={image} alt="Welcome" />
          </div>
        </div>
      </div>
    </>
  );
}

function BookSection({ title }) {
  return (
    <div className="container mt-5">
      <h3 className="mb-3 text-left">{title}</h3>
      <div className="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-5 g-3">
        {[...Array(5)].map((_, i) => (
          <BookCard key={`${title.toLowerCase().replace(' ', '-')}-${i}`} />
        ))}
      </div>
    </div>
  );
}

function Footer() {
  return (
    <footer className="mt-5 py-3">
      <div className="container text-center">
        Copyright © 2025 - MioBook
      </div>
    </footer>
  );
}

export default Home;