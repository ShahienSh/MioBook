import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import axios from 'axios';
import 'bootstrap/dist/css/bootstrap.min.css';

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

  useEffect(() => {
    const fetchBookData = async () => {
      // Check if encodedBookName is valid
      if (!encodedBookName) {
        setError('Book name is missing or invalid.');
        console.error('No valid book name provided for API request.');
        return;
      }

      try {
        const apiUrl = `http://127.0.0.1:8080/api/books/${encodedBookName}/content`;
        console.log('Sending API request to:', apiUrl);
        const response = await axios.get(apiUrl);

        console.log('API Response:', response.data);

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
        <div className="text-center">Loading book details...</div>
      )}
    </div>
  );
};

export default BookPage;