import { useEffect } from 'react';
import React, { useState } from 'react';
import userIcon from '../Static/images/user1-Icon.png';
import emailIcon from '../Static/images/email-Icon.png';
import '../Static/css/bootstrap-5.3.3-dist/bootstrap.css';
import '../Static/css/styles.css';

import bookImage from '../Static/images/Avatar.png';


function CartCheckout() {
  const [creditAmount, setCreditAmount] = useState('');
  const [userData, setUserData] = useState({ username: '', email: '' });
  const [books, setBooks] = useState([]);
  const [authors, setAuthors] = useState([]);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [authorCurrentPage, setAuthorCurrentPage] = useState(1);
  const [authorTotalPages, setAuthorTotalPages] = useState(1);



  
  const handleLogout = async () => {
    try {
      const response = await fetch('http://127.0.0.1:8080/api/users/logout', {
        method: 'POST',
        credentials: 'include', // include cookies if your session uses them
        headers: {
          'Content-Type': 'application/json'
        }
      });
  
      if (response.ok) {
        // Redirect or clear state if necessary
        window.location.href = '/login'; // or navigate using React Router
      } else {
        console.error('Logout failed');
      }
    } catch (error) {
      console.error('Logout error:', error);
    }
  };
  
  useEffect(() => {
    const fetchBooks = async () => {
      try {
        const response = await fetch(`http://127.0.0.1:8080/api/books?page=${currentPage}`);
        const data = await response.json();
        
        if (data.success === "true") {
          setBooks(data.data.books);  // Set books data
          setTotalPages(data.data.totalPages);
        }
      } catch (error) {
        console.error('Failed to fetch books:', error);
      }
    };
  
    fetchBooks();
  }, [currentPage]);
  
useEffect(() => {
  const fetchUser = async () => {
    try {
      const authRes = await fetch('http://127.0.0.1:8080/api/users/auth');
      const authData = await authRes.json();
      if (authData.success === "true" && authData.data) {
        const username = authData.data;

        const userRes = await fetch(`http://127.0.0.1:8080/api/users/${username}`);
        const userDetails = await userRes.json();

        if (userDetails.success === "true") {
          setUserData({
            username: userDetails.data.username,
            email: userDetails.data.email
          });
        }
      }
    } catch (error) {
      console.error('Failed to fetch user data:', error);
    }
  };

  fetchUser();
}, []);

useEffect(() => {
  const fetchAuthors = async () => {
    try {
      const response = await fetch(`http://127.0.0.1:8080/api/authors?page=${authorCurrentPage}`);
      const data = await response.json();
      if (data.success === "true" && data.data?.authors) {
        setAuthors(data.data.authors);
        // Set total pages if available in response
        if (data.data.totalPages) {
          setAuthorTotalPages(data.data.totalPages);
        }
      }
    } catch (error) {
      console.error('Failed to fetch authors:', error);
    }
  };

  fetchAuthors();
}, [authorCurrentPage]);




// jhgfdsdfghjk
  const [showAddAuthorModal, setShowAddAuthorModal] = useState(false);
  const [formData, setFormData] = useState({
    name: '',
    penName: '',
    nationality: '',
    born: '',
    died: '',
    imageLink: ''
  });
  const [errors, setErrors] = useState({});

  const handleChange = (field, value) => {
    setFormData(prev => ({ ...prev, [field]: value }));
    if (errors[field]) {
      setErrors(prev => ({ ...prev, [field]: '' }));
    }
  };

  const isFormValid = () => {
    const requiredFields = ['name', 'penName', 'nationality', 'born'];
    return requiredFields.every(field => formData[field].trim() !== '');
  };
  


  
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!isFormValid()) return;
  
    try {
      const payload = {
        name: formData.name.trim(),
        penName: formData.penName.trim(),
        nationality: formData.nationality.trim(),
        born: formData.born.trim(),
      };
  
      if (formData.died.trim() !== '') {
        payload.died = formData.died.trim();
      }
      if (formData.imageLink.trim() !== '') {
        payload.image = formData.imageLink.trim();
      }
  
      const response = await fetch('http://127.0.0.1:8080/api/authors', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
  
      const responseData = await response.json();
  
      if (!response.ok || responseData.success !== 'true') {
        setErrors({ general: responseData.message || 'Something went wrong.' });
        return;
      }
  
      // Success: Re-fetch authors to update the table
      const updatedAuthorsResponse = await fetch('http://127.0.0.1:8080/api/authors');
      const updatedAuthorsData = await updatedAuthorsResponse.json();
      if (updatedAuthorsData.success === 'true' && updatedAuthorsData.data?.authors) {
        setAuthors(updatedAuthorsData.data.authors);
      }
  
      // Close modal and reset form
      setShowAddAuthorModal(false);
      setFormData({
        name: '',
        penName: '',
        nationality: '',
        born: '',
        died: '',
        imageLink: '',
      });
    } catch (error) {
      console.error('Submission error:', error);
      setErrors({ general: 'An error occurred. Please try again.' });
    }
  };
  
  
  

  const [showAddBookModal, setShowAddBookModal] = useState(false);
  const [currentStep, setCurrentStep] = useState(1);
  const [bookFormData, setBookFormData] = useState({
    name: '',
    author: '',
    publisher: '',
    genres: '',
    publishedYear: '',
    price: '',
    imageLink: '',
    synopsis: '',
    content: ''
  });
  const [bookErrors, setBookErrors] = useState({});

  const handleBookChange = (field, value) => {
    setBookFormData(prev => ({ ...prev, [field]: value }));
    if (bookErrors[field]) {
      setBookErrors(prev => ({ ...prev, [field]: '' }));
    }
  };

  const isStep1Valid = () => {
    const { name, author, publisher, genres, publishedYear, price } = bookFormData;
    return (
      name.trim() &&
      author.trim() &&
      publisher.trim() &&
      genres.trim() &&
      publishedYear.trim() &&
      price.trim()
    );
  };
  

  const isStep2Valid = () => {
    return bookFormData.synopsis.trim() !== '' && bookFormData.content.trim() !== '';
  };

  const handleNextStep = () => {
    if (isStep1Valid()) {
      setCurrentStep(2);
    } else {
      // Highlight empty fields
      const newErrors = {};
      Object.keys(bookFormData).forEach(key => {
        if (key !== 'synopsis' && key !== 'content' && !bookFormData[key].trim()) {
          newErrors[key] = 'This field is required';
        }
      });
      setBookErrors(newErrors);
    }
  };

  const handleBookSubmit = async (e) => {
    e.preventDefault();
    if (!isStep2Valid()) return;
  
    try {
      const payload = {
        title: bookFormData.name.trim(),
        author: bookFormData.author.trim(),
        genres: bookFormData.genres.split(',').map(g => g.trim()), // convert string to array
        publisher: bookFormData.publisher.trim(),
        year: parseInt(bookFormData.publishedYear),
        price: parseFloat(bookFormData.price),
        synopsis: bookFormData.synopsis.trim(),
        content: bookFormData.content.trim(),
      };
  
      if (bookFormData.imageLink.trim() !== '') {
        payload.image = bookFormData.imageLink.trim();
      }
  
      const response = await fetch('http://127.0.0.1:8080/api/books', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
  
      const responseData = await response.json();

if (!response.ok || responseData.success !== "true") {
  setBookErrors({
    general: responseData.message || 'Something went wrong.',
    ...(responseData.errors || {})
  });
  return;
}

  
      // Reset on success
      setShowAddBookModal(false);
      setCurrentStep(1);
      setBookFormData({
        name: '',
        author: '',
        publisher: '',
        genres: '',
        publishedYear: '',
        price: '',
        imageLink: '',
        synopsis: '',
        content: ''
      });
  
      // Optional: re-fetch books
      const updatedBooks = await fetch('http://127.0.0.1:8080/api/books');
      const updatedBooksData = await updatedBooks.json();
      if (updatedBooksData.success === "true") {
        setBooks(updatedBooksData.data.books);
      }
  
    } catch (error) {
      console.error('Submission error:', error);
      setBookErrors({ general: 'An error occurred. Please try again.' });
    }
  };
  
  


  // Function to handle pagination
  const handlePageChange = (newPage) => {
    if (newPage >= 1 && newPage <= totalPages) {
      setCurrentPage(newPage);
    }
  };

  // Function to handle pagination for authors
  const handleAuthorPageChange = (newPage) => {
    if (newPage >= 1 && newPage <= authorTotalPages) {
      setAuthorCurrentPage(newPage);
    }
  };

  return (
    <div className="cart-checkout-page">
      <div className="container my-5">


          {/* User Info */}
          <div className="d-flex">
            <div className="card p-4 text-center h-100 w-100">
            <div className="d-flex align-items-center justify-content-center mb-2">
  <img src={userIcon} className="icon me-2" alt="User" />
  <h5 className="mb-0">{userData.username || 'Loading...'}</h5>
</div>

<div className="d-flex align-items-center justify-content-center">
  <img src={emailIcon} className="icon me-2" alt="Email" />
  <p className="mb-0">{userData.email || 'Loading...'}</p>
</div>

<button className="btn btn-light mt-3" onClick={handleLogout}>Logout</button>

            </div>
          </div>

          {/* btns */}
          <div className="d-flex justify-content-center my-5">
            <div className="d-flex gap-4">

            {/* Add Author Button */}
            <button 
              className="btn btn-primary px-3 py-1"
              onClick={() => setShowAddAuthorModal(true)}
            >
              <i className="bi bi-person-plus"></i>
              Add Author
            </button>
              
              {/* Add Book Button */}
              <button 
                className="btn btn-success px-3 py-1"
                onClick={() => setShowAddBookModal(true)}
              >
                <i className="bi bi-book-plus"></i>
                Add Book
              </button>
            </div>
          </div>


          {/* Add Author Modal */}
          {showAddAuthorModal && (
            <div className="modal fade show" style={{ display: 'block', backgroundColor: 'rgba(0,0,0,0.5)' }}>
              <div className="modal-dialog modal-dialog-centered">
                <div className="modal-content">
                  <div className="modal-header">
                    <h5 className="modal-title">Add Author</h5>
                    <button 
                      type="button" 
                      className="btn-close" 
                      onClick={() => setShowAddAuthorModal(false)}
                    ></button>
                  </div>
                  <form onSubmit={handleSubmit}>
                    <div className="modal-body">
                      {errors.general && (
                        <div className="alert alert-danger">{errors.general}</div>
                      )}

                      {['name', 'penName', 'nationality', 'born', 'died', 'imageLink'].map((field) => (
                        <div className="mb-3" key={field}>
                          <label className="form-label">
                            {field.charAt(0).toUpperCase() + field.slice(1).replace(/([A-Z])/g, ' $1')}
                          </label>
                          <input
                            type={field === 'born' || field === 'died' ? 'date' : 'text'}
                            className={`form-control ${errors[field] ? 'is-invalid' : ''}`}
                            value={formData[field]}
                            onChange={(e) => handleChange(field, e.target.value)}
                          />
                          {errors[field] && (
                            <div className="invalid-feedback">{errors[field]}</div>
                          )}
                        </div>
                      ))}
                    </div>
                    <div className="modal-footer">
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => setShowAddAuthorModal(false)}
                      >
                        Cancel
                      </button>
                      <button
  type="submit"
  className="btn btn-primary"
  disabled={!isFormValid()}
>
  Submit
</button>

                    </div>
                  </form>
                </div>
              </div>
            </div>
          )}


          {/* Add Book Modal */}
          {showAddBookModal && (
            <div className="modal fade show" style={{ display: 'block', backgroundColor: 'rgba(0,0,0,0.5)' }}>
              <div className="modal-dialog modal-dialog-centered">
                <div className="modal-content">
                  <div className="modal-header">
                    <h5 className="modal-title">Add Book</h5>
                    <button 
                      type="button" 
                      className="btn-close" 
                      onClick={() => {
                        setShowAddBookModal(false);
                        setCurrentStep(1);
                      }}
                    ></button>
                  </div>
                  <form onSubmit={handleBookSubmit}>
                    <div className="modal-body">
                      {bookErrors.general && (
                        <div className="alert alert-danger">{bookErrors.general}</div>
                      )}

                      {currentStep === 1 ? (
                        <>
                          {['name', 'author', 'publisher', 'genres', 'publishedYear', 'price', 'imageLink'].map((field) => (
                            <div className="mb-3" key={field}>
                              <label className="form-label">
                                {field.charAt(0).toUpperCase() + field.slice(1).replace(/([A-Z])/g, ' $1')}
                              </label>
                              <input
                                type={field === 'publishedYear' ? 'number' : field === 'price' ? 'number' : 'text'}
                                className={`form-control ${bookErrors[field] ? 'is-invalid' : ''}`}
                                value={bookFormData[field]}
                                onChange={(e) => handleBookChange(field, e.target.value)}
                              />
                              {bookErrors[field] && (
                                <div className="invalid-feedback">{bookErrors[field]}</div>
                              )}
                            </div>
                          ))}
                        </>
                      ) : (
                        <>
                          <div className="mb-3">
                            <label className="form-label">Synopsis</label>
                            <textarea
                              className={`form-control ${bookErrors.synopsis ? 'is-invalid' : ''}`}
                              rows="5"
                              value={bookFormData.synopsis}
                              onChange={(e) => handleBookChange('synopsis', e.target.value)}
                            />
                            {bookErrors.synopsis && (
                              <div className="invalid-feedback">{bookErrors.synopsis}</div>
                            )}
                          </div>
                          <div className="mb-3">
                            <label className="form-label">Content</label>
                            <textarea
                              className={`form-control ${bookErrors.content ? 'is-invalid' : ''}`}
                              rows="8"
                              value={bookFormData.content}
                              onChange={(e) => handleBookChange('content', e.target.value)}
                            />
                            {bookErrors.content && (
                              <div className="invalid-feedback">{bookErrors.content}</div>
                            )}
                          </div>
                        </>
                      )}
                    </div>
                    <div className="modal-footer">
                      <button
                        type="button"
                        className="btn btn-secondary"
                        onClick={() => {
                          setShowAddBookModal(false);
                          setCurrentStep(1);
                        }}
                      >
                        Cancel
                      </button>
                      {currentStep === 1 ? (
                        <button
                          type="button"
                          className="btn btn-primary"
                          onClick={handleNextStep}
                          disabled={!isStep1Valid()}
                        >
                          Next
                        </button>
                      ) : (
                        <button
                          type="submit"
                          className="btn btn-primary"
                          disabled={!isStep2Valid()}
                        >
                          Submit
                        </button>
                      )}
                    </div>
                  </form>
                </div>
              </div>
            </div>
          )}

          {/* New My Books Section */}
          <div className="row my-5">
            <div className="card p-4 col-12 ">
              <h2 className="mb-4 text-start">Books</h2>
              <div className="table-responsive">
                <table className="table table-bordered table-hover">
                  <thead className="table-light">
                    <tr>
                      <th>Image</th>
                      <th>Name</th>
                      <th>Author</th>
                      <th>Genres</th>
                      <th>Publisher</th>
                      <th>Published Year</th>
                      <th>Price</th>
                      <th>Total Buys</th>
                    </tr>
                  </thead>
                  <tbody>
                  {books.map((book, index) => (
                    <tr key={index}>
                      <td>
                        <img 
                          src={book.image || bookImage} 
                          alt={book.title}
                          className="book-thumbnail"
                          style={{ maxWidth: '50px', height: 'auto' }}
                        />
                      </td>
                      <td>{book.title}</td>
                      <td>{book.author}</td>
                      <td>{book.genres.join(', ')}</td>
                      <td>{book.publisher}</td>
                      <td>{book.year}</td>
                      <td>${book.price.toFixed(2)}</td>
                      <td>{book.buys}</td>
                    </tr>
                  ))}
                  </tbody>
                </table>
                {/* Add pagination controls */}
                <div className="d-flex justify-content-center mt-3">
                  <nav aria-label="Books pagination">
                    <ul className="pagination">
                      <li className={`page-item ${currentPage === 1 ? 'disabled' : ''}`}>
                        <button 
                          className="page-link" 
                          onClick={() => handlePageChange(currentPage - 1)}
                          disabled={currentPage === 1}
                        >
                          Previous
                        </button>
                      </li>
                      
                      {[...Array(totalPages).keys()].map(page => (
                        <li key={page + 1} className={`page-item ${currentPage === page + 1 ? 'active' : ''}`}>
                          <button 
                            className="page-link" 
                            onClick={() => handlePageChange(page + 1)}
                          >
                            {page + 1}
                          </button>
                        </li>
                      ))}
                      
                      <li className={`page-item ${currentPage === totalPages ? 'disabled' : ''}`}>
                        <button 
                          className="page-link" 
                          onClick={() => handlePageChange(currentPage + 1)}
                          disabled={currentPage === totalPages}
                        >
                          Next
                        </button>
                      </li>
                    </ul>
                  </nav>
                </div>
              </div>
            </div>
          </div>



          {/* Author Section */}
          <div className="row my-5">
          <div className="card p-4 col-12 ">
            <h2 className="mb-4 text-start">Author</h2>
            <div className="table-responsive">
              <table className="table table-bordered table-hover">
                <thead className="table-light">
                  <tr>
                    <th>Image</th>
                    <th>Name</th>
                    <th>Pen name</th>
                    <th>Nationality</th>
                    <th>Born</th>
                    <th>Died</th>
                  </tr>
                </thead>
                <tbody>
                  {authors.map((author, index) => (
                    <tr key={index}>
                      <td>
                        <img 
                          src={author.image} // Placeholder or use author.imageLink if you have one
                          alt={author.name}
                          className="book-thumbnail"
                          style={{ maxWidth: '50px', height: 'auto' }}
                        />
                      </td>
                      <td>{author.name}</td>
                      <td>{author.penName}</td>
                      <td>{author.nationality || 'N/A'}</td>
                      <td>{author.born || 'N/A'}</td>
                      <td>{author.died || 'N/A'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
              
              {/* Add pagination for authors */}
              {authorTotalPages > 1 && (
                <div className="d-flex justify-content-center mt-3">
                  <nav aria-label="Authors pagination">
                    <ul className="pagination">
                      <li className={`page-item ${authorCurrentPage === 1 ? 'disabled' : ''}`}>
                        <button 
                          className="page-link" 
                          onClick={() => handleAuthorPageChange(authorCurrentPage - 1)}
                          disabled={authorCurrentPage === 1}
                        >
                          Previous
                        </button>
                      </li>
                      
                      {[...Array(authorTotalPages).keys()].map(page => (
                        <li key={page + 1} className={`page-item ${authorCurrentPage === page + 1 ? 'active' : ''}`}>
                          <button 
                            className="page-link" 
                            onClick={() => handleAuthorPageChange(page + 1)}
                          >
                            {page + 1}
                          </button>
                        </li>
                      ))}
                      
                      <li className={`page-item ${authorCurrentPage === authorTotalPages ? 'disabled' : ''}`}>
                        <button 
                          className="page-link" 
                          onClick={() => handleAuthorPageChange(authorCurrentPage + 1)}
                          disabled={authorCurrentPage === authorTotalPages}
                        >
                          Next
                        </button>
                      </li>
                    </ul>
                  </nav>
                </div>
              )}
            </div>
          </div>
        </div>



      </div>
    </div>
  );
}

export default CartCheckout;