import api from './api';

export const pontoTuristicoService = {
  getAll: async (params = {}) => {
    const response = await api.get('/pontos-turisticos', { params });
    return response.data;
  },

  getById: async (id) => {
    const response = await api.get(`/pontos-turisticos/${id}`);
    return response.data;
  },

  create: async (data) => {
    const response = await api.post('/pontos-turisticos', data);
    return response.data;
  },

  update: async (id, data) => {
    const response = await api.put(`/pontos-turisticos/${id}`, data);
    return response.data;
  },

  delete: async (id) => {
    await api.delete(`/pontos-turisticos/${id}`);
  },

  getComoChegar: async (id) => {
    const response = await api.get(`/pontos-turisticos/${id}/como-chegar`);
    return response.data;
  },

  search: async (filters) => {
    const response = await api.get('/pontos-turisticos/search', { params: filters });
    return response.data;
  },
};

