import React, { useState, useCallback, useEffect, useMemo } from 'react';
import { filtroService } from '../../services/filtroService';
import './Filtros.css';

const Filtros = ({ filters, onFilterChange }) => {
  const [isExpanded, setIsExpanded] = useState(true);
  const [cidades, setCidades] = useState([]);
  const [estados, setEstados] = useState([]);
  const [loading, setLoading] = useState(true);

  // Carregar dados dos filtros ao montar o componente
  useEffect(() => {
    const carregarFiltros = async () => {
      try {
        const [cidadesData, estadosData] = await Promise.all([
          filtroService.getCidades(),
          filtroService.getEstados(),
        ]);
        setCidades(cidadesData || []);
        setEstados(estadosData || []);
      } catch (error) {
        console.error('Erro ao carregar dados dos filtros:', error);
      } finally {
        setLoading(false);
      }
    };

    carregarFiltros();
  }, []);

  // Handlers que chamam direto o callback, sem estado local
  const handleChange = useCallback((e) => {
    const { name, value } = e.target;
    onFilterChange({
      ...filters,
      [name]: value,
    });
  }, [filters, onFilterChange]);

  const handleClear = useCallback(() => {
    onFilterChange({
      cidade: '',
      estado: '',
      notaMinima: '',
    });
  }, [onFilterChange]);

  // Usar useMemo para calcular se há filtros ativos
  const { hasFilters, filterCount } = useMemo(() => {
    const count = [filters.cidade, filters.estado, filters.notaMinima].filter(Boolean).length;
    return {
      hasFilters: count > 0,
      filterCount: count,
    };
  }, [filters.cidade, filters.estado, filters.notaMinima]);

  if (loading) {
    return <div className="filtros">Carregando filtros...</div>;
  }

  return (
    <div className="filtros">
      <button 
        className="filtros-toggle"
        onClick={() => setIsExpanded(!isExpanded)}
        aria-expanded={isExpanded}
      >
        <span className="filtros-title">
          🔍 Filtros
          {hasFilters && <span className="filter-badge">{filterCount}</span>}
        </span>
        <span className="toggle-icon">{isExpanded ? '▼' : '▶'}</span>
      </button>
      
      {isExpanded && (
        <div className="filtros-grid">
          <div className="filtro-group">
            <label htmlFor="cidade">📍 Cidade</label>
            <select
              id="cidade"
              name="cidade"
              value={filters.cidade}
              onChange={handleChange}
              className="filtro-select"
            >
              <option value="">Todas as cidades</option>
              {cidades.map((cidade) => (
                <option key={cidade} value={cidade}>
                  {cidade}
                </option>
              ))}
            </select>
          </div>
          <div className="filtro-group">
            <label htmlFor="estado">🏛️ Estado</label>
            <select
              id="estado"
              name="estado"
              value={filters.estado}
              onChange={handleChange}
              className="filtro-select"
            >
              <option value="">Todos os estados</option>
              {estados.map((estado) => (
                <option key={estado} value={estado}>
                  {estado}
                </option>
              ))}
            </select>
          </div>
          <div className="filtro-group">
            <label htmlFor="notaMinima">⭐ Nota Mínima</label>
            <select
              id="notaMinima"
              name="notaMinima"
              value={filters.notaMinima}
              onChange={handleChange}
              className="filtro-select"
            >
              <option value="">Todas as notas</option>
              <option value="4">4+ estrelas</option>
              <option value="3">3+ estrelas</option>
              <option value="2">2+ estrelas</option>
              <option value="1">1+ estrela</option>
            </select>
          </div>
          <div className="filtro-actions">
            {hasFilters && (
              <button type="button" onClick={handleClear} className="btn-clear">
                ✕ Limpar Filtros
              </button>
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default Filtros;

