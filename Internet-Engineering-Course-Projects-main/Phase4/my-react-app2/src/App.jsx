import 'bootstrap/dist/css/bootstrap.min.css';  // Bootstrap CSS
import './styles.css'
//import "bootstrap-icons/font/bootstrap-icons.css";


import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Home from './pages/Home';
import SignIn from './pages/SignIn';
import SignUp from './pages/SignUp';
import NotFound from './pages/404Error';
import Result from './pages/result';
import Review from './pages/Review';
import Customer from './pages/User-1';
import User2 from './pages/User-2';
import Author from './pages/author';
import Book from './pages/book';
import Admin from './pages/admin';

import Profile from './pages/profile';

import Cart from './pages/Cart';
import History from './pages/History';


import ProtectedRoute from './components/ProtectedRoute'; // Import the ProtectedRoute component

import Footer from './components/Footer';
import Layout from './components/Layout';



function App() {
  return (
    <Router>
        <Routes>
            {/* Public Routes */}
            <Route path="/signin" element={<SignIn />} />
            <Route path="/signup" element={<SignUp />} />

            {/* Protected Routes */}
            <Route element={<ProtectedRoute />}>
              <Route path="/" element={<Layout />}>
                <Route index element={<Home />} />
                <Route path="/result" element={<Result />} />
                <Route path="/review/:bookTitle" element={<Review />} />
                <Route path="/review" element={<Review />} />
                
                <Route path="/author" element={<Author />} />
                <Route path="/author/:authorName" element={<Author />} />
                
                <Route path="/profile" element={<Profile/>} />
                <Route path="/customer" element={<Customer/>} />
                <Route path="/User2" element={<User2 />} />
                <Route path="/cart" element={<Cart />} />
                <Route path="/history" element={<History />} />
	              <Route path="/Admin" element={<Admin />} />
                <Route path="/Book/:bookName" element={<Book />} />
                <Route path="*" element={<NotFound />} />
              </Route>
            </Route>
          </Routes>
      <Footer />
    </Router>
  );
}



export default App
