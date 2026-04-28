import React from 'react';
import { Link } from 'react-router-dom';
import logo from '../Static/images/logo.png';
import errorImage from '../Static/images/404.png';
import 'bootstrap/dist/css/bootstrap.min.css';
import '../Static/css/styles.css';

function NotFound() {
  return (
    <div className="not-found-page">

      <br />
      <br />
      
      {/* 404 Content */}
      <div className="container welcome">
        <div className="row align-items-center">
          {/* Text on the Left */}
          <div className="col-md-8 p-4">
            <h1 className="display-4 text-dark">Oops! Page Not Found</h1>
            <p className="lead">The page you're looking for doesn't exist or has been moved.</p>
            <Link to="/" className="btn btn-primary mt-3">
              Return to Home
            </Link>
          </div>

          {/* Image on the Right */}
          <div className="col-md-4">
            <img className="img-fluid p-3" src={errorImage} alt="404 Error" />
          </div>
        </div>
      </div>

    </div>
  );
}

export default NotFound;