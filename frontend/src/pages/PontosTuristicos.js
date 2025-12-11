import React, { useState, useEffect, useCallback } from 'react';
import { pontoTuristicoService } from '../services/pontoTuristicoService';
import { favoritoService } from '../services/favoritoService';
import { useAuth } from '../context/AuthContext';
import PontoCard from '../components/pontos/PontoCard';
import Filtros from '../components/pontos/Filtros';
import './PontosTuristicos.css';

const PontosTuristicos = () => {
  const [pontos, setPontos] = useState([]);
  const [favoritos, setFavoritos] = useState(new Set());
  const [loading, setLoading] = useState(true);
  const { isAuthenticated } = useAuth();
  const [filters, setFilters] = useState({
    cidade: '',
    estado: '',
    notaMinima: '',
    page: 0,
    size: 12,
  });

  const loadPontos = useCallback(async () => {
    try {
      setLoading(true);
      const params = { ...filters };
      if (!params.notaMinima) delete params.notaMinima;
      if (!params.cidade) delete params.cidade;
      if (!params.estado) delete params.estado;

      const promises = [pontoTuristicoService.getAll(params)];
      if (isAuthenticated) {
        promises.push(favoritoService.getAll());
      }

      const [pontosData, favoritosData] = await Promise.all(promises);

      if (pontosData && pontosData.content) {
        setPontos(pontosData.content);
      } else if (Array.isArray(pontosData)) {
        setPontos(pontosData);
      } else {
        setPontos([]);
      }

      if (favoritosData) {
        const favoritoIds = new Set(
          favoritosData.map(fav => fav.pontoTuristico?.id).filter(Boolean)
        );
        setFavoritos(favoritoIds);
      }
    } catch (error) {
      console.error('Erro ao carregar pontos turísticos:', error);
      setPontos([]);
    } finally {
      setLoading(false);
    }
  }, [filters, isAuthenticated]);

  useEffect(() => {
    loadPontos();
  }, [loadPontos]);

  const handleFilterChange = useCallback((newFilters) => {
    setFilters(prevFilters => ({
      ...prevFilters,
      ...newFilters,
      page: 0,
    }));
  }, []);

  const handleToggleFavorito = useCallback((pontoId) => {
    setFavoritos(prevFavoritos => {
      const newFavoritos = new Set(prevFavoritos);
      if (newFavoritos.has(pontoId)) {
        newFavoritos.delete(pontoId);
      } else {
        newFavoritos.add(pontoId);
      }
      return newFavoritos;
    });
  }, []);

  if (loading) {
    return <div className="loading">Carregando pontos turísticos...</div>;
  }

  return (
    <div className="pontos-turisticos">
      <div className="pontos-header">
        <h1>Pontos Turísticos</h1>
        <p>Descubra lugares incríveis para visitar</p>
      </div>

      <Filtros 
        filters={filters}
        onFilterChange={handleFilterChange} 
      />

      {pontos.length === 0 ? (
        <div className="empty-state">
          <p>Nenhum ponto turístico encontrado.</p>
        </div>
      ) : (
        <div className="pontos-grid">
          {pontos.map((ponto) => (
            <PontoCard
              key={ponto.id}
              ponto={ponto}
              isFavorito={favoritos.has(ponto.id)}
              onToggleFavorito={handleToggleFavorito}
            />
          ))}
        </div>
      )}
    </div>
  );
};

export default PontosTuristicos;
