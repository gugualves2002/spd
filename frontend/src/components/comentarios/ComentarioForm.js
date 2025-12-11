import React, { useState } from 'react';
import { comentarioService } from '../../services/comentarioService';
import './ComentarioForm.css';

const ComentarioForm = ({ pontoId }) => {
  const [texto, setTexto] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (texto.trim().length === 0) {
      setError('O comentário não pode estar vazio');
      return;
    }

    if (texto.length > 500) {
      setError('O comentário deve ter no máximo 500 caracteres');
      return;
    }

    setLoading(true);

    try {
      await comentarioService.create(pontoId, { texto });
      setTexto('');
      window.location.reload(); // Recarrega para mostrar o novo comentário
    } catch (error) {
      setError(error.response?.data?.message || 'Erro ao criar comentário');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="comentario-form">
      <h3>Deixar um comentário</h3>
      <form onSubmit={handleSubmit}>
        {error && <div className="error-message">{error}</div>}
        <div className="form-group">
          <textarea
            value={texto}
            onChange={(e) => setTexto(e.target.value)}
            rows="4"
            placeholder="Compartilhe sua experiência..."
            maxLength={500}
            required
          />
          <span className="char-count">{texto.length}/500</span>
        </div>
        <button type="submit" className="btn btn-primary" disabled={loading}>
          {loading ? 'Enviando...' : 'Enviar Comentário'}
        </button>
      </form>
    </div>
  );
};

export default ComentarioForm;

