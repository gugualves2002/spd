import React, { useState, useEffect } from 'react';
import { hospedagemService } from '../../services/hospedagemService';
import './HospedagensList.css';

const HospedagensList = ({ pontoId }) => {
  const [hospedagens, setHospedagens] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadHospedagens();
  }, [pontoId]);

  const loadHospedagens = async () => {
    try {
      setLoading(true);
      const data = await hospedagemService.getByPonto(pontoId);
      setHospedagens(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Erro ao carregar hospedagens:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="loading">Carregando hospedagens...</div>;
  }

  if (hospedagens.length === 0) {
    return (
      <div className="hospedagens-list">
        <h2>Hospedagens</h2>
        <p className="empty-message">Ainda não há hospedagens cadastradas para este ponto turístico.</p>
      </div>
    );
  }

  return (
    <div className="hospedagens-list">
      <h2>Hospedagens Próximas ({hospedagens.length})</h2>
      <div className="hospedagens-grid">
        {hospedagens.map((hospedagem) => (
          <div key={hospedagem.id} className="hospedagem-card">
            <h3>{hospedagem.nome}</h3>
            <div className="hospedagem-info">
              <p className="hospedagem-tipo">
                <span className="badge">{hospedagem.tipo}</span>
              </p>
              {hospedagem.endereco && (
                <p className="hospedagem-endereco">📍 {hospedagem.endereco}</p>
              )}
              {hospedagem.telefone && (
                <p className="hospedagem-telefone">📞 {hospedagem.telefone}</p>
              )}
              {hospedagem.precoMedio && (
                <p className="hospedagem-preco">
                  💰 Preço médio: R$ {hospedagem.precoMedio.toFixed(2)}
                </p>
              )}
              {hospedagem.linkReserva && (
                <a
                  href={hospedagem.linkReserva}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="btn btn-primary"
                >
                  Ver Reserva
                </a>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default HospedagensList;

