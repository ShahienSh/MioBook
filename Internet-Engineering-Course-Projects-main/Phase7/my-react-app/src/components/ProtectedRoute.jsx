import React, { useState, useEffect } from 'react';
import { Navigate, Outlet } from 'react-router-dom';
import auth from '../utils/auth';

const ProtectedRoute = () => {
  const [authState, setAuthState] = useState({
    isAuthenticated: false,
    isLoading: true
  });

  useEffect(() => {
    const checkAuth = async () => {
      // First check if there's a token in localStorage
      if (!auth.isAuthenticated()) {
        console.log('ProtectedRoute: No auth token found, redirecting to login');
        setAuthState({ isAuthenticated: false, isLoading: false });
        return;
      }

      // Token exists - validate with backend
      try {
        const user = await auth.getCurrentUser();
        const isValid = user !== null;
        
        console.log('ProtectedRoute: Token validation result:', isValid ? 'Valid' : 'Invalid');
        
        setAuthState({ 
          isAuthenticated: isValid, 
          isLoading: false 
        });
      } catch (error) {
        console.error('ProtectedRoute: Auth validation error:', error.message);
        setAuthState({ isAuthenticated: false, isLoading: false });
      }
    };

    checkAuth();
  }, []);

  // Show loading state
  if (authState.isLoading) {
    return <div className="text-center p-5">Verifying your authentication...</div>;
  }
  
  // If authenticated, render protected content, otherwise redirect to login
  return authState.isAuthenticated ? <Outlet /> : <Navigate to="/signin" replace />;
};

export default ProtectedRoute;