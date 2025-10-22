import api from './api';

const eventService = {
  getAllEvents: async (page = 0, size = 10, sortBy = 'startDatetime', sortDirection = 'asc') => {
    const response = await api.get(`/events?page=${page}&size=${size}&sortBy=${sortBy}&sortDirection=${sortDirection}`);
    return response.data;
  },

  getUpcomingEvents: async (page = 0, size = 10) => {
    const response = await api.get(`/events/upcoming?page=${page}&size=${size}`);
    return response.data;
  },

  getEventById: async (id) => {
    const response = await api.get(`/events/${id}`);
    return response.data;
  },

  searchEvents: async (keyword, page = 0, size = 10) => {
    const response = await api.get(`/events/search?keyword=${keyword}&page=${page}&size=${size}`);
    return response.data;
  },

  createEvent: async (eventData) => {
    const response = await api.post('/events', eventData);
    return response.data;
  },

  updateEvent: async (id, eventData) => {
    const response = await api.put(`/events/${id}`, eventData);
    return response.data;
  },

  deleteEvent: async (id) => {
    const response = await api.delete(`/events/${id}`);
    return response.data;
  },

  registerForEvent: async (id) => {
    const response = await api.post(`/events/${id}/register`);
    return response.data;
  },

  approveEvent: async (id) => {
    const response = await api.post(`/events/${id}/approve`);
    return response.data;
  },

  declineEvent: async (id) => {
    const response = await api.post(`/events/${id}/decline`);
    return response.data;
  },

  submitEvent: async (id) => {
    const response = await api.post(`/events/${id}/submit`);
    return response.data;
  },

  getMyEvents: async (page = 0, size = 10) => {
    const response = await api.get(`/events/my-events?page=${page}&size=${size}`);
    return response.data;
  }
};

export default eventService;