import React, { useEffect, useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import auth from '../utils/auth';

function GoogleCallback() {
  const navigate = useNavigate();
  const location = useLocation();
  const [error, setError] = useState('');

  useEffect(() => {
    const handleCallback = async () => {
      const params = new URLSearchParams(location.search);
      const code = params.get('code');

      if (code) {
        try {
          const result = await auth.handleGoogleCallback(code);
          if (result.success) {
            navigate('/');
          } else {
            setError(result.message || 'Google login failed');
            setTimeout(() => navigate('/signin'), 2000);
          }
        } catch (err) {
          console.error('Error during Google callback:', err);
          setError('An error occurred during Google login');
          setTimeout(() => navigate('/signin'), 2000);
        }
      } else {
        setError('No authorization code received from Google');
        setTimeout(() => navigate('/signin'), 2000);
      }
    };

    handleCallback();
  }, [location, navigate]);

  return (
    <div style={{
      display: 'flex',
      justifyContent: 'center',
      alignItems: 'center',
      height: '100vh',
      flexDirection: 'column',
      backgroundColor: '#f5f5f5'
    }}>
      <div style={{
        width: '40px',
        height: '40px',
        border: '4px solid #f3f3f3',
        borderTop: '4px solid #3498db',
        borderRadius: '50%',
        animation: 'spin 1s linear infinite',
        marginBottom: '20px'
      }} />
      <h2>Processing Google login...</h2>
      {error && <p style={{ color: 'red', marginTop: '10px' }}>{error}</p>}
      <style>
        {`
          @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
          }
        `}
      </style>
    </div>
  );
}

export default GoogleCallback; 