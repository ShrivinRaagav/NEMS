import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import eventService from '../services/eventService';
import { useAuth } from '../context/AuthContext';
import './Events.css';

const Events = () => {
  const [events, setEvents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const { isAuthenticated } = useAuth();

  useEffect(() => {
    fetchEvents();
  }, [currentPage]);

  const fetchEvents = async () => {
    try {
      setLoading(true);
      const response = await eventService.getAllEvents(currentPage, 12);
      setEvents(response.content || []);
      setTotalPages(response.totalPages || 0);
    } catch (error) {
      console.error('Error fetching events:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async (e) => {
    e.preventDefault();
    if (!searchTerm.trim()) {
      fetchEvents();
      return;
    }

    try {
      setLoading(true);
      const response = await eventService.searchEvents(searchTerm, 0, 12);
      setEvents(response.content || []);
      setTotalPages(response.totalPages || 0);
      setCurrentPage(0);
    } catch (error) {
      console.error('Error searching events:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async (eventId) => {
    if (!isAuthenticated) {
      if (window.confirm('Please login to register for events. Go to login page?')) {
        window.location.href = '/login';
      }
      return;
    }

    try {
      await eventService.registerForEvent(eventId);
      alert('Successfully registered for the event!');
      fetchEvents(); // Refresh to show updated registration count
    } catch (error) {
      const message = error.response?.data?.message || error.response?.data || 'Registration failed';
      alert(message);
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

  const getCategoryColor = (category) => {
    const colors = {
      SOCIAL: '#28a745',
      EDUCATIONAL: '#007bff',
      RECREATIONAL: '#ffc107',
      CIVIC: '#6f42c1',
      EMERGENCY: '#dc3545'
    };
    return colors[category] || '#6c757d';
  };

  return (
    <div className="events-page">
      <div className="events-header">
        <h1>Community Events</h1>
        <p>Discover and participate in neighborhood activities</p>
      </div>

      <div className="events-controls">
        <form onSubmit={handleSearch} className="search-form">
          <input
            type="text"
            placeholder="Search events..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="search-input"
          />
          <button type="submit" className="btn btn-primary">Search</button>
        </form>
      </div>

      {loading ? (
        <div className="loading">
          <div className="spinner"></div>
        </div>
      ) : (
        <>
          <div className="events-grid">
            {events.length > 0 ? (
              events.map(event => (
                <div key={event.id} className="event-card">
                  <div 
                    className="event-category"
                    style={{ backgroundColor: getCategoryColor(event.category) }}
                  >
                    {event.category}
                  </div>
                  
                  <div className="event-status">
                    <span className={`status-badge status-${event.status?.toLowerCase()}`}>
                      {event.status}
                    </span>
                  </div>

                  <h3 className="event-title">{event.title}</h3>
                  <p className="event-description">{event.description}</p>

                  <div className="event-details">
                    <div className="event-detail">
                      <span className="detail-icon">📅</span>
                      <span>{formatDate(event.startDatetime)}</span>
                    </div>
                    <div className="event-detail">
                      <span className="detail-icon">📍</span>
                      <span>{event.location}</span>
                    </div>
                    <div className="event-detail">
                      <span className="detail-icon">👥</span>
                      <span>{event.currentRegistrations}/{event.maxCapacity}</span>
                    </div>
                    {event.organizerName && (
                      <div className="event-detail">
                        <span className="detail-icon">👤</span>
                        <span>{event.organizerName}</span>
                      </div>
                    )}
                  </div>

                  <div className="event-actions">
                    <Link to={`/events/${event.id}`} className="btn btn-secondary">
                      View Details
                    </Link>
                    {isAuthenticated && event.status === 'APPROVED' && 
                     event.currentRegistrations < event.maxCapacity && (
                      <button 
                        onClick={() => handleRegister(event.id)}
                        className="btn btn-primary"
                      >
                        Register
                      </button>
                    )}
                  </div>
                </div>
              ))
            ) : (
              <div className="no-events">
                <h3>No events found</h3>
                <p>Try adjusting your search or check back later for new events.</p>
              </div>
            )}
          </div>

          {totalPages > 1 && (
            <div className="pagination">
              <button 
                onClick={() => setCurrentPage(prev => Math.max(0, prev - 1))}
                disabled={currentPage === 0}
                className="btn btn-secondary"
              >
                Previous
              </button>
              <span className="page-info">
                Page {currentPage + 1} of {totalPages}
              </span>
              <button 
                onClick={() => setCurrentPage(prev => Math.min(totalPages - 1, prev + 1))}
                disabled={currentPage === totalPages - 1}
                className="btn btn-secondary"
              >
                Next
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
};

export default Events;