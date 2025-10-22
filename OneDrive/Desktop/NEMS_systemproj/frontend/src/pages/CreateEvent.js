import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import eventService from '../services/eventService';
import Toast from '../components/Toast';
import './CreateEvent.css';

const CreateEvent = () => {
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    category: 'SOCIAL',
    startDatetime: '',
    endDatetime: '',
    location: '',
    maxCapacity: '',
    registrationDeadline: '',
    isRecurring: false
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [toast, setToast] = useState(null);
  const navigate = useNavigate();

  const showToast = (message, type = 'success') => {
    setToast({ message, type });
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData({
      ...formData,
      [name]: value
    });
    
    // Clear error when user starts typing
    if (error) {
      setError('');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    // Validate dates
    const startDate = new Date(formData.startDatetime);
    const endDate = new Date(formData.endDatetime);
    const now = new Date();
    
    if (startDate <= now) {
      setError('Start date must be in the future');
      setLoading(false);
      return;
    }
    
    if (endDate <= startDate) {
      setError('End date must be after start date');
      setLoading(false);
      return;
    }
    
    if (formData.registrationDeadline) {
      const regDeadline = new Date(formData.registrationDeadline);
      if (regDeadline >= startDate) {
        setError('Registration deadline must be before event start date');
        setLoading(false);
        return;
      }
    }

    try {
      const eventData = {
        ...formData,
        maxCapacity: parseInt(formData.maxCapacity),
        startDatetime: startDate.toISOString(),
        endDatetime: endDate.toISOString(),
        registrationDeadline: formData.registrationDeadline ? 
          new Date(formData.registrationDeadline).toISOString() : null,
        isRecurring: formData.isRecurring || false
      };

      await eventService.createEvent(eventData);
      showToast('Event created successfully!', 'success');
      setTimeout(() => {
        navigate('/dashboard');
      }, 1500);
    } catch (error) {
      setError(error.response?.data?.message || 'Failed to create event. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="create-event-page">
      <div className="create-event-header">
        <h1>Create New Event</h1>
        <p>Organize a community event for your neighborhood</p>
      </div>

      <div className="create-event-form-container">
        <form onSubmit={handleSubmit} className="create-event-form">
          <div className="form-group">
            <label htmlFor="title" className="form-label">Event Title *</label>
            <input
              type="text"
              id="title"
              name="title"
              value={formData.title}
              onChange={handleChange}
              className="form-control"
              required
              placeholder="Enter event title"
            />
          </div>

          <div className="form-group">
            <label htmlFor="description" className="form-label">Description *</label>
            <textarea
              id="description"
              name="description"
              value={formData.description}
              onChange={handleChange}
              className="form-control"
              rows="4"
              required
              placeholder="Describe your event"
            />
          </div>

          <div className="form-row">
            <div className="form-group">
              <label htmlFor="category" className="form-label">Category *</label>
              <select
                id="category"
                name="category"
                value={formData.category}
                onChange={handleChange}
                className="form-control"
                required
              >
                <option value="SOCIAL">Social</option>
                <option value="EDUCATIONAL">Educational</option>
                <option value="RECREATIONAL">Recreational</option>
                <option value="CIVIC">Civic</option>
                <option value="EMERGENCY">Emergency</option>
              </select>
            </div>

            <div className="form-group">
              <label htmlFor="maxCapacity" className="form-label">Max Capacity *</label>
              <input
                type="number"
                id="maxCapacity"
                name="maxCapacity"
                value={formData.maxCapacity}
                onChange={handleChange}
                className="form-control"
                required
                min="1"
                placeholder="Maximum attendees"
              />
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="location" className="form-label">Location *</label>
            <input
              type="text"
              id="location"
              name="location"
              value={formData.location}
              onChange={handleChange}
              className="form-control"
              required
              placeholder="Event location"
            />
          </div>

          <div className="form-row">
            <div className="form-group">
              <label htmlFor="startDatetime" className="form-label">Start Date & Time *</label>
              <input
                type="datetime-local"
                id="startDatetime"
                name="startDatetime"
                value={formData.startDatetime}
                onChange={handleChange}
                className="form-control"
                min={new Date().toISOString().slice(0, 16)}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="endDatetime" className="form-label">End Date & Time *</label>
              <input
                type="datetime-local"
                id="endDatetime"
                name="endDatetime"
                value={formData.endDatetime}
                onChange={handleChange}
                className="form-control"
                min={formData.startDatetime || new Date(new Date().getTime() + 60000).toISOString().slice(0, 16)}
                required
              />
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="registrationDeadline" className="form-label">Registration Deadline</label>
            <input
              type="datetime-local"
              id="registrationDeadline"
              name="registrationDeadline"
              value={formData.registrationDeadline}
              onChange={handleChange}
              className="form-control"
              max={formData.startDatetime}
            />
            <small className="form-text">Must be before event start date</small>
          </div>

          <div className="form-group">
            <label className="checkbox-label">
              <input
                type="checkbox"
                name="isRecurring"
                checked={formData.isRecurring}
                onChange={(e) => setFormData({...formData, isRecurring: e.target.checked})}
              />
              <span>This is a recurring event</span>
            </label>
          </div>

          {error && <div className="error">{error}</div>}

          <div className="form-actions">
            <button 
              type="button" 
              onClick={() => navigate('/dashboard')}
              className="btn btn-secondary"
            >
              Cancel
            </button>
            <button 
              type="submit" 
              className="btn btn-primary"
              disabled={loading}
            >
              {loading ? 'Creating Event...' : 'Create Event'}
            </button>
          </div>
        </form>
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

export default CreateEvent;