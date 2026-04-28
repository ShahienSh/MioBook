import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import "bootstrap/dist/css/bootstrap.min.css";
import authorImage from "../assets/images/author.png";
import bannerImage from "../assets/images/banner.jpg";
import '../Static/css/banner.css';
import '../Static/css/author.css';
import auth from '../utils/auth';
import BookCard from "../components/BookCard";

const Author = () => {
  const { authorName } = useParams();
  const decodedAuthorName = decodeURIComponent(authorName);
  const [authorData, setAuthorData] = useState(null);
  const [books, setBooks] = useState([]);
  const [error, setError] = useState(null);
  const [isLoading, setIsLoading] = useState(true);

  // Getting author information
  useEffect(() => {
    setIsLoading(true);
    auth.api.get(`/authors/${decodedAuthorName}`)
      .then(response => {
        if (response.data.success === "true") {
          setAuthorData(response.data.data);
        } else {
          setError(response.data.message);
        }
      })
      .catch(err => {
        setError("Failed to fetch author data.");
        console.error("Error fetching author data:", err);
      })
      .finally(() => {
        setIsLoading(false);
      });
  }, [decodedAuthorName]);

  // Getting author's books list
  useEffect(() => {
    setIsLoading(true);
    auth.api.get(`/search/author?name=${decodedAuthorName}`)
      .then(response => {
        if (response.data.success === "true" && response.data.data?.books) {
          setBooks(response.data.data.books);
        }
      })
      .catch(err => {
        console.error("Error fetching author's books:", err);
      })
      .finally(() => {
        setIsLoading(false);
      });
  }, [decodedAuthorName]);

  return (
    <div style={{ position: "relative" }}>
      <div
        style={{
          position: "absolute",
          backgroundImage: `url(${bannerImage})`,
          backgroundSize: "cover",
          backgroundPosition: "center",
          height: "250px",
          width: "100%",
          zIndex: 1,
          top: 0,
          left: 0
        }}
      ></div>

      <div className="container py-5" style={{ position: "relative", zIndex: 2 }}>
        <div className="row align-items-center mb-4" style={{ marginTop: "160px" }}>
          <div className="col-md-3 text-center">
            <img
              src={authorData?.image || authorImage}
              alt={authorData?.name || "Author"}
              className="img-fluid rounded"
              style={{
                maxHeight: "300px",
                objectFit: "cover",
                border: "3px solid white",
                boxShadow: "0 4px 8px rgba(0,0,0,0.1)"
              }}
            />
          </div>

          <div className="col-md-8">
            {error && <div className="alert alert-danger">{error}</div>}

            {authorData ? (
              <>
                <h2>{authorData.name}</h2>
                <div className="table-responsive mt-3">
                  <table className="table table-striped">
                    <thead>
                      <tr>
                        <th>Pen Name</th>
                        <th>Nationality</th>
                        <th>Born</th>
                        <th>Died</th>
                        <th>Books</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr>
                        <td>{authorData.penName || '-'}</td>
                        <td>{authorData.nationality || '-'}</td>
                        <td>{authorData.born ? new Date(authorData.born).toLocaleDateString() : '-'}</td>
                        <td>{authorData.died ? new Date(authorData.died).toLocaleDateString() : '-'}</td>
                        <td>{books.length}</td>
                      </tr>
                    </tbody>
                  </table>
                </div>
              </>
            ) : !error ? (
              <p>Loading author details...</p>
            ) : null}
          </div>
        </div>

        {/* نمایش کتاب‌های نویسنده */}
        <div className="container mt-5">
          <h4 className="mb-3 text-left">Books by {decodedAuthorName}</h4>
          <div className="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-5 g-3">
            {books.length > 0 ? (
              books.map((book, index) => (
                <BookCard
                  key={`${book.title}-${index}`}
                  title={book.title}
                  author={book.author}
                  price={book.price}
                  image={book.image}
                  average_rating={book.average}
                />
              ))
            ) : (
              <p>No books found for this author.</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default Author;