import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';

function Profile() {
  const navigate = useNavigate();

  useEffect(() => {
    const checkUserRole = async () => {
      try {
        // Step 1: Get authenticated user
        const authRes = await axios.get('http://127.0.0.1:8080/api/users/auth', { withCredentials: true });
        const username = authRes.data.data;

        // Step 2: Get user details
        const userDetailsRes = await axios.get(`http://127.0.0.1:8080/api/users/${username}`);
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
