-- =========================================================
-- Script de Dados de Exemplo - Sistema de Turismo
-- =========================================================
-- Este script popula o banco de dados com pontos turísticos
-- brasileiros realistas para teste e demonstração

-- Limpar dados antigos (opcional)
-- DELETE FROM avaliacoes;
-- DELETE FROM hospedagens;
-- DELETE FROM pontos_turisticos;
-- DELETE FROM usuarios;

-- =========================================================
-- 1. INSERIR USUÁRIOS EXEMPLO
-- =========================================================
INSERT INTO usuarios (login, email, senha_hash, role, criado_em, atualizado_em) VALUES
('usuario_teste', 'teste@example.com', '$2a$10$WW0/OEZu/8KxM.KSb3jtFuzCABVL4Fd9xGWzfXYlT9qmE6X8yGoZe', 'USER', NOW(), NOW()),
('admin_demo', 'admin@example.com', '$2a$10$WW0/OEZu/8KxM.KSb3jtFuzCABVL4Fd9xGWzfXYlT9qmE6X8yGoZe', 'ADMIN', NOW(), NOW()),
('viajante', 'viajante@example.com', '$2a$10$WW0/OEZu/8KxM.KSb3jtFuzCABVL4Fd9xGWzfXYlT9qmE6X8yGoZe', 'USER', NOW(), NOW());

-- =========================================================
-- 2. INSERIR PONTOS TURÍSTICOS
-- =========================================================

-- Cristo Redentor - Rio de Janeiro
INSERT INTO pontos_turisticos (nome, descricao, cidade, estado, pais, latitude, longitude, endereco, criado_por_id, criado_em, atualizado_em)
VALUES (
  'Cristo Redentor',
  'Monumento icônico do Rio de Janeiro com vista panorâmica da cidade. Construído em 1931, é considerado uma das Sete Maravilhas do Mundo.',
  'Rio de Janeiro',
  'Rio de Janeiro',
  'Brasil',
  -22.951945,
  -43.210487,
  'Alto da Boa Vista - Rio de Janeiro - RJ',
  1,
  NOW(),
  NOW()
);

-- Pão de Açúcar - Rio de Janeiro
INSERT INTO pontos_turisticos (nome, descricao, cidade, estado, pais, latitude, longitude, endereco, criado_por_id, criado_em, atualizado_em)
VALUES (
  'Pão de Açúcar',
  'Morros de 396m de altura com teleféricos oferecendo vistas espetaculares da Baía de Guanabara e da Praia de Copacabana.',
  'Rio de Janeiro',
  'Rio de Janeiro',
  'Brasil',
  -22.954556,
  -43.162222,
  'Av. Pasteur - Rio de Janeiro - RJ',
  1,
  NOW(),
  NOW()
);

-- Cataratas do Iguaçu - Paraná
INSERT INTO pontos_turisticos (nome, descricao, cidade, estado, pais, latitude, longitude, endereco, criado_por_id, criado_em, atualizado_em)
VALUES (
  'Cataratas do Iguaçu',
  'Um dos maiores conjuntos de cachoeiras do mundo com 275 quedas de água. Declarada Patrimônio Natural da Humanidade.',
  'Foz do Iguaçu',
  'Paraná',
  'Brasil',
  -25.594834,
  -54.557222,
  'Rodovia BR-469 - Foz do Iguaçu - PR',
  1,
  NOW(),
  NOW()
);

-- Lençóis Maranhenses - Maranhão
INSERT INTO pontos_turisticos (nome, descricao, cidade, estado, pais, latitude, longitude, endereco, criado_por_id, criado_em, atualizado_em)
VALUES (
  'Lençóis Maranhenses',
  'Parque nacional com paisagem única de dunas brancas e lagoas de água doce. Patrimônio Natural da Humanidade.',
  'Barreirinhas',
  'Maranhão',
  'Brasil',
  -2.749444,
  -42.827222,
  'Barreirinhas - MA',
  1,
  NOW(),
  NOW()
);

-- Praia de Copacabana - Rio de Janeiro
INSERT INTO pontos_turisticos (nome, descricao, cidade, estado, pais, latitude, longitude, endereco, criado_por_id, criado_em, atualizado_em)
VALUES (
  'Praia de Copacabana',
  'Uma das praias mais famosas do Brasil com 4km de extensão. Famosa pela areia branca e vida noturna vibrante.',
  'Rio de Janeiro',
  'Rio de Janeiro',
  'Brasil',
  -22.974722,
  -43.186389,
  'Copacabana - Rio de Janeiro - RJ',
  1,
  NOW(),
  NOW()
);

-- Ipanema - Rio de Janeiro
INSERT INTO pontos_turisticos (nome, descricao, cidade, estado, pais, latitude, longitude, endereco, criado_por_id, criado_em, atualizado_em)
VALUES (
  'Praia de Ipanema',
  'Bairro nobre com praia de águas calmas. Conhecido pela vida cultural, bares e restaurantes sofisticados.',
  'Rio de Janeiro',
  'Rio de Janeiro',
  'Brasil',
  -22.983889,
  -43.195556,
  'Ipanema - Rio de Janeiro - RJ',
  1,
  NOW(),
  NOW()
);

-- Pelourinho - Salvador
INSERT INTO pontos_turisticos (nome, descricao, cidade, estado, pais, latitude, longitude, endereco, criado_por_id, criado_em, atualizado_em)
VALUES (
  'Pelourinho',
  'Centro histórico de Salvador com arquitetura colonial preservada. Patrimônio Cultural da Humanidade pela UNESCO.',
  'Salvador',
  'Bahia',
  'Brasil',
  -12.972222,
  -38.510833,
  'Pelourinho - Salvador - BA',
  1,
  NOW(),
  NOW()
);

