import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { favoritoService } from '../../services/favoritoService';
import './PontoCard.css';

const PontoCard = ({ ponto, isFavorito, onToggleFavorito }) => {
  const { isAuthenticated } = useAuth();
  const navigate = useNavigate();

  const handleToggleFavorito = async (e) => {
    e.stopPropagation(); // Impede que o clique no botão navegue para a página de detalhes
    e.preventDefault(); // Impede a ação padrão do link

    if (!isAuthenticated) {
      navigate('/login');
      return;
    }

    try {
      await favoritoService.toggle(ponto.id);
      if (onToggleFavorito) {
        onToggleFavorito(ponto.id);
      }
    } catch (error) {
      console.error("Erro ao atualizar favorito:", error);
      alert('Não foi possível atualizar o favorito. Tente novamente.');
    }
  };

  // Construir URL completa da foto
  const getFotoUrl = () => {
    if (!ponto.fotoUrl) {
      return 'https://via.placeholder.com/300x200';
    }
    // Se já for uma URL completa (http:// ou https://), usar diretamente
    if (ponto.fotoUrl.startsWith('http://') || ponto.fotoUrl.startsWith('https://')) {
      return ponto.fotoUrl;
    }
    // Se for uma URL relativa, adicionar a base URL da API
    const apiBaseUrl = process.env.REACT_APP_API_URL || 'http://localhost:8081/api';
    const baseUrl = apiBaseUrl.replace('/api', ''); // Remove /api para obter a base
    return baseUrl + ponto.fotoUrl;
  };

  return (
    <Link to={`/ponto-turistico/${ponto.id}`} className="ponto-card">
      <div className="ponto-card-image" style={{ backgroundImage: `url(${getFotoUrl()})` }}>
        {isAuthenticated && (
          <button onClick={handleToggleFavorito} className="favorite-btn">
            {isFavorito ? '❤️' : '🤍'}
          </button>
        )}
      </div>
      <div className="ponto-card-content">
        <h3 className="ponto-card-title">{ponto.nome}</h3>
        <p className="ponto-card-location">
          {ponto.cidade}, {ponto.estado}
        </p>
        <div className="ponto-card-rating">
          {ponto.notaMedia > 0 && <span className="rating-text">⭐ {ponto.notaMedia.toFixed(1)}</span>}
        </div>
      </div>
    </Link>
  );
};

export default PontoCard;
