import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { ToastContainer } from 'react-toastify';
import 'bootstrap/dist/css/bootstrap.min.css';
import 'react-toastify/dist/ReactToastify.css';
import ProtectedRoute from './components/common/ProtectedRoute';

import Home from './pages/Home';
// import SignIn from './pages/Auth/SignIn';
// import SignUp from './pages/Auth/SignUp';
// import UserProfile from './pages/UserProfile';
// import BookPage from './pages/BookPage';
// import AdminPanel from './pages/AdminPanel';
// import NotFound from './pages/NotFound';

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/signin" element={<SignIn />} />
        <Route path="/signup" element={<SignUp />} />
        <Route element={<ProtectedRoute />}>
          <Route path="/profile" element={<UserProfile />} />
          <Route path="/books/:id" element={<BookPage />} />
          <Route path="/admin" element={<AdminPanel />} />
        </Route>
        <Route path="*" element={<NotFound />} />
      </Routes>
      <ToastContainer position="bottom-right" />
    </BrowserRouter>
  );
}


export default App;  // This was missing