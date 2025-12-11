import React, { useState } from 'react';
import { avaliacaoService } from '../../services/avaliacaoService';
import './AvaliacaoForm.css';

const AvaliacaoForm = ({ pontoId, onSuccess }) => {
  const [formData, setFormData] = useState({ nota: 5, comentario: '' });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await avaliacaoService.create(pontoId, formData);
      setFormData({ nota: 5, comentario: '' });
      if (onSuccess) onSuccess();
    } catch (error) {
      setError(error.response?.data?.message || 'Erro ao criar avaliação');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="avaliacao-form">
      <h3>Avaliar este ponto turístico</h3>
      <form onSubmit={handleSubmit}>
        {error && <div className="error-message">{error}</div>}
        <div className="form-group">
          <label htmlFor="nota">Nota (1 a 5 estrelas)</label>
          <select
            id="nota"
            name="nota"
            value={formData.nota}
            onChange={handleChange}
            required
          >
            <option value="5">5 ⭐⭐⭐⭐⭐</option>
            <option value="4">4 ⭐⭐⭐⭐</option>
            <option value="3">3 ⭐⭐⭐</option>
            <option value="2">2 ⭐⭐</option>
            <option value="1">1 ⭐</option>
          </select>
        </div>
        <div className="form-group">
          <label htmlFor="comentario">Comentário (opcional)</label>
          <textarea
            id="comentario"
            name="comentario"
            value={formData.comentario}
            onChange={handleChange}
            rows="4"
            placeholder="Deixe um comentário sobre sua experiência..."
          />
        </div>
        <button type="submit" className="btn btn-primary" disabled={loading}>
          {loading ? 'Enviando...' : 'Enviar Avaliação'}
        </button>
      </form>
    </div>
  );
};

export default AvaliacaoForm;

