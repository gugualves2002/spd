# 🗄️ Criar Banco de Dados PostgreSQL

## ❌ Erro Atual

```
FATAL: banco de dados "turismo_db" não existe
```

A autenticação funcionou! Agora só falta criar o banco de dados.

---

## ✅ Solução Rápida (PowerShell)

### Opção 1: Via psql (Linha de Comando)

```powershell
# Conectar ao PostgreSQL
psql -U postgres

# No prompt do psql, execute:
CREATE DATABASE turismo_db;

# Verificar se foi criado
\l turismo_db

# Sair
\q
```

### Opção 2: Comando Único

```powershell
# Criar banco diretamente
psql -U postgres -c "CREATE DATABASE turismo_db;"
```

---

## ✅ Solução via pgAdmin (Interface Gráfica)

1. Abra o **pgAdmin**
2. Conecte ao servidor PostgreSQL
3. Clique com botão direito em **Databases**
4. Selecione **Create** → **Database...**
5. Nome: `turismo_db`
6. Clique em **Save**

---

## 🧪 Verificar se Funcionou

```powershell
# Conectar ao banco criado
psql -U postgres -d turismo_db

# Se conectar sem erro, está funcionando!
\q
```

---

## 🚀 Após Criar o Banco

Execute novamente a aplicação:

```powershell
mvn spring-boot:run
```

O Hibernate criará automaticamente as tabelas com `ddl-auto: update`.

---

## 📝 Comandos Completos (Copiar e Colar)

```powershell
# 1. Criar banco de dados
psql -U postgres -c "CREATE DATABASE turismo_db;"

# 2. Verificar
psql -U postgres -c "\l turismo_db"

# 3. Executar aplicação
mvn spring-boot:run
```

---

## ⚠️ Se Der Erro de Permissão

Se você não tiver permissão para criar banco, execute como superusuário:

```sql
-- No psql como postgres
ALTER USER postgres WITH SUPERUSER;
CREATE DATABASE turismo_db;
```

