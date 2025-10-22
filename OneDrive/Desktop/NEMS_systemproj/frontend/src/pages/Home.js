import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import eventService from '../services/eventService';
import { useAuth } from '../context/AuthContext';
import './Home.css';

const Home = () => {
  const [upcomingEvents, setUpcomingEvents] = useState([]);
  const [loading, setLoading] = useState(true);
  const { isAuthenticated } = useAuth();

  useEffect(() => {
    fetchUpcomingEvents();
  }, []);

  const fetchUpcomingEvents = async () => {
    try {
      const response = await eventService.getUpcomingEvents(0, 6);
      setUpcomingEvents(response.content || []);
    } catch (error) {
      console.error('Error fetching events:', error);
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      weekday: 'short',
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  return (
    <div className="home">
      <section className="hero">
        <div className="hero-content">
          <h1>Welcome to Your Neighborhood</h1>
          <p>Discover, create, and participate in community events that bring neighbors together</p>
          {!isAuthenticated && (
            <div className="hero-actions">
              <Link to="/register" className="btn btn-primary btn-large">Get Started</Link>
              <Link to="/events" className="btn btn-secondary btn-large">Browse Events</Link>
            </div>
          )}
        </div>
      </section>

      <section className="features">
        <h2>Why Choose NEMS?</h2>
        <div className="features-grid">
          <div className="feature-card">
            <div className="feature-icon">🎉</div>
            <h3>Discover Events</h3>
            <p>Find exciting community events happening in your neighborhood</p>
          </div>
          <div className="feature-card">
            <div className="feature-icon">📅</div>
            <h3>Easy Planning</h3>
            <p>Create and manage events with our intuitive planning tools</p>
          </div>
          <div className="feature-card">
            <div className="feature-icon">👥</div>
            <h3>Connect</h3>
            <p>Meet your neighbors and build stronger community connections</p>
          </div>
          <div className="feature-card">
            <div className="feature-icon">🏘️</div>
            <h3>Zone Management</h3>
            <p>Organized by neighborhood zones for better local coordination</p>
          </div>
        </div>
      </section>

      <section className="upcoming-events">
        <div className="section-header">
          <h2>Upcoming Events</h2>
          <Link to="/events" className="btn btn-primary">View All Events</Link>
        </div>
        
        {loading ? (
          <div className="loading">
            <div className="spinner"></div>
          </div>
        ) : (
          <div className="events-grid">
            {upcomingEvents.length > 0 ? (
              upcomingEvents.map(event => (
                <div key={event.id} className="event-card">
                  <div className="event-category">{event.category}</div>
                  <h3>{event.title}</h3>
                  <p className="event-description">{event.description}</p>
                  <div className="event-details">
                    <div className="event-date">📅 {formatDate(event.startDatetime)}</div>
                    <div className="event-location">📍 {event.location}</div>
                    <div className="event-capacity">👥 {event.currentRegistrations}/{event.maxCapacity}</div>
                  </div>
                  <Link to={`/events/${event.id}`} className="btn btn-primary">View Details</Link>
                </div>
              ))
            ) : (
              <div className="no-events">
                <p>No upcoming events at the moment. Check back soon!</p>
              </div>
            )}
          </div>
        )}
      </section>
    </div>
  );
};

export default Home;