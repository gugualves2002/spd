import React, { useState, useEffect } from 'react';
import { favoritoService } from '../services/favoritoService';
import PontoCard from '../components/pontos/PontoCard';
import './MeusFavoritos.css';

const MeusFavoritos = () => {
  const [favoritos, setFavoritos] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadFavoritos();
  }, []);

  const loadFavoritos = async () => {
    try {
      setLoading(true);
      const data = await favoritoService.getAll();
      setFavoritos(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Erro ao carregar favoritos:', error);
    } finally {
      setLoading(false);
    }
  };

  // Função para remover o card da tela instantaneamente
  const handleToggleFavorito = (pontoId) => {
    setFavoritos(prevFavoritos => 
      prevFavoritos.filter(fav => fav.pontoTuristico?.id !== pontoId)
    );
  };

  if (loading) {
    return <div className="loading">Carregando favoritos...</div>;
  }

  return (
    <div className="meus-favoritos">
      <div className="favoritos-header">
        <h1>Meus Favoritos</h1>
        <p>Pontos turísticos que você salvou</p>
      </div>

      {favoritos.length === 0 ? (
        <div className="empty-state">
          <p>Você ainda não tem pontos turísticos favoritos.</p>
          <p>Explore os pontos turísticos e adicione aos favoritos!</p>
        </div>
      ) : (
        <div className="favoritos-grid">
          {favoritos.map((favorito) => (
            favorito.pontoTuristico && (
              <PontoCard 
                key={favorito.pontoTuristico.id} 
                ponto={favorito.pontoTuristico}
                isFavorito={true} // Sempre é favorito nesta página
                onToggleFavorito={handleToggleFavorito}
              />
            )
          ))}
        </div>
      )}
    </div>
  );
};

export default MeusFavoritos;
