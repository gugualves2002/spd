# 🔧 Configuração do PostgreSQL - Resolução de Erros

## ❌ Erro Atual

```
FATAL: autenticação do tipo senha falhou para o usuário "postgres"
```

Este erro indica que a senha do PostgreSQL configurada no `application.yml` não está correta.

---

## ✅ Solução 1: Verificar/Atualizar Senha no PostgreSQL

### Passo 1: Conectar ao PostgreSQL

Abra o **pgAdmin** ou use o **psql** via linha de comando:

```powershell
# Se tiver psql no PATH
psql -U postgres

# Ou via pgAdmin (interface gráfica)
```

### Passo 2: Alterar Senha do Usuário postgres

No **psql**, execute:

```sql
ALTER USER postgres WITH PASSWORD 'postgres';
```

Ou se quiser usar outra senha:

```sql
ALTER USER postgres WITH PASSWORD 'sua_nova_senha_aqui';
```

### Passo 3: Atualizar application.yml

Edite o arquivo `src/main/resources/application.yml` e atualize a senha:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/turismo_db
    username: postgres
    password: postgres  # ← Atualize aqui com a senha correta
```

---

## ✅ Solução 2: Criar Banco de Dados

### Passo 1: Conectar ao PostgreSQL

```powershell
psql -U postgres
```

### Passo 2: Criar Banco de Dados

```sql
-- Criar banco de dados
CREATE DATABASE turismo_db;

-- Verificar se foi criado
\l
```

### Passo 3: Verificar Usuário

```sql
-- Ver usuários
\du

-- Se necessário, criar usuário
CREATE USER postgres WITH PASSWORD 'postgres';
ALTER USER postgres WITH SUPERUSER;
```

---

## ✅ Solução 3: Usar Credenciais Diferentes

Se você tem um usuário/senha diferente do PostgreSQL:

### Atualizar application.yml:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/turismo_db
    username: seu_usuario
    password: sua_senha
```

---

## ✅ Solução 4: Verificar se PostgreSQL está Rodando

### Windows (PowerShell):

```powershell
# Verificar serviço PostgreSQL
Get-Service -Name postgresql*

# Se não estiver rodando, iniciar
Start-Service postgresql-x64-XX  # Substitua XX pela versão
```

### Verificar Porta:

```powershell
# Verificar se a porta 5432 está em uso
netstat -ano | findstr :5432
```

---

## ✅ Solução 5: Resetar Senha do PostgreSQL (Windows)

### Via Arquivo pg_hba.conf:

1. Localize o arquivo `pg_hba.conf`:
   - Geralmente em: `C:\Program Files\PostgreSQL\XX\data\pg_hba.conf`
   - Ou: `C:\ProgramData\PostgreSQL\XX\data\pg_hba.conf`

2. Edite o arquivo e altere a linha de autenticação:
   ```
   # De:
   host    all             all             127.0.0.1/32            md5
   
   # Para (temporariamente):
   host    all             all             127.0.0.1/32            trust
   ```

3. Reinicie o serviço PostgreSQL:
   ```powershell
   Restart-Service postgresql-x64-XX
   ```

4. Conecte sem senha e altere:
   ```powershell
   psql -U postgres
   ```
   ```sql
   ALTER USER postgres WITH PASSWORD 'postgres';
   ```

5. **IMPORTANTE**: Reverta o `pg_hba.conf` para `md5` e reinicie novamente.

---

## 🧪 Testar Conexão

### Via psql:

```powershell
psql -U postgres -d turismo_db -h localhost
```

Se pedir senha, digite a senha configurada.

### Via PowerShell (teste de conexão):

```powershell
# Instalar módulo PostgreSQL (se necessário)
Install-Module -Name Posh-SQL -Force

# Testar conexão
$connString = "Host=localhost;Port=5432;Database=turismo_db;Username=postgres;Password=postgres"
# Tente conectar usando algum cliente PostgreSQL
```

---

## 📝 Checklist de Verificação

Antes de executar a aplicação, verifique:

- [ ] PostgreSQL está instalado e rodando
- [ ] Serviço PostgreSQL está ativo
- [ ] Banco de dados `turismo_db` existe
- [ ] Usuário `postgres` existe e tem permissões
- [ ] Senha do usuário está correta no `application.yml`
- [ ] Porta 5432 está acessível
- [ ] Firewall não está bloqueando a conexão

---

## 🔍 Verificar Configuração Atual

Execute no PowerShell para verificar a configuração:

```powershell
# Ver conteúdo do application.yml
Get-Content src\main\resources\application.yml | Select-String -Pattern "postgres"
```

---

## 🚀 Após Corrigir

Depois de corrigir a senha, execute novamente:

```powershell
mvn spring-boot:run
```

A aplicação deve conectar ao PostgreSQL com sucesso.

---

## ⚠️ Nota de Segurança

**NUNCA** commite o arquivo `application.yml` com senhas reais em produção. Use variáveis de ambiente:

```yaml
spring:
  datasource:
    password: ${DB_PASSWORD:postgres}  # Usa variável de ambiente ou padrão
```

E defina a variável:
```powershell
$env:DB_PASSWORD = "sua_senha_segura"
```

