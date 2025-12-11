import api from './api';

export const fotoService = {
  upload: async (pontoId, file, titulo = null) => {
    const formData = new FormData();
    formData.append('arquivo', file);
    formData.append('pontoId', pontoId);
    if (titulo) {
      formData.append('titulo', titulo);
    }
    const response = await api.post(`/fotos`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  getByPonto: async (pontoId) => {
    const response = await api.get(`/fotos/ponto/${pontoId}`);
    return response.data;
  },

  delete: async (pontoId, fotoId) => {
    await api.delete(`/fotos/${fotoId}`);
  },
};

