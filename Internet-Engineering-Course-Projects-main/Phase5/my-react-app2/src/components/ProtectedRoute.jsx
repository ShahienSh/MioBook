import React, { useState, useEffect } from 'react';
import { Navigate, Outlet } from 'react-router-dom';
import axios from 'axios';

const ProtectedRoute = () => {
  const [isAuthenticated, setIsAuthenticated] = useState(null);

  useEffect(() => {
    const checkAuth = async () => {
      try {
        const response = await axios.get('http://127.0.0.1:8080/api/users/auth');
        const { success } = response.data;
        setIsAuthenticated(success === "true");
      } catch (err) {
        console.error('Auth check failed:', err);
        setIsAuthenticated(false);
      }
    };

    checkAuth();
  }, []);

  // While authentication is being checked, you can show a loading state
  if (isAuthenticated === null) {
    return <div>Loading...</div>;
  }

  // If authenticated, render the child routes; otherwise, redirect to signin
  return isAuthenticated ? <Outlet /> : <Navigate to="/signin" replace />;
};

export default ProtectedRoute;