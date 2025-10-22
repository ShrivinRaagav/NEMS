import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Layout.css';

const Layout = ({ children }) => {
  const { user, logout, isAuthenticated } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <div className="layout">
      <header className="header">
        <div className="container">
          <div className="header-content">
            <Link to="/" className="logo">
              <h1>NEMS</h1>
              <span>Neighborhood Events</span>
            </Link>
            
            <nav className="nav">
              <Link to="/events" className="nav-link">Events</Link>
              {isAuthenticated && (
                <>
                  <Link to="/dashboard" className="nav-link">Dashboard</Link>
                  {(user?.role === 'EVENT_ORGANIZER' || user?.role === 'ZONE_COORDINATOR' || user?.role === 'COMMUNITY_MANAGER' || user?.role === 'ADMIN') && (
                    <Link to="/create-event" className="nav-link">Create Event</Link>
                  )}
                  {(user?.role === 'ADMIN' || user?.role === 'COMMUNITY_MANAGER' || user?.role === 'ZONE_COORDINATOR') && (
                    <Link to="/admin" className="nav-link">Admin</Link>
                  )}
                </>
              )}
            </nav>

            <div className="auth-section">
              {isAuthenticated ? (
                <div className="user-menu">
                  <span className="user-name">Hello, {user?.firstName}</span>
                  <button onClick={handleLogout} className="btn btn-secondary">Logout</button>
                </div>
              ) : (
                <div className="auth-buttons">
                  <Link to="/login" className="btn btn-primary">Login</Link>
                  <Link to="/register" className="btn btn-secondary">Register</Link>
                </div>
              )}
            </div>
          </div>
        </div>
      </header>

      <main className="main">
        <div className="container">
          {children}
        </div>
      </main>

      <footer className="footer">
        <div className="container">
          <p>&copy; 2024 Neighborhood Event Management System. All rights reserved.</p>
        </div>
      </footer>
    </div>
  );
};

export default Layout;