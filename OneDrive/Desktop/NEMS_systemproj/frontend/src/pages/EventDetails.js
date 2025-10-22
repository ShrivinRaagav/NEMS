import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import eventService from '../services/eventService';
import { useAuth } from '../context/AuthContext';
import './EventDetails.css';

const EventDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, isAuthenticated } = useAuth();
  const [event, setEvent] = useState(null);
  const [loading, setLoading] = useState(true);
  const [registering, setRegistering] = useState(false);

  useEffect(() => {
    fetchEvent();
  }, [id]);

  const fetchEvent = async () => {
    try {
      const eventData = await eventService.getEventById(id);
      setEvent(eventData);
    } catch (error) {
      console.error('Error fetching event:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async () => {
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }

    setRegistering(true);
    try {
      await eventService.registerForEvent(id);
      alert('Successfully registered for the event!');
      fetchEvent(); // Refresh event data
    } catch (error) {
      alert(error.response?.data?.message || 'Registration failed');
    } finally {
      setRegistering(false);
    }
  };

  const handleApprove = async () => {
    try {
      await eventService.approveEvent(id);
      alert('Event approved successfully!');
      fetchEvent();
    } catch (error) {
      alert(error.response?.data?.message || 'Approval failed');
    }
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      weekday: 'long',
      year: 'numeric',
      month: 'long',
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

  if (loading) {
    return (
      <div className="loading">
        <div className="spinner"></div>
      </div>
    );
  }

  if (!event) {
    return (
      <div className="event-not-found">
        <h2>Event Not Found</h2>
        <p>The event you're looking for doesn't exist.</p>
        <button onClick={() => navigate('/events')} className="btn btn-primary">
          Back to Events
        </button>
      </div>
    );
  }

  const canRegister = isAuthenticated && 
    event.status === 'APPROVED' && 
    event.currentRegistrations < event.maxCapacity;

  const canApprove = user && 
    (user.role === 'COMMUNITY_MANAGER' || user.role === 'ADMIN') && 
    event.status === 'PENDING_APPROVAL';

  return (
    <div className="event-details">
      <div className="event-header">
        <button onClick={() => navigate('/events')} className="back-btn">
          ← Back to Events
        </button>
        
        <div className="event-meta">
          <div 
            className="event-category"
            style={{ backgroundColor: getCategoryColor(event.category) }}
          >
            {event.category}
          </div>
          <span className={`status-badge status-${event.status?.toLowerCase()}`}>
            {event.status}
          </span>
        </div>
      </div>

      <div className="event-content">
        <div className="event-main">
          <h1>{event.title}</h1>
          <p className="event-description">{event.description}</p>

          <div className="event-info-grid">
            <div className="info-item">
              <span className="info-icon">📅</span>
              <div>
                <strong>Start:</strong> {formatDate(event.startDatetime)}
              </div>
            </div>
            <div className="info-item">
              <span className="info-icon">🏁</span>
              <div>
                <strong>End:</strong> {formatDate(event.endDatetime)}
              </div>
            </div>
            <div className="info-item">
              <span className="info-icon">📍</span>
              <div>
                <strong>Location:</strong> {event.location}
              </div>
            </div>
            {event.venueName && (
              <div className="info-item">
                <span className="info-icon">🏢</span>
                <div>
                  <strong>Venue:</strong> {event.venueName}
                </div>
              </div>
            )}
            <div className="info-item">
              <span className="info-icon">👥</span>
              <div>
                <strong>Capacity:</strong> {event.currentRegistrations}/{event.maxCapacity}
              </div>
            </div>
            {event.organizerName && (
              <div className="info-item">
                <span className="info-icon">👤</span>
                <div>
                  <strong>Organizer:</strong> {event.organizerName}
                </div>
              </div>
            )}
            {event.registrationDeadline && (
              <div className="info-item">
                <span className="info-icon">⏰</span>
                <div>
                  <strong>Registration Deadline:</strong> {formatDate(event.registrationDeadline)}
                </div>
              </div>
            )}
          </div>
        </div>

        <div className="event-sidebar">
          <div className="registration-card">
            <h3>Registration</h3>
            <div className="capacity-bar">
              <div 
                className="capacity-fill"
                style={{ 
                  width: `${(event.currentRegistrations / event.maxCapacity) * 100}%` 
                }}
              ></div>
            </div>
            <p>{event.currentRegistrations} of {event.maxCapacity} spots filled</p>

            <div className="action-buttons">
              {canRegister && (
                <button 
                  onClick={handleRegister}
                  disabled={registering}
                  className="btn btn-primary btn-full"
                >
                  {registering ? 'Registering...' : 'Register for Event'}
                </button>
              )}

              {canApprove && (
                <button 
                  onClick={handleApprove}
                  className="btn btn-success btn-full"
                >
                  Approve Event
                </button>
              )}

              {!isAuthenticated && (
                <button 
                  onClick={() => navigate('/login')}
                  className="btn btn-primary btn-full"
                >
                  Login to Register
                </button>
              )}

              {event.status === 'DRAFT' && (
                <p className="status-message">This event is still in draft mode.</p>
              )}

              {event.status === 'PENDING_APPROVAL' && (
                <p className="status-message">This event is pending approval.</p>
              )}

              {event.currentRegistrations >= event.maxCapacity && (
                <p className="status-message">This event is full.</p>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default EventDetails;