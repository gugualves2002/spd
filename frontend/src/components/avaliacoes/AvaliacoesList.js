import React, { useState, useEffect } from 'react';
import { avaliacaoService } from '../../services/avaliacaoService';
import './AvaliacoesList.css';

const AvaliacoesList = ({ pontoId }) => {
  const [avaliacoes, setAvaliacoes] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadAvaliacoes();
  }, [pontoId]);

  const loadAvaliacoes = async () => {
    try {
      setLoading(true);
      const data = await avaliacaoService.getByPonto(pontoId);
      setAvaliacoes(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Erro ao carregar avaliações:', error);
    } finally {
      setLoading(false);
    }
  };

  const renderStars = (nota) => {
    const stars = [];
    for (let i = 0; i < nota; i++) {
      stars.push(<span key={i} className="star">⭐</span>);
    }
    for (let i = nota; i < 5; i++) {
      stars.push(<span key={i} className="star empty">☆</span>);
    }
    return stars;
  };

  if (loading) {
    return <div className="loading">Carregando avaliações...</div>;
  }

  if (avaliacoes.length === 0) {
    return (
      <div className="avaliacoes-list">
        <h2>Avaliações</h2>
        <p className="empty-message">Ainda não há avaliações para este ponto turístico.</p>
      </div>
    );
  }

  return (
    <div className="avaliacoes-list">
      <h2>Avaliações ({avaliacoes.length})</h2>
      <div className="avaliacoes-grid">
        {avaliacoes.map((avaliacao) => (
          <div key={avaliacao.id} className="avaliacao-card">
            <div className="avaliacao-header">
              <div className="avaliacao-stars">{renderStars(avaliacao.nota)}</div>
              <span className="avaliacao-date">
                {new Date(avaliacao.createdAt).toLocaleDateString('pt-BR')}
              </span>
            </div>
            {avaliacao.comentario && (
              <p className="avaliacao-comentario">{avaliacao.comentario}</p>
            )}
            {avaliacao.usuarioLogin && (
              <p className="avaliacao-usuario">Por: {avaliacao.usuarioLogin}</p>
            )}
          </div>
        ))}
      </div>
    </div>
  );
};

export default AvaliacoesList;

