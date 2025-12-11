import api from './api';

export const comentarioService = {
  create: async (pontoId, data) => {
    const response = await api.post(`/comentarios`, { ...data, pontoId });
    return response.data;
  },

  update: async (pontoId, comentarioId, data) => {
    const response = await api.put(`/comentarios/${comentarioId}`, { ...data, pontoId });
    return response.data;
  },

  delete: async (pontoId, comentarioId) => {
    await api.delete(`/comentarios/${comentarioId}`);
  },

  getByPonto: async (pontoId) => {
    const response = await api.get(`/comentarios/ponto/${pontoId}`);
    return response.data;
  },
};

