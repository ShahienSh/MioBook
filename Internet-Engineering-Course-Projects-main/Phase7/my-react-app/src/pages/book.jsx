import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import 'bootstrap/dist/css/bootstrap.min.css';
import auth from '../utils/auth';

const BookPage = () => {
  const { bookName } = useParams(); // Extract bookName from URL
  console.log('Raw bookName from useParams:', bookName); // Debug: Log raw bookName

  // Ensure bookName is defined before decoding/encoding
  const decodedBookName = bookName ? decodeURIComponent(bookName) : '';
  const encodedBookName = bookName ? encodeURIComponent(decodedBookName) : '';
  console.log('Decoded bookName:', decodedBookName); // Debug: Log decoded
  console.log('Encoded bookName:', encodedBookName); // Debug: Log encoded

  const [bookData, setBookData] = useState(null);
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const fetchBookData = async () => {
      // Check if encodedBookName is valid
      if (!encodedBookName) {
        setError('Book name is missing or invalid.');
        setIsLoading(false);
        return;
      }

      try {
        setIsLoading(true);
        const response = await auth.api.get(`/books/${encodedBookName}/content`);
        
        if (response.data.success === 'true') {
          // Map response data to expected structure
          setBookData({
            name: response.data.data.title, // Map title to name
            author: response.data.data.author, // Map the entire author object
            content: response.data.data.content, // Map content
          });
          setError('');
        } else {
          setError(response.data.message || 'Failed to fetch book data.');
        }
      } catch (err) {
        console.error('Error fetching book data:', err);
        setError(err.response?.data?.message || 'An error occurred while fetching the book data.');
      } finally {
        setIsLoading(false);
      }
    };

    fetchBookData();
  }, [encodedBookName]);

  return (
    <div className="container mt-5">
      {error ? (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      ) : isLoading ? (
        <div className="text-center">
          <div className="spinner-border" role="status">
            <span className="visually-hidden">Loading book details...</span>
          </div>
        </div>
      ) : bookData ? (
        <>
          <div className="row mb-5">
            <div className="col-12 text-start">
              <h1 className="display-4">{bookData.name}</h1>
              <h2 className="text-muted text-start">{bookData.author.name}</h2>
            </div>
          </div>

          <div className="row">
            <div className="col-12">
              <div className="card">
                <div className="card-body">
                  <p className="card-text text-start text-black">
                    {bookData.content}
                  </p>
                </div>
              </div>
            </div>
          </div>
        </>
      ) : (
        <div className="text-center">No book content found.</div>
      )}
    </div>
  );
};

export default BookPage;