-- Ouro Preto - Minas Gerais
INSERT INTO pontos_turisticos (nome, descricao, cidade, estado, pais, latitude, longitude, endereco, criado_por_id, criado_em, atualizado_em)
VALUES (
  'Ouro Preto',
  'Cidade histórica do ciclo do ouro com igrejas barrocas e museus. Patrimônio Cultural da Humanidade.',
  'Ouro Preto',
  'Minas Gerais',
  'Brasil',
  -20.383611,
  -43.509444,
  'Ouro Preto - MG',
  1,
  NOW(),
  NOW()
);

-- Florianópolis - Santa Catarina
INSERT INTO pontos_turisticos (nome, descricao, cidade, estado, pais, latitude, longitude, endereco, criado_por_id, criado_em, atualizado_em)
VALUES (
  'Florianópolis',
  'Ilha com 42 praias diferentes, cada uma com suas características especiais. Destino popular para surfistas e turistas.',
  'Florianópolis',
  'Santa Catarina',
  'Brasil',
  -27.596389,
  -48.548333,
  'Florianópolis - SC',
  1,
  NOW(),
  NOW()
);

-- Praia de Jericoacoara - Ceará
INSERT INTO pontos_turisticos (nome, descricao, cidade, estado, pais, latitude, longitude, endereco, criado_por_id, criado_em, atualizado_em)
VALUES (
  'Jericoacoara',
  'Praia paradisíaca com dunas, lagoas de água doce e pôr do sol espetacular. Ideal para windsurf e kitesuf.',
  'Jijoca de Jericoacoara',
  'Ceará',
  'Brasil',
  -2.637222,
  -40.412500,
  'Jericoacoara - CE',
  1,
  NOW(),
  NOW()
);

-- =========================================================
-- 3. INSERIR HOSPEDAGENS
-- =========================================================
INSERT INTO hospedagens (ponto_id, nome, endereco, telefone, email, site, preco_noite, criado_em, atualizado_em) VALUES
(1, 'Hotel Cristo Redentor', 'Alto da Boa Vista - Rio de Janeiro', '(21) 2131-8000', 'info@hotelcristo.com', 'www.hotelcristo.com', 450.00, NOW(), NOW()),
(1, 'Pousada Vista Panorâmica', 'Alto da Boa Vista - Rio de Janeiro', '(21) 2131-8100', 'pousada@vista.com', 'www.vistapanoramica.com', 350.00, NOW(), NOW());

INSERT INTO hospedagens (ponto_id, nome, endereco, telefone, email, site, preco_noite, criado_em, atualizado_em) VALUES
(3, 'Belmond das Cataratas', 'Rodovia BR-469 - Foz do Iguaçu', '(45) 2102-7000', 'info@belmond.com', 'www.belmond.com', 800.00, NOW(), NOW()),
(3, 'Recanto da Cascata', 'Próximo ao Parque - Foz do Iguaçu', '(45) 3525-1000', 'recanto@cascata.com', 'www.recantocascata.com', 350.00, NOW(), NOW());

INSERT INTO hospedagens (ponto_id, nome, endereco, telefone, email, site, preco_noite, criado_em, atualizado_em) VALUES
(5, 'Copacabana Palace', 'Avenida Atlântica - Copacabana', '(21) 2548-7000', 'info@copacabanapalace.com', 'www.copacabanapalace.com', 1200.00, NOW(), NOW()),
(5, 'Pousada Copacabana', 'Rua Figueiredo Magalhães - Copacabana', '(21) 2521-3800', 'pousada@copa.com', 'www.pousadacopa.com', 250.00, NOW(), NOW());

INSERT INTO hospedagens (ponto_id, nome, endereco, telefone, email, site, preco_noite, criado_em, atualizado_em) VALUES
(6, 'Fasano Rio', 'Avenida Vieira Souto - Ipanema', '(21) 3202-4000', 'info@fasano.com', 'www.fasano.com', 950.00, NOW(), NOW());

INSERT INTO hospedagens (ponto_id, nome, endereco, telefone, email, site, preco_noite, criado_em, atualizado_em) VALUES
(7, 'Pelourinho Hotel', 'Rua da Ordem Terceira - Salvador', '(71) 3241-6363', 'info@pelourohotel.com', 'www.pelourohotel.com', 400.00, NOW(), NOW());

-- =========================================================
-- 4. AVALIACOES (OPCIONAL - Criar via API é melhor)
-- =========================================================
INSERT INTO avaliacoes (ponto_id, usuario_id, nota, criado_em, atualizado_em) VALUES
(1, 1, 5, NOW(), NOW()),
(1, 2, 5, NOW(), NOW()),
(1, 3, 4, NOW(), NOW());

INSERT INTO avaliacoes (ponto_id, usuario_id, nota, criado_em, atualizado_em) VALUES
(3, 1, 5, NOW(), NOW()),
(3, 2, 5, NOW(), NOW());

INSERT INTO avaliacoes (ponto_id, usuario_id, nota, criado_em, atualizado_em) VALUES
(5, 1, 4, NOW(), NOW()),
(5, 3, 4, NOW(), NOW());

-- =========================================================
-- INSTRUÇÕES
-- =========================================================
-- 1. Execute este script no banco PostgreSQL: turismo_db
-- 2. As senhas dos usuários são: "123456"
-- 3. Credenciais para teste:
--    - Login: usuario_teste / Senha: 123456
--    - Login: viajante / Senha: 123456
--    - Login: admin_demo / Senha: 123456 (role ADMIN)

-- Após inserir dados, você pode:
-- - Acessar /pontos-turisticos para visualizar os pontos
-- - Fazer upload de fotos via API
-- - Adicionar comentários
-- - Adicionar mais avaliações

-- =========================================================
