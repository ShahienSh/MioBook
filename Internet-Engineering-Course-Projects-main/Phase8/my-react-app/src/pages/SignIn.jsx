import React, { useState, useEffect } from 'react';
import SignBox from '../components/SignBox';
import 'bootstrap/dist/css/bootstrap.min.css';
import '../Static/css/styles.css';
import { Eye, EyeSlash } from 'react-bootstrap-icons';
import { useNavigate } from 'react-router-dom';
import auth from '../utils/auth';

function SignIn() {
  const [formData, setFormData] = useState({
    username: '',
    password: '',
  });
  const [showPassword, setShowPassword] = useState(false);
  const [responseMessage, setResponseMessage] = useState('');
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({
    username: false,
    password: false
  });
  const [isLoggedIn, setIsLoggedIn] = useState(false);

  const navigate = useNavigate();

  // Check if user is already logged in
  useEffect(() => {
    if (auth.isAuthenticated()) {
      console.log('User already authenticated, redirecting to home');
      navigate('/');
    }
  }, [navigate]);

  // Handle successful login navigation
  useEffect(() => {
    if (isLoggedIn) {
      console.log('User is now logged in, redirecting to home');
      navigate('/');
    }
  }, [isLoggedIn, navigate]);

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
    setFieldErrors(prev => ({
      ...prev,
      [e.target.name]: false
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setResponseMessage('');
    setError('');
    console.log('Login attempt with:', formData.username);

    try {
      const result = await auth.login(formData.username, formData.password);
      
      if (result.success) {
        setResponseMessage('Login successful!');
        setIsLoggedIn(true); // This will trigger the navigation in the useEffect
      } else {
        setError(result.message || 'Login failed. Please try again.');
        setFieldErrors({ username: true, password: true });
      }
    } catch (err) {
      setError('Login failed. Please try again.');
      console.error('Error during login:', err);
    }
  };

  const togglePasswordVisibility = () => {
    setShowPassword(!showPassword);
  };

  const isButtonDisabled = !formData.username.trim() || !formData.password.trim();

  const handleGoogleLogin = () => {
    auth.initiateGoogleLogin();
  };

  return (
    <SignBox
      title="Sign in"
      subtitle="MioBook"
      linkText="Not a member yet?"
      linkTo="/signup"
    >
      <form onSubmit={handleSubmit}>
        <div className="form-group mb-3">
          <input
            type="text"
            name="username"
            className={`form-control ${fieldErrors.username ? 'error' : ''}`}
            placeholder="Username"
            value={formData.username}
            onChange={handleChange}
            required
          />
        </div>
        <div className="form-group mb-3 position-relative">
          <input
            type={showPassword ? 'text' : 'password'}
            name="password"
            className={`form-control ${fieldErrors.password ? 'error' : ''}`}
            placeholder="Password"
            value={formData.password}
            onChange={handleChange}
            required
          />
          <span
            className="password-toggle-icon"
            onClick={togglePasswordVisibility}
            style={{
              position: 'absolute',
              right: '10px',
              top: '50%',
              transform: 'translateY(-50%)',
              cursor: 'pointer',
            }}
          >
            {showPassword ? <EyeSlash size={20} /> : <Eye size={20} />}
          </span>
        </div>
        <button
          type="submit"
          className="form-control btn btn-primary mb-3"
          disabled={isButtonDisabled}
        >
          Sign In
        </button>
        <button
          type="button"
          className="form-control btn btn-outline-primary mb-3 d-flex align-items-center justify-content-center"
          onClick={handleGoogleLogin}
        >
          <img 
            src="https://www.google.com/favicon.ico" 
            alt="Google" 
            style={{ width: '20px', marginRight: '10px' }} 
          />
          Sign in with Google
        </button>
      </form>
      
      {/* Display response or error messages */}
      {responseMessage && <p className="text-success text-center">{responseMessage}</p>}
      {error && <p className="text-danger text-center">{error}</p>}
    </SignBox>
  );
}

export default SignIn;
