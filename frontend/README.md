# Sistema de Turismo - Frontend React

Frontend do Sistema de Turismo desenvolvido em React.

## 🚀 Tecnologias

- React 18.2.0
- React Router DOM 6.20.1
- Axios 1.6.2
- CSS3 (sem frameworks externos)

## 📋 Pré-requisitos

- Node.js 16+ e npm
- Backend Spring Boot rodando na porta 8081

## 🛠️ Instalação

1. Navegue até a pasta do frontend:
```bash
cd frontend
```

2. Instale as dependências:
```bash
npm install
```

## ▶️ Executar

Para iniciar o servidor de desenvolvimento:

```bash
npm start
```

A aplicação estará disponível em `http://localhost:3000`

## 📁 Estrutura do Projeto

```
frontend/
├── public/
│   └── index.html
├── src/
│   ├── components/          # Componentes reutilizáveis
│   │   ├── auth/           # Componentes de autenticação
│   │   ├── avaliacoes/     # Componentes de avaliações
│   │   ├── comentarios/     # Componentes de comentários
│   │   ├── fotos/          # Componentes de fotos
│   │   ├── hospedagens/    # Componentes de hospedagens
│   │   ├── layout/         # Componentes de layout
│   │   └── pontos/         # Componentes de pontos turísticos
│   ├── context/            # Context API
│   │   └── AuthContext.js  # Contexto de autenticação
│   ├── pages/              # Páginas principais
│   │   ├── Home.js
│   │   ├── Login.js
│   │   ├── Register.js
│   │   ├── PontosTuristicos.js
│   │   ├── PontoTuristicoDetalhes.js
│   │   └── MeusFavoritos.js
│   ├── services/           # Serviços de API
│   │   ├── api.js
│   │   ├── authService.js
│   │   ├── pontoTuristicoService.js
│   │   ├── avaliacaoService.js
│   │   ├── comentarioService.js
│   │   ├── fotoService.js
│   │   ├── favoritoService.js
│   │   └── hospedagemService.js
│   ├── App.js
│   ├── App.css
│   ├── index.js
│   └── index.css
├── package.json
└── README.md
```

## 🔧 Configuração

O frontend está configurado para se conectar ao backend na porta 8081. Se necessário, altere a URL da API no arquivo `src/services/api.js`:

```javascript
const API_URL = process.env.REACT_APP_API_URL || 'http://localhost:8081/api';
```

Ou crie um arquivo `.env` na raiz do frontend:

```
REACT_APP_API_URL=http://localhost:8081/api
```

## 📦 Build para Produção

Para criar uma build de produção:

```bash
npm run build
```

Os arquivos otimizados estarão na pasta `build/`.

## 🎨 Funcionalidades

- ✅ Autenticação (Login/Registro)
- ✅ Listagem de pontos turísticos com filtros
- ✅ Detalhes do ponto turístico
- ✅ Sistema de avaliações (1-5 estrelas)
- ✅ Sistema de comentários
- ✅ Upload e visualização de fotos
- ✅ Listagem de hospedagens
- ✅ Sistema de favoritos
- ✅ Design responsivo e moderno

## 🔐 Autenticação

O sistema utiliza JWT (JSON Web Tokens) para autenticação. O token é armazenado no `localStorage` e enviado automaticamente em todas as requisições.

## 📱 Responsividade

O frontend é totalmente responsivo e funciona bem em dispositivos móveis, tablets e desktops.

