
// import 'bootstrap/dist/css/bootstrap.min.css';  // Bootstrap CSS
// import './styles.css';  // Your custom CSS
// import './app.css'
import './index.css';

import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Home from './pages/Home';
import Home2 from './pages/Home2';
import SignIn from './pages/SignIn';
import SignUp1 from './pages/SignUp'; // Imported as SignUp1
import Footer from './components/Footer';
import NotFound from './pages/404Error';
import Result from './pages/result';
import Review from './pages/Review';
import User1 from './pages/User-1';
import User2 from './pages/User-2';
import Test from './pages/test'; // Changed to uppercase Test


function App() {
  return (
    <Router>
      <div>
        <main>
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/home2" element={<Home2 />} />
            <Route path="/signin" element={<SignIn />} />
            <Route path="/signup" element={<SignUp1 />} />
            <Route path="/result" element={<Result />} />
            <Route path="/review" element={<Review />} />
            <Route path="/User1" element={<User1 />} />
            <Route path="/User2" element={<User2 />} />
            <Route path="/test" element={<Test />} />
            <Route path="*" element={<NotFound />} />
          </Routes>
        </main>
      </div>
      <Footer/>
    </Router>
  );
}

export default App





