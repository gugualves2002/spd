import React, { useState, useEffect } from 'react';
import { fotoService } from '../../services/fotoService';
import { useAuth } from '../../context/AuthContext';
import './FotosGallery.css';

const FotosGallery = ({ pontoId }) => {
  const [fotos, setFotos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedPhoto, setSelectedPhoto] = useState(null);
  const { isAuthenticated, user } = useAuth();

  useEffect(() => {
    loadFotos();
  }, [pontoId]);

  const loadFotos = async () => {
    try {
      setLoading(true);
      const data = await fotoService.getByPonto(pontoId);
      setFotos(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Erro ao carregar fotos:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleFileUpload = async (e) => {
    const file = e.target.files[0];
    if (!file) return;

    if (file.size > 10 * 1024 * 1024) {
      alert('O arquivo deve ter no máximo 10MB');
      return;
    }

    // Verificar se é uma imagem
    if (!file.type.startsWith('image/')) {
      alert('O arquivo deve ser uma imagem');
      return;
    }

    try {
      await fotoService.upload(pontoId, file);
      loadFotos();
      // Limpar o input para permitir fazer upload do mesmo arquivo novamente
      e.target.value = '';
    } catch (error) {
      const errorMessage = error.response?.data?.error || 
                          error.response?.data?.message || 
                          error.message || 
                          'Erro ao fazer upload da foto';
      alert(errorMessage);
      console.error('Erro ao fazer upload:', error);
    }
  };

  const handleDelete = async (fotoId) => {
    if (!window.confirm('Tem certeza que deseja excluir esta foto?')) {
      return;
    }

    try {
      await fotoService.delete(pontoId, fotoId);
      loadFotos();
    } catch (error) {
      alert('Erro ao excluir foto');
    }
  };

  if (loading) {
    return <div className="loading">Carregando fotos...</div>;
  }

  return (
    <div className="fotos-gallery">
      <div className="fotos-header">
        <h2>Fotos ({fotos.length})</h2>
        {isAuthenticated && (
          <label className="btn-upload">
            📷 Adicionar Foto
            <input
              type="file"
              accept="image/*"
              onChange={handleFileUpload}
              style={{ display: 'none' }}
            />
          </label>
        )}
      </div>

      {fotos.length === 0 ? (
        <p className="empty-message">Ainda não há fotos para este ponto turístico.</p>
      ) : (
        <div className="fotos-grid">
          {fotos.map((foto) => (
            <div key={foto.id} className="foto-item">
              <img
                src={foto.url || foto.path}
                alt={foto.titulo || 'Foto'}
                onClick={() => setSelectedPhoto(foto)}
              />
              {foto.titulo && <p className="foto-titulo">{foto.titulo}</p>}
              {isAuthenticated &&
                (user?.id === foto.usuarioId || user?.role === 'ADMIN') && (
                  <button
                    onClick={() => handleDelete(foto.id)}
                    className="btn-delete-foto"
                    title="Excluir foto"
                  >
                    🗑️
                  </button>
                )}
            </div>
          ))}
        </div>
      )}

      {selectedPhoto && (
        <div className="photo-modal" onClick={() => setSelectedPhoto(null)}>
          <div className="photo-modal-content" onClick={(e) => e.stopPropagation()}>
            <button className="photo-modal-close" onClick={() => setSelectedPhoto(null)}>
              ✕
            </button>
            <img src={selectedPhoto.url || selectedPhoto.path} alt={selectedPhoto.titulo} />
            {selectedPhoto.titulo && <p className="photo-modal-title">{selectedPhoto.titulo}</p>}
          </div>
        </div>
      )}
    </div>
  );
};

export default FotosGallery;

