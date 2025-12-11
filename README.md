# Sistema Web de Turismo/Viagens

Sistema web completo para cadastro e consulta de pontos turísticos, desenvolvido com Spring Boot, incluindo backend REST API e frontend web.

## 🚀 Funcionalidades

### Funcionalidades Principais
- ✅ Autenticação de usuários (registro/login) com JWT
- ✅ CRUD completo de pontos turísticos
- ✅ Upload e gerenciamento de fotos (até 10 por ponto)
- ✅ Sistema de comentários e avaliações (1 a 5 estrelas)
- ✅ Cadastro de hospedagens relacionadas aos pontos
- ✅ Pesquisa com filtros (cidade, nota mínima)
- ✅ Informações de localização (latitude/longitude) com link para Google Maps
- ✅ Exportação/Importação de dados (JSON, CSV, XML)
- ✅ Sistema de favoritos
- ✅ Cache com Redis

### Tecnologias Utilizadas

**Backend:**
- Java 17
- Spring Boot 3.2.0
- Spring Data JPA (Hibernate)
- Spring Security (JWT)
- Spring Data MongoDB
- PostgreSQL (banco relacional)
- MongoDB (NoSQL)
- Redis (cache)
- Maven

**Frontend:**
- React 18.2.0
- React Router DOM 6.20.1
- Axios 1.6.2
- CSS3 (sem frameworks externos)
- Interface responsiva e moderna

## 📋 Pré-requisitos

Antes de executar o projeto, certifique-se de ter instalado:

**Backend:**
1. **Java 17** ou superior
2. **Maven 3.6+**
3. **PostgreSQL 12+**
4. **MongoDB 4.4+** (ou MongoDB Atlas)
5. **Redis 6+** (opcional, mas recomendado)

**Frontend:**
1. **Node.js 16+** e npm

## 🛠️ Configuração e Instalação

### 1. Configurar PostgreSQL

Crie um banco de dados PostgreSQL:

```sql
CREATE DATABASE turismo_db;
```

Ou use o usuário e senha padrão do `application.yml`:
- Usuário: `postgres`
- Senha: `postgres`
- Banco: `turismo_db`

### 2. Configurar MongoDB

Certifique-se de que o MongoDB está rodando na porta padrão (27017). O banco `turismo_mongo` será criado automaticamente.

### 3. Configurar Redis

Certifique-se de que o Redis está rodando na porta padrão (6379).

### 4. Configurar Diretório de Uploads

O sistema criará automaticamente o diretório `./uploads` na raiz do projeto para armazenar as fotos. Certifique-se de que a aplicação tem permissão de escrita.

### 5. Configurar Aplicação

Edite o arquivo `src/main/resources/application.yml` se necessário para ajustar as configurações de conexão dos bancos de dados:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/turismo_db
    username: postgres
    password: postgres
  
  data:
    mongodb:
      uri: mongodb://localhost:27017/turismo_mongo
  
  redis:
    host: localhost
    port: 6379
```

### 6. Compilar e Executar

```bash
# Compilar o projeto
mvn clean install

# Executar a aplicação
mvn spring-boot:run
```

A aplicação backend estará disponível em: `http://localhost:8081`

### 7. Executar Frontend React

```bash
# Navegar para a pasta do frontend
cd frontend

# Instalar dependências
npm install

# Iniciar o servidor de desenvolvimento
npm start
```

O frontend estará disponível em: `http://localhost:3000`

## 📖 Uso da API

### Autenticação

#### Registrar Usuário
```http
POST /api/auth/register
Content-Type: application/json

{
  "login": "usuario123",
  "email": "usuario@example.com",
  "senha": "senha123"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "login": "usuario123",
  "senha": "senha123"
}
```

