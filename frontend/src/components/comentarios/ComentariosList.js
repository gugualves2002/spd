import React, { useState, useEffect } from 'react';
import { comentarioService } from '../../services/comentarioService';
import { useAuth } from '../../context/AuthContext';
import './ComentariosList.css';

const ComentariosList = ({ pontoId }) => {
  const [comentarios, setComentarios] = useState([]);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();

  useEffect(() => {
    loadComentarios();
  }, [pontoId]);

  const loadComentarios = async () => {
    try {
      setLoading(true);
      const data = await comentarioService.getByPonto(pontoId);
      setComentarios(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Erro ao carregar comentários:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (comentarioId) => {
    if (!window.confirm('Tem certeza que deseja excluir este comentário?')) {
      return;
    }

    try {
      await comentarioService.delete(pontoId, comentarioId);
      loadComentarios();
    } catch (error) {
      console.error('Erro ao excluir comentário:', error);
      alert('Erro ao excluir comentário');
    }
  };

  if (loading) {
    return <div className="loading">Carregando comentários...</div>;
  }

  if (comentarios.length === 0) {
    return (
      <div className="comentarios-list">
        <h2>Comentários</h2>
        <p className="empty-message">Ainda não há comentários para este ponto turístico.</p>
      </div>
    );
  }

  return (
    <div className="comentarios-list">
      <h2>Comentários ({comentarios.length})</h2>
      <div className="comentarios-grid">
        {comentarios.map((comentario) => (
          <div key={comentario.id} className="comentario-card">
            <div className="comentario-header">
              <div>
                <p className="comentario-texto">{comentario.texto}</p>
                <p className="comentario-metadata">
                  Por {comentario.usuarioLogin || 'Usuário'} em{' '}
                  {new Date(comentario.createdAt).toLocaleDateString('pt-BR', {
                    day: '2-digit',
                    month: 'long',
                    year: 'numeric',
                    hour: '2-digit',
                    minute: '2-digit',
                  })}
                </p>
              </div>
              {(user?.id === comentario.usuarioId || user?.role === 'ADMIN') && (
                <button
                  onClick={() => handleDelete(comentario.id)}
                  className="btn-delete"
                  title="Excluir comentário"
                >
                  🗑️
                </button>
              )}
            </div>
            {comentario.respostas && comentario.respostas.length > 0 && (
              <div className="respostas">
                {comentario.respostas.map((resposta, index) => (
                  <div key={index} className="resposta">
                    <p className="resposta-texto">{resposta.texto}</p>
                    <p className="resposta-metadata">
                      Por {resposta.usuarioId} em{' '}
                      {new Date(resposta.data).toLocaleDateString('pt-BR')}
                    </p>
                  </div>
                ))}
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
};

export default ComentariosList;

