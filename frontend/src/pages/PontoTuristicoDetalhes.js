import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { pontoTuristicoService } from '../services/pontoTuristicoService';
import { useAuth } from '../context/AuthContext';
import AvaliacaoForm from '../components/avaliacoes/AvaliacaoForm';
import AvaliacoesList from '../components/avaliacoes/AvaliacoesList';
import ComentariosList from '../components/comentarios/ComentariosList';
import ComentarioForm from '../components/comentarios/ComentarioForm';
import FotosGallery from '../components/fotos/FotosGallery';
import HospedagensList from '../components/hospedagens/HospedagensList';
import { favoritoService } from '../services/favoritoService';
import './PontoTuristicoDetalhes.css';

const PontoTuristicoDetalhes = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated, user } = useAuth();
  const [ponto, setPonto] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [isFavorito, setIsFavorito] = useState(false);
  const [comoChegar, setComoChegar] = useState(null);

  useEffect(() => {
    if (id) {
      // Garantir que o ID seja um número
      const pontoId = Number(id);
      if (isNaN(pontoId)) {
        setError('ID inválido');
        setLoading(false);
        return;
      }
      // Resetar estados ao mudar o ID
      setPonto(null);
      setError(null);
      setComoChegar(null);
      setIsFavorito(false);
      loadPonto();
      if (isAuthenticated) {
        checkFavorito();
      }
    } else {
      setError('ID não fornecido');
      setLoading(false);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id, isAuthenticated]);

  const loadPonto = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await pontoTuristicoService.getById(id);
      if (data) {
        setPonto(data);
        loadComoChegar();
      } else {
        setError('Ponto turístico não encontrado');
      }
    } catch (error) {
      console.error('Erro ao carregar ponto turístico:', error);
      if (error.response?.status === 404) {
        const errorMessage = error.response?.data?.error || 'Ponto turístico não encontrado';
        setError(errorMessage);
      } else if (error.response?.data?.error) {
        setError(error.response.data.error);
      } else {
        setError('Erro ao carregar ponto turístico. Tente novamente mais tarde.');
      }
    } finally {
      setLoading(false);
    }
  };

  const loadComoChegar = async () => {
    try {
      const data = await pontoTuristicoService.getComoChegar(id);
      setComoChegar(data);
    } catch (error) {
      console.error('Erro ao carregar como chegar:', error);
    }
  };

  const checkFavorito = async () => {
    try {
      const data = await favoritoService.isFavorito(id);
      setIsFavorito(data.favorito || false);
    } catch (error) {
      console.error('Erro ao verificar favorito:', error);
    }
  };

  const toggleFavorito = async () => {
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }

    try {
      await favoritoService.toggle(id);
      setIsFavorito(!isFavorito);
    } catch (error) {
      console.error('Erro ao favoritar:', error);
    }
  };

  if (loading) {
    return <div className="loading">Carregando...</div>;
  }

  if (error || !ponto) {
    return (
      <div className="ponto-detalhes">
        <div className="ponto-header">
          <button onClick={() => navigate(-1)} className="btn-back">
            ← Voltar
          </button>
        </div>
        <div className="error-container" style={{ padding: '40px', textAlign: 'center' }}>
          <h2>Ponto turístico não encontrado</h2>
          <p>{error || 'O ponto turístico que você está procurando não existe ou foi removido.'}</p>
          <button onClick={() => navigate('/pontos-turisticos')} className="btn btn-primary" style={{ marginTop: '20px' }}>
            Ver todos os pontos turísticos
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="ponto-detalhes">
      <div className="ponto-header">
        <button onClick={() => navigate(-1)} className="btn-back">
          ← Voltar
        </button>
        <div className="ponto-header-content">
          <h1>{ponto.nome}</h1>
          <div className="ponto-header-actions">
            {isAuthenticated && (
              <button
                onClick={toggleFavorito}
                className={`btn-favorito ${isFavorito ? 'active' : ''}`}
              >
                {isFavorito ? '❤️ Favorito' : '🤍 Adicionar aos Favoritos'}
              </button>
            )}
          </div>
        </div>
        <p className="ponto-location">
          📍 {ponto.cidade}, {ponto.estado} - {ponto.pais}
        </p>
      </div>

      <div className="ponto-content">
        <div className="ponto-main">
          {ponto.descricao && (
            <section className="ponto-section">
              <h2>Descrição</h2>
              <p>{ponto.descricao}</p>
            </section>
          )}

          {comoChegar && (
            <section className="ponto-section">
              <h2>Como Chegar</h2>
              <p>{comoChegar.texto}</p>
              {comoChegar.googleMapsUrl && (
                <a
                  href={comoChegar.googleMapsUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="btn btn-primary"
                >
                  Abrir no Google Maps
                </a>
              )}
            </section>
          )}

          <FotosGallery pontoId={id} />

          <AvaliacoesList pontoId={id} />
          {isAuthenticated && <AvaliacaoForm pontoId={id} onSuccess={loadPonto} />}

          <ComentariosList pontoId={id} />
          {isAuthenticated && <ComentarioForm pontoId={id} />}

          <HospedagensList pontoId={id} />
        </div>
      </div>
    </div>
  );
};

export default PontoTuristicoDetalhes;

