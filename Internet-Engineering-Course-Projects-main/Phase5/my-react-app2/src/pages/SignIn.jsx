import React, { useState } from 'react';
import SignBox from '../components/SignBox';
import 'bootstrap/dist/css/bootstrap.min.css';
import '../Static/css/styles.css';
import { Eye, EyeSlash } from 'react-bootstrap-icons';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';

axios.defaults.withCredentials = true;

function SignIn() {
  const [formData, setFormData] = useState({
    username: '',
    password: '',
  });
  const [showPassword, setShowPassword] = useState(false);
  const [responseMessage, setResponseMessage] = useState(''); // To display success/error messages
  const [error, setError] = useState(''); // To display errors
  const [fieldErrors, setFieldErrors] = useState({
    username: false,
    password: false
  });

  const navigate = useNavigate();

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

    const payload = {
      username: formData.username,
      password: formData.password,
    };

    try {
      // Send POST request to backend for login
      const response = await axios.post('http://127.0.0.1:8080/api/users/login', payload);
      const fullResponse = response.data;

      if (fullResponse.success === "true") {
        // Store the token in localStorage if it exists
        if (fullResponse.token) {
          localStorage.setItem('authToken', fullResponse.token);
        }
        
        // Store username for future reference
        localStorage.setItem('username', formData.username);
        
        setResponseMessage(fullResponse.message || 'Login successful!');
        navigate('/'); // Redirect to home page on successful login
      } else {
        const errorMessage = fullResponse.message || 'Login failed. Please try again.';
        setError(errorMessage);

        if (errorMessage === 'Invalid username or password!') {
          setFieldErrors(prev => ({ ...prev, username: true, password: true }));
        }
      }
    } catch (err) {
      // Handle error
      const errorMessage = err.response?.data?.message || 'Login failed. Please try again.';
      setError(errorMessage);
      console.error('Error:', err);
    }
  };

  const togglePasswordVisibility = () => {
    setShowPassword(!showPassword);
  };

  const isButtonDisabled = !formData.username.trim() || !formData.password.trim();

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
      </form>
      
      {/* Display response or error messages */}
      {responseMessage && <p className="text-success text-center">{responseMessage}</p>}
      {error && <p className="text-danger text-center">{error}</p>}
    </SignBox>
  );
}

export default SignIn;
