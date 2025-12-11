import api from './api';

export const favoritoService = {
  getAll,
  toggle,
  isFavorito,
};

async function getAll() {
  const response = await api.get('/favoritos');
  return response.data;
}

// Esta função agora corresponde ao que o PontoCard.js chama e usa a URL correta
async function toggle(pontoId) {
  const response = await api.post(`/favoritos/ponto/${pontoId}`);
  return response.data;
}

async function isFavorito(pontoId) {
  const response = await api.get(`/favoritos/ponto/${pontoId}`);
  return response.data;
}