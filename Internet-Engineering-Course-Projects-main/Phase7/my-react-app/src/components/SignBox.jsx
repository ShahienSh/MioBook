import React from 'react';
import { Link } from 'react-router-dom';
import 'bootstrap/dist/css/bootstrap.min.css';
import '../Static/css/styles.css';

function SignBox({ title, subtitle, children, linkText, linkTo }) {
  return (
    <div className="d-flex justify-content-center align-items-center" style={{ minHeight: 'calc(100vh - 46px)' }}>
      <div className="block bg-white rounded-4 p-4 shadow-sm">
        <div className="text-group">
          <h2>{title}</h2>
          <p>{subtitle}</p>
        </div>
        {children}
        <p className="text-center">
          {linkText} <Link to={linkTo}>{linkTo === '/signup' ? 'Sign Up' : 'Sign In'}</Link>
        </p>
      </div>
    </div>
  );
}

export default SignBox;