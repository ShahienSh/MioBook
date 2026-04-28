import React, { useState, useEffect } from 'react';
import axios from 'axios';
import userIcon from '../Static/images/user1-Icon.png';
import emailIcon from '../Static/images/email-Icon.png';
import '../Static/css/bootstrap-5.3.3-dist/bootstrap.css';
import '../Static/css/styles.css';
import bookImage from '../Static/images/Avatar.png'; // Default image
import { useNavigate } from 'react-router-dom'; // Step 2: Import useNavigate


function Customer() {
  const navigate = useNavigate();

  const [creditAmount, setCreditAmount] = useState('');
  const [user, setUser] = useState(null);
  const [balance, setBalance] = useState(0);
  const [errorMessage, setErrorMessage] = useState('');
  const [books, setBooks] = useState([]);

  useEffect(() => {
    // Fetch authenticated user
    axios.get('http://127.0.0.1:8080/api/users/auth')
      .then(res => {
        if (res.data.success === "true") {
          const username = res.data.data;
          // Fetch user details
          axios.get(`http://127.0.0.1:8080/api/users/${username}`)
            .then(userRes => {
              if (userRes.data.success === "true") {
                setUser(userRes.data.data);
                setBalance(userRes.data.data.balance);
              }
            })
            .catch(err => console.error("Error fetching user details:", err));
          // Fetch user books from inventory
          axios.get('http://127.0.0.1:8080/api/users/inventory')
            .then(inventoryRes => {
              if (inventoryRes.data.success === "true") {
                setBooks(inventoryRes.data.data.books);
              }
            })
            .catch(err => console.error("Error fetching books:", err));
        }
      })
      .catch(err => console.error("Error authenticating user:", err));
  }, []);

  const handleAddCredit = () => {
    if (!creditAmount || !user?.username) return;

    axios.post(
      'http://127.0.0.1:8080/api/users/balance',
      { credit: Number(creditAmount) },
      { headers: { 'Content-Type': 'application/json' } }
    )
      .then(res => {
        if (res.data.success === "true") {
          setBalance(prev => prev + Number(creditAmount));
          setCreditAmount('');
          setErrorMessage('');
        } else {
          setErrorMessage(res.data.message || 'An error occurred');
        }
      })
      .catch(err => {
        setErrorMessage('Something went wrong. Please try again.');
        console.error(err);
      });
  };

  const handleLogout = () => {
    axios.post('http://127.0.0.1:8080/api/users/logout')
      .then(res => {
        if (res.data.success === "true") {
          window.location.reload();
        } else {
          alert(res.data.message || "Logout failed");
        }
      })
      .catch(err => {
        console.error("Logout error:", err);
        alert("Something went wrong during logout.");
      });
  };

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
                  {books.map((book, index) => (
                    <tr key={index}>
                      <td>
                        <img
                          onClick={() => navigate(`/Review/${book.title}`)}
                          onError={(e) => { e.target.src = fallbackImage }}
                          src={book.image || bookImage}
                          alt={book.title}
                          className="book-thumbnail"
                          style={{ maxWidth: '50px', height: 'auto' , cursor: 'pointer', borderRadius: '4px', objectFit: 'cover' }}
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
  onClick={() => window.location.href = `http://localhost:5173/book/${encodeURIComponent(book.title)}`}
>
  Read
</button>

                      </td>
                    </tr>
                  ))}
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
