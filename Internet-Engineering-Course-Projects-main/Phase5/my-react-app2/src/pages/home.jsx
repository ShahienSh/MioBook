import React, {useEffect, useState} from 'react';
import BookCard from '../components/BookCard';
import logo from '../assets/images/logo.png';
import welcomeImage from '../assets/images/Picture.png';



function Home() {
  const [newbooks, setnewBooks] = useState([]);
  const [topbooks, settopBooks] = useState([]);

  useEffect(() => {
    fetch('http://127.0.0.1:8080/api/books?sort_by=time&sort_order=desc', {
      credentials: 'include'  // این خط را اضافه کنید
    })
      .then(res => res.json())
      .then(data => {
        if (data.success === "true" && data.data?.books) {  // success به جای status
          setnewBooks(data.data.books.slice(0, 5));
        }
      })
      .catch(err => console.error('خطا در دریافت کتاب‌ها:', err));
  }, []);
  
  useEffect(() => {
    fetch("http://127.0.0.1:8080/api/books?sort_by=rating&sort_order=desc", {
      credentials: 'include'  // این خط را اضافه کنید
    })
      .then(res => res.json())
      .then(data => {
        if (data.success === "true" && data.data?.books) {  // success به جای status
          settopBooks(data.data.books.slice(0, 5));
        }
      })
      .catch(err => console.error('خطا در دریافت کتاب‌ها:', err));
  }, []);

  return (
    <>
      
      {/* Welcome Section */}
      <WelcomeSection image={welcomeImage} />

      {/* Book Sections */}
      <BookSection title="New Releases" books={newbooks} />
      <BookSection title="Top Rated" books={topbooks} />
    </>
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


function BookSection({ title, books = [] }) {
  return (
    <div className="container mt-5">
      <h3 className="mb-3 text-left">{title}</h3>
      <div className="row row-cols-1 row-cols-sm-2 row-cols-md-3 row-cols-lg-5 g-3">
        {books.length > 0 ? (
          books.map((book, index) => (
            <BookCard
              key={`${title.toLowerCase().replace(' ', '-')}-${index}`}
              title={book.title}
              author={book.author}
              price={book.price}
              image={book.image}
              average_rating= {book.average}
            />
          ))
        ) : (
          [...Array(5)].map((_, i) => (
            <BookCard key={`${title.toLowerCase().replace(' ', '-')}-${i}`} />
          ))
        )}
      </div>
    </div>
  );
}




export default Home;