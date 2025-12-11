import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { pontoTuristicoService } from '../services/pontoTuristicoService';
import FotosGallery from '../components/fotos/FotosGallery';
// Supondo que você criará estes componentes:
// import ComentariosList from '../components/comentarios/ComentariosList';
// import AvaliacoesList from '../components/avaliacoes/AvaliacoesList';
import './PontoTuristicoDetalhe.css'; // Crie este arquivo para estilização

const PontoTuristicoDetalhe = () => {
  const { id } = useParams();
  const [ponto, setPonto] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadPonto = async () => {
      try {
        setLoading(true);
        // Assumindo que seu service tem um método getById
        const data = await pontoTuristicoService.getById(id);
        setPonto(data);
      } catch (error) {
        console.error("Erro ao carregar detalhes do ponto turístico:", error);
      } finally {
        setLoading(false);
      }
    };

    if (id) {
      loadPonto();
    }
  }, [id]);

  if (loading) {
    return <div className="loading">Carregando...</div>;
  }

  if (!ponto) {
    return <div className="error">Ponto turístico não encontrado.</div>;
  }

  return (
    <div className="detalhe-container">
      <div className="detalhe-header">
        <h1>{ponto.nome}</h1>
        <p>{ponto.cidade}, {ponto.estado} - {ponto.pais}</p>
        {ponto.notaMedia > 0 && <span className="nota-media">⭐ {ponto.notaMedia.toFixed(1)}</span>}
      </div>

      <div className="detalhe-content">
        <p className="descricao">{ponto.descricao}</p>
        <FotosGallery pontoId={ponto.id} />
        {/* <AvaliacoesList pontoId={ponto.id} /> */}
        {/* <ComentariosList pontoId={ponto.id} /> */}
      </div>
    </div>
  );
};

export default PontoTuristicoDetalhe;