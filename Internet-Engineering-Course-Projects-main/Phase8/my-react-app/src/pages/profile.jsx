import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import auth from '../utils/auth';

function Profile() {
  const navigate = useNavigate();

  useEffect(() => {
    const checkUserRole = async () => {
      try {
        // Step 1: Get authenticated user
        const authRes = await auth.api.get('/users/auth');
        
        if (authRes.data.success === "true" && authRes.data.data) {
          const username = authRes.data.data.username;

          // Step 2: Get user details
          const userDetailsRes = await auth.api.get(`/users/${username}`);
          
          if (userDetailsRes.data.success === "true" && userDetailsRes.data.data) {
            const role = userDetailsRes.data.data.role;

            // Step 3: Redirect based on role
            if (role === 'customer') {
              navigate('/customer');
            } else if (role === 'admin') {
              navigate('/admin');
            } else {
              // Default fallback (optional)
              navigate('/');
            }
          } else {
            throw new Error('Failed to fetch user details');
          }
        } else {
          throw new Error('Authentication failed');
        }
      } catch (error) {
        console.error('Error determining user role:', error);
        navigate('/signin'); // or an error page
      }
    };

    checkUserRole();
  }, [navigate]);

  return <div>Loading...</div>; // Temporary fallback
}

export default Profile;
