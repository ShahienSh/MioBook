import React, { useState, useEffect } from 'react';
import userIcon from '../Static/images/user1-Icon.png';
import emailIcon from '../Static/images/email-Icon.png';
import '../Static/css/bootstrap-5.3.3-dist/bootstrap.css';
import '../Static/css/styles.css';
import bookImage from '../Static/images/Avatar.png'; // Default image
import { useNavigate } from 'react-router-dom';
import auth from '../utils/auth';

function Customer() {
  const navigate = useNavigate();

  const [creditAmount, setCreditAmount] = useState('');
  const [user, setUser] = useState(null);
  const [balance, setBalance] = useState(0);
  const [errorMessage, setErrorMessage] = useState('');
  const [books, setBooks] = useState([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const fetchUserData = async () => {
      try {
        setIsLoading(true);
        // Fetch authenticated user
        const authResponse = await auth.api.get('/users/auth');
        
        if (authResponse.data.success === "true") {
          const username = authResponse.data.data.username;  // Extract just the username
  
          
          // Fetch user details
          const userResponse = await auth.api.get(`/users/${username}`);
          if (userResponse.data.success === "true") {
            setUser(userResponse.data.data);
            setBalance(userResponse.data.data.balance || 0);
          }
          
          // Fetch user books from inventory
          const inventoryResponse = await auth.api.get('/users/inventory');
          if (inventoryResponse.data.success === "true") {
            setBooks(inventoryResponse.data.data.books || []);
          }
        }
      } catch (error) {
        console.error("Error loading user data:", error);
        setErrorMessage("Failed to load user data. Please try again.");
      } finally {
        setIsLoading(false);
      }
    };

    fetchUserData();
  }, []);

  const handleAddCredit = async () => {
    // Clear any previous error messages
    setErrorMessage('');
    
    // Validate amount
    if (!creditAmount || !user?.username) {
      setErrorMessage('Please enter a valid amount');
      return;
    }
    
    // Parse amount and validate minimum value (backend requires at least 10)
    const amount = parseFloat(creditAmount);
    if (amount < 10) {
      setErrorMessage('Credit amount must be at least 10');
      return;
    }

    try {
      console.log('Adding credit:', amount);
      console.log('Authentication token present:', auth.getToken() ? 'Yes' : 'No');
      
      // Make sure we're passing a number, not string
      const response = await auth.api.post('/users/balance', { 
        credit: amount 
      });
      
      console.log('Credit response:', response.data);
      
      if (response.data.success === "true") {
        // Fetch updated balance to ensure it's correct
        const userResponse = await auth.api.get(`/users/${user.username}`);
        if (userResponse.data.success === "true") {
          setBalance(userResponse.data.data.balance || 0);
          setCreditAmount('');
        } else {
          throw new Error(userResponse.data.message || 'Failed to refresh balance');
        }
      } else {
        setErrorMessage(response.data.message || 'Failed to add credit');
      }
    } catch (error) {
      console.error("Error adding credit:", error);
      setErrorMessage(error.response?.data?.message || 'Failed to add credit. Please try again.');
    }
  };

  const handleLogout = async () => {
    try {
      await auth.logout();
      navigate('/signin');
    } catch (error) {
      console.error("Logout error:", error);
      alert("Something went wrong during logout.");
    }
  };

  if (isLoading) {
    return (
      <div className="container my-5 text-center">
        <div className="spinner-border" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
      </div>
    );
  }

  return (
    <div className="cart-checkout-page">
      <div className="container my-5">
        <div className="row g-4">
          {/* Credit Balance */}
          <div className="col-md-8 d-flex">
            <div className="card p-4 h-100 w-100">
              <h2>${balance.toFixed(2)}</h2>
              <input 
                type="number" 
                className="form-control my-2" 
                placeholder="$Amount"
                value={creditAmount}
                onChange={(e) => setCreditAmount(e.target.value)}
              />
              <button
                className={`btn w-100 ${creditAmount ? 'btn-success' : 'btn-secondary'}`}
                onClick={handleAddCredit}
                disabled={!creditAmount}
              >
                Add more credit
              </button>
              {errorMessage && (
                <div className="alert alert-danger mt-3 mb-0 py-2 px-3">
                  {errorMessage}
                </div>
              )}
            </div>
          </div>

          {/* User Info */}
          <div className="col-md-4 d-flex">
            <div className="card p-4 text-center h-100 w-100">
              <div className="d-flex align-items-center justify-content-center mb-2">
                <img src={userIcon} className="icon me-2" alt="User" />
                <h5 className="mb-0">{user?.username || 'Loading...'}</h5>
              </div>
              <div className="d-flex align-items-center justify-content-center">
                <img src={emailIcon} className="icon me-2" alt="Email" />
                <p className="mb-0">{user?.email || '...'}</p>
              </div>
              <button className="btn btn-light mt-3" onClick={handleLogout}>
                Logout
              </button>
            </div>
          </div>
        </div>

        {/* My Books */}
        <div className="row my-5">
          <div className="col-12 card p-4">
            <h2 className="mb-4">My Books</h2>
            <div className="table-responsive">
              <table className="table table-bordered table-hover">
                <thead className="table-light">
                  <tr>
                    <th>Image</th>
                    <th>Name</th>
                    <th>Author</th>
                    <th>Genre</th>
                    <th>Publisher</th>
                    <th>Published Year</th>
                    <th>Status</th>
                    <th>Read</th>
                  </tr>
                </thead>
                <tbody>
                  {books.length > 0 ? books.map((book, index) => (
                    <tr key={index}>
                      <td>
                        <img
                          onClick={() => navigate(`/Review/${book.title}`)}
                          onError={(e) => { e.target.src = bookImage }}
                          src={book.image || bookImage}
                          alt={book.title}
                          className="book-thumbnail"
                          style={{ maxWidth: '50px', height: 'auto', cursor: 'pointer', borderRadius: '4px', objectFit: 'cover' }}
                        />
                      </td>
                      <td>{book.title}</td>
                      <td>{book.author}</td>
                      <td>{(book.category && book.category.length > 0) ? book.category.join(', ') : '-'}</td>
                      <td>{book.publisher}</td>
                      <td>{book.year}</td>
                      <td>
                        <span className={`badge ${book.isBorrowed ? 'bg-warning' : 'bg-success'}`}>
                          {book.isBorrowed ? 'Borrowed' : 'Owned'}
                        </span>
                      </td>
                      <td>
                        <button 
                          className="btn btn-sm btn-primary"
                          onClick={() => navigate(`/book/${encodeURIComponent(book.title)}`)}
                        >
                          Read
                        </button>
                      </td>
                    </tr>
                  )) : (
                    <tr>
                      <td colSpan="8" className="text-center">No books found in your library</td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export default Customer;
