import api from './api';

export const hospedagemService = {
  create: async (pontoId, data) => {
    const response = await api.post(`/hospedagens`, { ...data, pontoId });
    return response.data;
  },

  update: async (pontoId, hospedagemId, data) => {
    const response = await api.put(`/hospedagens/${hospedagemId}`, { ...data, pontoId });
    return response.data;
  },

  delete: async (pontoId, hospedagemId) => {
    await api.delete(`/hospedagens/${hospedagemId}`);
  },

  getByPonto: async (pontoId) => {
    const response = await api.get(`/hospedagens/ponto/${pontoId}`);
    return response.data;
  },
};

