import React from 'react';
import { Link } from 'react-router-dom';
import './Home.css';

const Home = () => {
  return (
    <div className="home">
      <div className="hero">
        <h1 className="hero-title">Descubra os Melhores Pontos Turísticos</h1>
        <p className="hero-subtitle">
          Explore lugares incríveis, compartilhe suas experiências e encontre sua próxima aventura
        </p>
        <div className="hero-buttons">
          <Link to="/pontos-turisticos" className="btn btn-primary">
            Explorar Pontos Turísticos
          </Link>
          <Link to="/register" className="btn btn-secondary">
            Criar Conta
          </Link>
        </div>
      </div>

      <div className="features">
        <div className="feature-card">
          <div className="feature-icon">📍</div>
          <h3>Descubra Lugares</h3>
          <p>Encontre pontos turísticos incríveis em qualquer lugar do mundo</p>
        </div>
        <div className="feature-card">
          <div className="feature-icon">⭐</div>
          <h3>Avalie e Comente</h3>
          <p>Compartilhe suas experiências e ajude outros viajantes</p>
        </div>
        <div className="feature-card">
          <div className="feature-icon">🏨</div>
          <h3>Encontre Hospedagens</h3>
          <p>Veja opções de hospedagem próximas aos pontos turísticos</p>
        </div>
        <div className="feature-card">
          <div className="feature-icon">❤️</div>
          <h3>Salve Favoritos</h3>
          <p>Guarde seus lugares favoritos para visitar depois</p>
        </div>
      </div>
    </div>
  );
};

export default Home;