Resposta:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "login": "usuario123",
  "email": "usuario@example.com",
  "role": "USER"
}
```

Use o token no header `Authorization: Bearer <token>` para requisições autenticadas.

### Pontos Turísticos

#### Listar Pontos (Público)
```http
GET /api/pontos/public?page=0&size=10&cidade=Rio de Janeiro&notaMinima=4.0
```

#### Criar Ponto (Autenticado)
```http
POST /api/pontos
Authorization: Bearer <token>
Content-Type: application/json

{
  "nome": "Cristo Redentor",
  "descricao": "Monumento famoso no Rio de Janeiro",
  "cidade": "Rio de Janeiro",
  "estado": "RJ",
  "pais": "Brasil",
  "latitude": -22.9519,
  "longitude": -43.2105,
  "endereco": "Parque Nacional da Tijuca"
}
```

#### Buscar Ponto por ID
```http
GET /api/pontos/{id}
```

#### Atualizar Ponto
```http
PUT /api/pontos/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

#### Excluir Ponto
```http
DELETE /api/pontos/{id}
Authorization: Bearer <token>
```

#### Como Chegar
```http
GET /api/pontos/{id}/como-chegar
```

### Avaliações

#### Criar/Atualizar Avaliação
```http
POST /api/avaliacoes
Authorization: Bearer <token>
Content-Type: application/json

{
  "pontoId": 1,
  "nota": 5,
  "comentario": "Lugar incrível!"
}
```

#### Listar Avaliações de um Ponto
```http
GET /api/avaliacoes/ponto/{pontoId}
```

### Comentários

#### Criar Comentário
```http
POST /api/comentarios
Authorization: Bearer <token>
Content-Type: application/json

{
  "pontoId": 1,
  "texto": "Muito bonito, recomendo!"
}
```

#### Listar Comentários de um Ponto
```http
GET /api/comentarios/ponto/{pontoId}?page=0&size=10
```

### Fotos

#### Upload de Foto
```http
POST /api/fotos
Authorization: Bearer <token>
Content-Type: multipart/form-data

pontoId: 1
titulo: Vista do pôr do sol
arquivo: <arquivo>
```

#### Listar Fotos de um Ponto
```http
GET /api/fotos/ponto/{pontoId}
```

### Hospedagens

#### Criar Hospedagem
```http
POST /api/hospedagens
Authorization: Bearer <token>
Content-Type: application/json

{
  "pontoId": 1,
  "nome": "Hotel Copacabana",
  "endereco": "Av. Atlântica, 1234",
  "telefone": "(21) 1234-5678",
  "precoMedio": 250.00,
  "tipo": "HOTEL",
  "linkReserva": "https://booking.com/..."
}
```

#### Listar Hospedagens de um Ponto
```http
GET /api/hospedagens/ponto/{pontoId}
```

### Exportação/Importação

#### Exportar Dados
```http
GET /api/pontos/export/JSON
GET /api/pontos/export/CSV
GET /api/pontos/export/XML
```

#### Importar Dados (Admin)
```http
POST /api/pontos/import/JSON
Authorization: Bearer <admin_token>
Content-Type: multipart/form-data

file: <arquivo>
```

### Favoritos

#### Adicionar Favorito
```http
POST /api/favoritos/ponto/{pontoId}
Authorization: Bearer <token>
```

#### Listar Favoritos
```http
GET /api/favoritos
Authorization: Bearer <token>
```

## 🗄️ Estrutura do Banco de Dados

### PostgreSQL (Relacional)

- **usuarios**: Usuários do sistema
- **pontos_turisticos**: Pontos turísticos cadastrados
- **hospedagens**: Hospedagens relacionadas aos pontos
- **avaliacoes**: Avaliações dos usuários
- **favoritos**: Pontos favoritos dos usuários

### MongoDB (NoSQL)

- **comentarios**: Comentários detalhados com respostas
- **fotos**: Metadados das fotos (arquivos em disco)

## 🔒 Segurança

- Autenticação JWT
- Senhas criptografadas com BCrypt
- Controle de acesso baseado em roles (USER/ADMIN)
- Validação de dados de entrada
- CORS configurado

