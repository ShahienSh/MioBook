import logo from '../assets/images/logo.png';
import profilePic from '../assets/images/person.svg';
import { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import auth from '../utils/auth';

function Navbar() {
  const navigate = useNavigate();
  const [userData, setUserData] = useState({
    username: "",
    role: ""
  });
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const fetchUserData = async () => {
      try {
        setIsLoading(true);
        // Get authenticated user
        const authResponse = await auth.api.get('/users/auth');
        
        if (authResponse.data.success === "true" && authResponse.data.data) {
          const username = authResponse.data.data.username;
          
          // Get user details
          const userResponse = await auth.api.get(`/users/${username}`);
          if (userResponse.data.success === "true") {
            setUserData({
              username: userResponse.data.data.username,
              role: userResponse.data.data.role
            });
          }
        } else {
          console.error("User is not authenticated");
        }
      } catch (error) {
        console.error("Error fetching user data:", error);
      } finally {
        setIsLoading(false);
      }
    };

    fetchUserData();
  }, []);

  const handleLogout = async () => {
    try {
      await auth.logout();
      navigate("/signin");
    } catch (error) {
      console.error("Error during logout:", error);
    }
  };

  return (
    <nav className="navbar bg-white border-bottom shadow-sm">
      <div className="container-fluid d-flex align-items-center nav-con">
        {/* Logo */}
        <div className="d-flex ps-5">
          <a className="navbar-brand me-2 mb-1" href="http://localhost:5173/">
            <img className="logo-img" src={logo} alt="Logo" />
          </a>
        </div>

        {/* Search Bar */}
        <SearchBar />

        {/* Profile Dropdown */}
        <div className="dropdown me-5">
          <button 
            className="btn btn-link p-0" 
            type="button" 
            id="profileDropdown" 
            data-bs-toggle="dropdown" 
            aria-expanded="false"
          >
            <img 
              src={profilePic} 
              alt="Profile" 
              className="rounded-circle" 
              style={{ width: '40px', height: '40px', objectFit: 'cover' }}
            />
          </button>
          <ul className="dropdown-menu dropdown-menu-end" aria-labelledby="profileDropdown">
            <li>
              <h6 className="dropdown-header">
                {isLoading ? "Loading..." : userData.username || "Guest"}
              </h6>
            </li>
            <li><Link className="dropdown-item" to="/profile">Profile</Link></li>
            {userData.role === 'customer' && (
              <>
                <li><Link className="dropdown-item" to="/cart">Buy Cart</Link></li>
                <li><Link className="dropdown-item" to="/history">Purchase History</Link></li>
              </>
            )}
            <li><hr className="dropdown-divider" /></li>
            <li>
              <button className="dropdown-item text-danger" onClick={handleLogout}>
                Logout
              </button>
            </li>
          </ul>
        </div>
      </div>
    </nav>
  );
}

function SearchBar() {
  const [searchBy, setSearchBy] = useState("book");
  const [query, setQuery] = useState("");
  const navigate = useNavigate();

  const handleSearch = (e) => {
    e.preventDefault();
    navigate(`/result?by=${searchBy}&query=${encodeURIComponent(query.trim())}`);
  };

  return (
    <div className="d-flex justify-content-center align-items-center search-bar-btn">
      {/* Dropdown */}
      <div className="dropdown me-2">
        <button
          className="btn btn-secondary dropdown-toggle"
          type="button"
          id="dropdownMenuButton"
          data-bs-toggle="dropdown"
          aria-expanded="false"
        >
          {searchBy.charAt(0).toUpperCase() + searchBy.slice(1)}
        </button>
        <ul className="dropdown-menu" aria-labelledby="dropdownMenuButton">
          <li>
            <button className="dropdown-item" onClick={() => setSearchBy("author")}>
              Author
            </button>
          </li>
          <li>
            <button className="dropdown-item" onClick={() => setSearchBy("book")}>
              Book
            </button>
          </li>
        </ul>
      </div>

      {/* Input */}
      <form className="input-group w-auto my-auto d-none d-sm-flex search-bar" onSubmit={handleSearch}>
        <input
          autoComplete="off"
          type="search"
          className="form-control rounded w-25"
          placeholder="Search"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
        <button type="submit" className="input-group-text border-0 d-none d-lg-flex bg-white">
          <i className="fas fa-search"></i>
        </button>
      </form>
    </div>
  );
}

export default Navbar;
