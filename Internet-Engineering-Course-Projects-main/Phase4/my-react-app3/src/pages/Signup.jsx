import React, { useState } from 'react';
import SignBox from '../components/SignBox';
import 'bootstrap/dist/css/bootstrap.min.css';
import '../Static/css/styles.css';
import { Eye, EyeSlash } from 'react-bootstrap-icons';
import axios from 'axios';
import customerIcon from '../Static/images/Customer Icon.png';
import managerIcon from '../Static/images/Manager Icon.png';
import { useNavigate } from 'react-router-dom';

function SignUp() {
  const [formData, setFormData] = useState({
    username: '',
    password: '',
    email: '',
    country: '',
    city: '',
    role: 'customer'
  });
  const [showPassword, setShowPassword] = useState(false);
  const [responseMessage, setResponseMessage] = useState('');
  const [errors, setErrors] = useState({
    username: '',
    email: '',
    password: '',
    general: ''
  });
  const [fieldErrors, setFieldErrors] = useState({
    username: false,
    email: false,
    password: false
  });

  const navigate = useNavigate();

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
    setErrors(prev => ({
      ...prev,
      [name]: ''
    }));
    setFieldErrors(prev => ({
      ...prev,
      [name]: false
    }));
  };

  const handleRoleChange = (role) => {
    setFormData(prev => ({
      ...prev,
      role
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setResponseMessage('');
    setErrors({ username: '', email: '', password: '', general: '' });
    setFieldErrors({ username: false, email: false, password: false });

    const payload = {
      role: formData.role,
      username: formData.username,
      password: formData.password,
      email: formData.email,
      address: {
        country: formData.country,
        city: formData.city
      }
    };

    try {
      const response = await axios.post('http://127.0.0.1:8080/api/users', payload);
      const fullResponse = response.data;

      if (fullResponse.status === "true") {
        setResponseMessage(fullResponse.message || 'User added successfully.');
        setFieldErrors({
          username: false,
          email: false,
          password: false,
        });
        navigate('/');
      } else {
        const errorMessage = fullResponse.message || 'An error occurred.';
        setResponseMessage(errorMessage);

        // بررسی خطاهای خاص برای username یا email یا password
        if (errorMessage === 'Username is already taken!') {
          setErrors(prev => ({ ...prev, username: errorMessage }));
          setFieldErrors(prev => ({ ...prev, username: true }));
        } else if (errorMessage === 'Email is already taken!') {
          setErrors(prev => ({ ...prev, email: errorMessage }));
          setFieldErrors(prev => ({ ...prev, email: true }));
        } else if (errorMessage === 'Username should only contain numbers, _, - and English letters!') {
          setErrors(prev => ({ ...prev, username: errorMessage }));
          setFieldErrors(prev => ({ ...prev, username: true }));
        } else if (errorMessage === 'Password is too short!') {
          setErrors(prev => ({ ...prev, password: errorMessage }));
          setFieldErrors(prev => ({ ...prev, password: true }));
        } else {
          setErrors(prev => ({ ...prev, general: errorMessage }));
        }
      }
    } catch (err) {
      const errorMessage = err.response?.data?.message || 'Sign up failed. Please try again.';
      setResponseMessage(errorMessage);

      if (errorMessage === 'Username is already taken!') {
        setErrors(prev => ({ ...prev, username: errorMessage }));
        setFieldErrors(prev => ({ ...prev, username: true }));
      } else if (errorMessage === 'Email is already taken!') {
        setErrors(prev => ({ ...prev, email: errorMessage }));
        setFieldErrors(prev => ({ ...prev, email: true }));
      } else if (errorMessage === 'Username should only contain numbers, _, - and English letters!') {
        setErrors(prev => ({ ...prev, username: errorMessage }));
        setFieldErrors(prev => ({ ...prev, username: true }));
      } else if (errorMessage === 'Password is too short!') {
        setErrors(prev => ({ ...prev, password: errorMessage }));
        setFieldErrors(prev => ({ ...prev, password: true }));
      } else {
        setErrors(prev => ({ ...prev, general: errorMessage }));
      }
      console.error('Error:', err);
    }
  };

  const togglePasswordVisibility = () => {
    setShowPassword(!showPassword);
  };

  const isButtonDisabled = !formData.username.trim() || !formData.password.trim() || !formData.email.trim() || !formData.country.trim() || !formData.city.trim();

  return (
    <SignBox
      title="Sign Up"
      subtitle="MioBook"
      linkText="Already have an account?"
      linkTo="/signin"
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
          {errors.username && <p className="text-danger mt-1">{errors.username}</p>}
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
          {errors.password && <p className="text-danger mt-1">{errors.password}</p>}
        </div>
        <div className="form-group mb-3">
          <input
            type="email"
            name="email"
            className={`form-control ${fieldErrors.email ? 'error' : ''}`}
            placeholder="Email"
            value={formData.email}
            onChange={handleChange}
            required
          />
          {errors.email && <p className="text-danger mt-1">{errors.email}</p>}
        </div>
        <div className="form-group-row d-flex gap-3 mb-3">
          <input
            type="text"
            name="country"
            className="form-control"
            placeholder="Country"
            value={formData.country}
            onChange={handleChange}
            required
          />
          <input
            type="text"
            name="city"
            className="form-control"
            placeholder="City"
            value={formData.city}
            onChange={handleChange}
            required
          />
        </div>
        <h6 className="mb-3">I am</h6>
        <div className="form-group-row d-flex gap-3 mb-3">
          <div
            className={`toggle-button ${formData.role === 'customer' ? 'active' : ''}`}
            onClick={() => handleRoleChange('customer')}
          >
            <img src={customerIcon} alt="Customer Icon" /> Customer
          </div>
          <div
            className={`toggle-button ${formData.role === 'manager' ? 'active' : ''}`}
            onClick={() => handleRoleChange('manager')}
          >
            <img src={managerIcon} alt="Manager Icon" /> Manager
          </div>
        </div>
        <button
          type="submit"
          className="form-control btn btn-primary mb-3"
          disabled={isButtonDisabled}
        >
          Sign Up
        </button>
      </form>

      {responseMessage && (
        <p className={responseMessage === 'User added successfully.' ? 'text-success text-center' : 'text-danger text-center'}>
          {responseMessage}
        </p>
      )}
    </SignBox>
  );
}

export default SignUp;
