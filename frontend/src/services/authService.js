import api from './api';

export const authService = {
  login: async (login, password) => {
    const response = await api.post('/auth/login', { login, senha: password });
    const jwtResponse = response.data;
    
    // Transformar JwtResponse em objeto user
    const user = {
      id: jwtResponse.id,
      login: jwtResponse.login,
      email: jwtResponse.email,
      role: jwtResponse.role,
    };
    
    return {
      token: jwtResponse.token,
      user: user,
    };
  },

  register: async (userData) => {
    const response = await api.post('/auth/register', { login: userData.login, email: userData.email, password: userData.password });
    const jwtResponse = response.data;
    
    // Transformar JwtResponse em objeto user
    const user = {
      id: jwtResponse.id,
      login: jwtResponse.login,
      email: jwtResponse.email,
      role: jwtResponse.role,
    };
    
    return {
      token: jwtResponse.token,
      user: user,
    };
  },

  getCurrentUser: () => {
    try {
      const user = localStorage.getItem('user');
      return user ? JSON.parse(user) : null;
    } catch (error) {
      console.error('Erro ao recuperar usuário do localStorage:', error);
      localStorage.removeItem('user');
      return null;
    }
  },

  setAuth: (token, user) => {
    localStorage.setItem('token', token);
    localStorage.setItem('user', JSON.stringify(user));
  },

  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  },

  isAuthenticated: () => {
    return !!localStorage.getItem('token');
  },
};

