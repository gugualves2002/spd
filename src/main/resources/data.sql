-- Script para criar usuário admin inicial
-- A senha é "admin123" (hash BCrypt)
-- Execute este script após a primeira execução da aplicação ou crie manualmente

-- Exemplo de inserção (a senha será criptografada pelo Spring Security)
-- INSERT INTO usuarios (login, email, senha_hash, role, created_at)
-- VALUES ('admin', 'admin@turismo.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN', CURRENT_TIMESTAMP);

-- Nota: O hash acima corresponde à senha "admin123"
-- Para gerar um novo hash, use o BCryptPasswordEncoder do Spring Security

