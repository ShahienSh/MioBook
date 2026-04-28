// import { StrictMode } from 'react'
// import { createRoot } from 'react-dom/client'
// import './index.css'
// import App from './App.jsx'

// createRoot(document.getElementById('root')).render(
//   <StrictMode>
//     <App />
//   </StrictMode>,
// )



// import React from 'react';
// import ReactDOM from 'react-dom/client';
// import App from './App';
// import './styles/main.css';
// import './styles/tailwind.css' // Add this line
// import { AuthProvider } from './context/AuthContext';

// ReactDOM.createRoot(document.getElementById('root')).render(
//   <React.StrictMode>
//     <AuthProvider>
//       <App />
//     </AuthProvider>
//   </React.StrictMode>
// );

// App.jsx
import { BrowserRouter } from 'react-router-dom';
import { AuthProvider } from "./context/AuthProvider";

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        {/* Your routes and other components */}
      </AuthProvider>
    </BrowserRouter>
  );
}