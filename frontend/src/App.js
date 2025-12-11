import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Navbar from './components/layout/Navbar';
import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';
import PontosTuristicos from './pages/PontosTuristicos';
import PontoTuristicoDetalhes from './pages/PontoTuristicoDetalhes';
import MeusFavoritos from './pages/MeusFavoritos';
import PrivateRoute from './components/auth/PrivateRoute';
import './App.css';

function App() {
  return (
    <AuthProvider>
      <Router>
        <div className="App">
          <Navbar />
          <main className="main-content">
            <Routes>
              <Route path="/" element={<Home />} />
              <Route path="/login" element={<Login />} />
              <Route path="/register" element={<Register />} />
              <Route path="/pontos-turisticos" element={<PontosTuristicos />} />
              <Route path="/ponto-turistico/:id" element={<PontoTuristicoDetalhes />} />
              <Route
                path="/favoritos"
                element={
                  <PrivateRoute>
                    <MeusFavoritos />
                  </PrivateRoute>
                }
              />
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </main>
        </div>
      </Router>
    </AuthProvider>
  );
}

export default App;