## 📝 Regras de Negócio Implementadas

- ✅ Nome, cidade e descrição obrigatórios para pontos turísticos
- ✅ Não permite dois pontos com mesmo nome na mesma cidade
- ✅ Email único e validado
- ✅ Usuário pode avaliar apenas uma vez por ponto (pode editar)
- ✅ Nota entre 1 e 5
- ✅ Comentários não podem ser vazios e têm máximo de 500 caracteres
- ✅ Média de notas calculada automaticamente
- ✅ Limite de 10 fotos por ponto turístico
- ✅ Comentários ordenados por data (mais recentes primeiro)
- ✅ Usuário comum só edita/exclui seus próprios comentários
- ✅ Admin pode excluir qualquer comentário

## 🎨 Frontend React

O frontend React está localizado na pasta `frontend/` e oferece uma interface moderna e responsiva.

### Funcionalidades do Frontend:
- ✅ Autenticação completa (Login/Registro)
- ✅ Listagem de pontos turísticos com filtros avançados
- ✅ Visualização detalhada de pontos turísticos
- ✅ Sistema de avaliações (1-5 estrelas)
- ✅ Sistema de comentários com respostas
- ✅ Upload e galeria de fotos
- ✅ Listagem de hospedagens
- ✅ Sistema de favoritos
- ✅ Design responsivo (mobile-first)
- ✅ Navegação intuitiva com React Router

### Estrutura do Frontend:
```
frontend/
├── src/
│   ├── components/     # Componentes reutilizáveis
│   ├── pages/          # Páginas principais
│   ├── services/       # Serviços de API
│   ├── context/        # Context API (autenticação)
│   └── ...
├── public/
└── package.json
```

Para mais detalhes, consulte o [README do Frontend](frontend/README.md).

## 🧪 Testes

Para executar os testes:

```bash
mvn test
```

## 📦 Estrutura do Projeto

```
projeto/
├── src/                      # Backend Spring Boot
│   ├── main/
│   │   ├── java/com/turismo/
│   │   │   ├── controller/      # Controllers REST
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── model/           # Entidades JPA
│   │   │   ├── mongodb/model/    # Modelos MongoDB
│   │   │   ├── repository/      # Repositórios JPA
│   │   │   ├── mongodb/repository/ # Repositórios MongoDB
│   │   │   ├── security/         # Configuração de segurança
│   │   │   ├── service/         # Serviços de negócio
│   │   │   └── config/          # Configurações
│   │   └── resources/
│   │       └── application.yml  # Configurações da aplicação
│   └── test/                     # Testes
├── frontend/                 # Frontend React
│   ├── src/
│   │   ├── components/       # Componentes React
│   │   ├── pages/           # Páginas
│   │   ├── services/         # Serviços de API
│   │   └── context/          # Context API
│   └── package.json
└── pom.xml                   # Maven
```

## 🐛 Troubleshooting

### Erro de conexão com PostgreSQL
- Verifique se o PostgreSQL está rodando
- Confirme usuário, senha e nome do banco no `application.yml`

### Erro de conexão com MongoDB
- Verifique se o MongoDB está rodando na porta 27017
- Confirme a URI no `application.yml`

### Erro de conexão com Redis
- Verifique se o Redis está rodando na porta 6379
- O cache é opcional, mas recomendado para melhor performance

### Erro ao fazer upload de fotos
- Verifique permissões de escrita no diretório `./uploads`
- Confirme o tamanho máximo do arquivo (10MB)

## 📄 Licença

Este projeto foi desenvolvido como sistema de exemplo para gestão de pontos turísticos.

## 👥 Autor

Sistema desenvolvido para demonstração de tecnologias Spring Boot, JPA, MongoDB e Redis.

---

**Nota:** Para produção, configure adequadamente:
- Variáveis de ambiente para credenciais
- HTTPS
- Rate limiting
- Logging adequado
- Monitoramento

