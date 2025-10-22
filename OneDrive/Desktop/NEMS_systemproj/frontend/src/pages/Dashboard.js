import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import eventService from '../services/eventService';
import Toast from '../components/Toast';
import './Dashboard.css';

const Dashboard = () => {
  const { user } = useAuth();
  const [myEvents, setMyEvents] = useState([]);
  const [upcomingEvents, setUpcomingEvents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [toast, setToast] = useState(null);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      setLoading(true);
      
      // Fetch upcoming events
      const upcomingResponse = await eventService.getUpcomingEvents(0, 5);
      setUpcomingEvents(upcomingResponse.content || []);

      // Fetch user's events if they're an organizer
      if (user?.role === 'EVENT_ORGANIZER' || user?.role === 'ZONE_COORDINATOR' || user?.role === 'COMMUNITY_MANAGER' || user?.role === 'ADMIN') {
        const myEventsResponse = await eventService.getMyEvents(0, 5);
        setMyEvents(myEventsResponse.content || []);
      }
    } catch (error) {
      console.error('Error fetching dashboard data:', error);
    } finally {
      setLoading(false);
    }
  };

  const showToast = (message, type = 'success') => {
    setToast({ message, type });
  };

  const handleSubmitEvent = async (eventId) => {
    try {
      await eventService.submitEvent(eventId);
      showToast('Event submitted for approval!', 'success');
      fetchDashboardData();
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to submit event. Please try again.';
      showToast(message, 'error');
    }
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      weekday: 'short',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const getRoleDisplayName = (role) => {
    const roleNames = {
      RESIDENT: 'Resident',
      EVENT_ORGANIZER: 'Event Organizer',
      ZONE_COORDINATOR: 'Zone Coordinator',
      COMMUNITY_MANAGER: 'Community Manager',
      ADMIN: 'Administrator'
    };
    return roleNames[role] || role;
  };

  if (loading) {
    return (
      <div className="loading">
        <div className="spinner"></div>
      </div>
    );
  }

  return (
    <div className="dashboard">
      <div className="dashboard-header">
        <h1>Welcome back, {user?.firstName}!</h1>
        <p>Your neighborhood community dashboard</p>
      </div>

      <div className="dashboard-stats">
        <div className="stat-card">
          <div className="stat-icon">👤</div>
          <div className="stat-content">
            <h3>Your Role</h3>
            <p>{getRoleDisplayName(user?.role)}</p>
          </div>
        </div>
        
        <div className="stat-card">
          <div className="stat-icon">🏘️</div>
          <div className="stat-content">
            <h3>Zone</h3>
            <p>{user?.zoneName || 'Not assigned'}</p>
          </div>
        </div>
        
        <div className="stat-card">
          <div className="stat-icon">📅</div>
          <div className="stat-content">
            <h3>Upcoming Events</h3>
            <p>{upcomingEvents.length}</p>
          </div>
        </div>
        
        {(user?.role === 'EVENT_ORGANIZER' || user?.role === 'ZONE_COORDINATOR' || user?.role === 'COMMUNITY_MANAGER' || user?.role === 'ADMIN') && (
          <div className="stat-card">
            <div className="stat-icon">🎯</div>
            <div className="stat-content">
              <h3>My Events</h3>
              <p>{myEvents.length}</p>
            </div>
          </div>
        )}
      </div>

      <div className="dashboard-content">
        <div className="dashboard-section">
          <div className="section-header">
            <h2>Upcoming Events</h2>
            <Link to="/events" className="btn btn-primary">View All</Link>
          </div>
          
          {upcomingEvents.length > 0 ? (
            <div className="events-list">
              {upcomingEvents.map(event => (
                <div key={event.id} className="event-item">
                  <div className="event-info">
                    <h4>{event.title}</h4>
                    <p className="event-date">{formatDate(event.startDatetime)}</p>
                    <p className="event-location">{event.location}</p>
                  </div>
                  <div className="event-actions">
                    <Link to={`/events/${event.id}`} className="btn btn-secondary btn-sm">
                      View Details
                    </Link>
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <div className="empty-state">
              <p>No upcoming events at the moment.</p>
            </div>
          )}
        </div>

        {(user?.role === 'EVENT_ORGANIZER' || user?.role === 'ZONE_COORDINATOR' || user?.role === 'COMMUNITY_MANAGER' || user?.role === 'ADMIN') && (
          <div className="dashboard-section">
            <div className="section-header">
              <h2>My Events</h2>
              <Link to="/create-event" className="btn btn-success">Create Event</Link>
            </div>
            
            {myEvents.length > 0 ? (
              <div className="events-list">
                {myEvents.map(event => (
                  <div key={event.id} className="event-item">
                    <div className="event-info">
                      <h4>{event.title}</h4>
                      <p className="event-date">{formatDate(event.startDatetime)}</p>
                      <span className={`status-badge status-${event.status?.toLowerCase()}`}>
                        {event.status}
                      </span>
                    </div>
                    <div className="event-actions">
                      {event.status === 'DRAFT' && (
                        <button 
                          onClick={() => handleSubmitEvent(event.id)}
                          className="btn btn-success btn-sm"
                        >
                          Submit
                        </button>
                      )}
                      <Link to={`/events/${event.id}`} className="btn btn-secondary btn-sm">
                        Manage
                      </Link>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="empty-state">
                <p>You haven't created any events yet.</p>
                <Link to="/create-event" className="btn btn-primary">Create Your First Event</Link>
              </div>
            )}
          </div>
        )}

        <div className="dashboard-section">
          <div className="section-header">
            <h2>Quick Actions</h2>
          </div>
          
          <div className="quick-actions">
            <Link to="/events" className="action-card">
              <div className="action-icon">🎉</div>
              <h4>Browse Events</h4>
              <p>Discover community events</p>
            </Link>
            
            {(user?.role === 'EVENT_ORGANIZER' || user?.role === 'ZONE_COORDINATOR' || user?.role === 'COMMUNITY_MANAGER' || user?.role === 'ADMIN') && (
              <Link to="/create-event" className="action-card">
                <div className="action-icon">➕</div>
                <h4>Create Event</h4>
                <p>Organize a new event</p>
              </Link>
            )}
            
            <Link to="/profile" className="action-card">
              <div className="action-icon">⚙️</div>
              <h4>Profile Settings</h4>
              <p>Update your information</p>
            </Link>
          </div>
        </div>
      </div>
      {toast && (
        <Toast 
          message={toast.message} 
          type={toast.type} 
          onClose={() => setToast(null)} 
        />
      )}
    </div>
  );
};

export default Dashboard;