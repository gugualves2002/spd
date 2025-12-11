import api from './api';

export const avaliacaoService = {
  create: async (pontoId, data) => {
    const response = await api.post(`/avaliacoes`, { ...data, pontoId });
    return response.data;
  },

  update: async (pontoId, avaliacaoId, data) => {
    const response = await api.put(`/avaliacoes/${avaliacaoId}`, { ...data, pontoId });
    return response.data;
  },

  delete: async (pontoId, avaliacaoId) => {
    await api.delete(`/avaliacoes/${avaliacaoId}`);
  },

  getByPonto: async (pontoId) => {
    const response = await api.get(`/avaliacoes/ponto/${pontoId}`);
    return response.data;
  },
};

