import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import './Navbar.css';

const Navbar = () => {
  const { user, logout, isAuthenticated } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <Link to="/" className="navbar-logo">
          🗺️ Sistema de Turismo
        </Link>
        <div className="navbar-menu">
          <Link to="/" className="navbar-link">Início</Link>
          <Link to="/pontos-turisticos" className="navbar-link">🏞️ Pontos Turísticos</Link>
          {isAuthenticated ? (
            <>
              <Link to="/favoritos" className="navbar-link">❤️ Meus Favoritos</Link>
              <div className="navbar-user">
                <span className="navbar-username">{user?.login || 'Usuário'}</span>
                {user?.role === 'ADMIN' && (
                  <span className="navbar-badge">⭐ Admin</span>
                )}
                <button onClick={handleLogout} className="navbar-button" title="Sair da conta">
                  Sair
                </button>
              </div>
            </>
          ) : (
            <>
              <Link to="/login" className="navbar-link">Entrar</Link>
              <Link to="/register" className="navbar-button-primary">
                ✏️ Registrar
              </Link>
            </>
          )}
        </div>
      </div>
    </nav>
  );
};

export default Navbar;

