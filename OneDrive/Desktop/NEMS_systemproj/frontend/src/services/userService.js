import api from './api';

const userService = {
  getCurrentUser: async () => {
    const response = await api.get('/users/me');
    return response.data;
  },

  updateProfile: async (userData) => {
    const response = await api.put('/users/me', userData);
    return response.data;
  },

  getAllUsers: async (page = 0, size = 10) => {
    const response = await api.get(`/users?page=${page}&size=${size}`);
    return response.data;
  },

  getUsersByZone: async (zoneId, page = 0, size = 10) => {
    const response = await api.get(`/users/zone/${zoneId}?page=${page}&size=${size}`);
    return response.data;
  },

  assignUserToZone: async (userId, zoneId) => {
    const response = await api.put(`/users/${userId}/zone?zoneId=${zoneId}`);
    return response.data;
  }
};

export default userService;