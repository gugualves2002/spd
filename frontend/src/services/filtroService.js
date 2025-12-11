import api from './api';

export const filtroService = {
  getCidades: async () => {
    try {
      const response = await api.get('/pontos-turisticos/filtros/cidades');
      return response.data || [];
    } catch (error) {
      console.error('Erro ao buscar cidades:', error);
      return [];
    }
  },

  getEstados: async () => {
    try {
      const response = await api.get('/pontos-turisticos/filtros/estados');
      return response.data || [];
    } catch (error) {
      console.error('Erro ao buscar estados:', error);
      return [];
    }
  },
};
