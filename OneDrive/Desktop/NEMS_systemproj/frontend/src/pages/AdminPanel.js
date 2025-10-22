import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import userService from '../services/userService';
import eventService from '../services/eventService';
import api from '../services/api';
import Toast from '../components/Toast';
import Pagination from '../components/Pagination';
import './AdminPanel.css';

const AdminPanel = () => {
  const { user } = useAuth();
  const [users, setUsers] = useState([]);
  const [events, setEvents] = useState([]);
  const [zones, setZones] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('users');
  const [toast, setToast] = useState(null);
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [pageSize] = useState(10);

  useEffect(() => {
    fetchData();
  }, [currentPage]);

  const handlePageChange = (page) => {
    setCurrentPage(page);
  };

  const fetchData = async (page = currentPage) => {
    try {
      setLoading(true);
      const [usersResponse, eventsResponse, zonesResponse] = await Promise.all([
        userService.getAllUsers(page, pageSize),
        eventService.getAllEvents(page, pageSize),
        api.get('/zones').then(res => res.data).catch(() => [])
      ]);
      setUsers(usersResponse.content || []);
      setEvents(eventsResponse.content || []);
      setZones(zonesResponse || []);
      setTotalPages(Math.max(usersResponse.totalPages || 0, eventsResponse.totalPages || 0));
    } catch (error) {
      console.error('Error fetching data:', error);
    } finally {
      setLoading(false);
    }
  };

  const showToast = (message, type = 'success') => {
    setToast({ message, type });
  };

  const handleApproveEvent = async (eventId) => {
    try {
      await eventService.approveEvent(eventId);
      showToast('Event approved successfully!', 'success');
      fetchData();
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to approve event. Please try again.';
      showToast(message, 'error');
    }
  };

  const handleDeclineEvent = async (eventId) => {
    try {
      await eventService.declineEvent(eventId);
      showToast('Event declined successfully!', 'success');
      fetchData();
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to decline event. Please try again.';
      showToast(message, 'error');
    }
  };

  const handleZoneAssignment = async (userId, zoneId) => {
    try {
      setLoading(true);
      await userService.assignUserToZone(userId, zoneId);
      showToast('Zone assigned successfully!', 'success');
      await fetchData();
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to assign zone. Please try again.';
      showToast(message, 'error');
    } finally {
      setLoading(false);
    }
  };

  const handleCoordinatorAssignment = async (zoneId, coordinatorId) => {
    try {
      setLoading(true);
      await api.put(`/zones/${zoneId}/coordinator?coordinatorId=${coordinatorId}`);
      showToast('Coordinator assigned successfully!', 'success');
      await fetchData();
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to assign coordinator. Please try again.';
      showToast(message, 'error');
    } finally {
      setLoading(false);
    }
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

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  };

  if (loading) {
    return (
      <div className="loading">
        <div className="spinner"></div>
      </div>
    );
  }

  return (
    <div className="admin-panel">
      <div className="admin-header">
        <h1>Admin Panel</h1>
        <p>Manage users and events</p>
      </div>

      <div className="admin-tabs">
        <button 
          className={`tab-btn ${activeTab === 'users' ? 'active' : ''}`}
          onClick={() => setActiveTab('users')}
        >
          Users ({users.length})
        </button>
        <button 
          className={`tab-btn ${activeTab === 'events' ? 'active' : ''}`}
          onClick={() => setActiveTab('events')}
        >
          Events ({events.length})
        </button>
        <button 
          className={`tab-btn ${activeTab === 'zones' ? 'active' : ''}`}
          onClick={() => setActiveTab('zones')}
        >
          Zones ({zones.length})
        </button>
      </div>

      <div className="admin-content">
        {activeTab === 'users' && (
          <div className="users-section">
            <h2>User Management</h2>
            <div className="table-container">
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>Name</th>
                    <th>Username</th>
                    <th>Email</th>
                    <th>Role</th>
                    <th>Zone</th>
                    <th>Status</th>
                    <th>Joined</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {users.map(user => (
                    <tr key={user.id}>
                      <td>{user.firstName} {user.lastName}</td>
                      <td>{user.username}</td>
                      <td>{user.email}</td>
                      <td>
                        <span className={`role-badge role-${user.role?.toLowerCase()}`}>
                          {getRoleDisplayName(user.role)}
                        </span>
                      </td>
                      <td>{user.zoneName || 'Not assigned'}</td>
                      <td>
                        <span className={`status-badge ${user.isActive ? 'status-active' : 'status-inactive'}`}>
                          {user.isActive ? 'Active' : 'Inactive'}
                        </span>
                      </td>
                      <td>{formatDate(user.createdDate)}</td>
                      <td>
                        <select 
                          value={user.zoneId || ''}
                          onChange={(e) => handleZoneAssignment(user.id, e.target.value || null)}
                          className="zone-select"
                        >
                          <option value="">No Zone</option>
                          {zones.map(zone => (
                            <option key={zone.id} value={zone.id}>
                              {zone.zoneName}
                            </option>
                          ))}
                        </select>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination 
              currentPage={currentPage}
              totalPages={totalPages}
              onPageChange={handlePageChange}
            />
          </div>
        )}

        {activeTab === 'events' && (
          <div className="events-section">
            <h2>Event Management</h2>
            {events.filter(event => event.status === 'PENDING_APPROVAL').length > 0 && (
              <div className="pending-events-alert">
                <strong>⚠️ {events.filter(event => event.status === 'PENDING_APPROVAL').length} event(s) pending approval</strong>
              </div>
            )}
            <div className="table-container">
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>Title</th>
                    <th>Organizer</th>
                    <th>Category</th>
                    <th>Date</th>
                    <th>Capacity</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {events.map(event => (
                    <tr key={event.id}>
                      <td>{event.title}</td>
                      <td>{event.organizerName}</td>
                      <td>
                        <span className={`category-badge category-${event.category?.toLowerCase()}`}>
                          {event.category}
                        </span>
                      </td>
                      <td>{formatDate(event.startDatetime)}</td>
                      <td>{event.currentRegistrations}/{event.maxCapacity}</td>
                      <td>
                        <span className={`status-badge status-${event.status?.toLowerCase()}`}>
                          {event.status}
                        </span>
                      </td>
                      <td>
                        {event.status === 'PENDING_APPROVAL' ? (
                          <div className="action-buttons">
                            <button 
                              onClick={() => handleApproveEvent(event.id)}
                              className="btn btn-success btn-sm"
                            >
                              Approve
                            </button>
                            <button 
                              onClick={() => handleDeclineEvent(event.id)}
                              className="btn btn-danger btn-sm"
                            >
                              Decline
                            </button>
                          </div>
                        ) : (
                          <span className="no-actions">-</span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination 
              currentPage={currentPage}
              totalPages={totalPages}
              onPageChange={handlePageChange}
            />
          </div>
        )}

        {activeTab === 'zones' && (
          <div className="zones-section">
            <h2>Zone Management</h2>
            <div className="table-container">
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>Zone Name</th>
                    <th>Description</th>
                    <th>Population</th>
                    <th>Area Size</th>
                    <th>Coordinator</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {zones.map(zone => (
                    <tr key={zone.id}>
                      <td>{zone.zoneName}</td>
                      <td>{zone.description}</td>
                      <td>{zone.population || 'N/A'}</td>
                      <td>{zone.areaSize || 'N/A'}</td>
                      <td>{zone.coordinatorName || 'Not assigned'}</td>
                      <td>
                        <select 
                          value={zone.coordinatorId || ''}
                          onChange={(e) => handleCoordinatorAssignment(zone.id, e.target.value || null)}
                          className="zone-select"
                        >
                          <option value="">No Coordinator</option>
                          {users.filter(user => user.role === 'ZONE_COORDINATOR').map(user => (
                            <option key={user.id} value={user.id}>
                              {user.firstName} {user.lastName}
                            </option>
                          ))}
                        </select>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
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

export default AdminPanel;