-- V5: novas categorias e três prestadores de exemplo (Pedro Victor, José Sousa, Anna Celestino).
-- ATENÇÃO (dados de desenvolvimento):
--   * E-mails e WhatsApp abaixo são FICTÍCIOS: troque pelos reais (veja o UPDATE no final do guia).
--   * Senha inicial dos três: Chama@2026 (hash BCrypt). Troque/remova antes de ir para produção.
--   * Os perfis já nascem PUBLICADOS (equivale a identidade verificada) para aparecerem na busca.
--   * Valores dos serviços ficam "a combinar", pois não foram informados.
-- Idempotente: pode ser reaplicada sem duplicar (ON CONFLICT / NOT EXISTS).

INSERT INTO categoria (nome) VALUES ('Cozinheiro(a)'), ('Professor(a) particular')
ON CONFLICT (nome) DO NOTHING;

-- ---------------------------------------------------------------- Pedro Victor
INSERT INTO usuario (nome, email, senha_hash, telefone_whatsapp, tipo, cidade_id)
SELECT 'Pedro Victor', 'pedro.victor@exemplo.com',
       '$2a$10$dKy5Javt.jAyfAX.C0LcFuVKzdSqN4/plUwMtCFsCHHj6.av1QiD.', '83900000001', 'PRESTADOR', c.id
FROM cidade c WHERE c.nome = 'Brejo dos Santos' AND c.uf = 'PB'
ON CONFLICT (email) DO NOTHING;

INSERT INTO perfil_prestador (usuario_id, categoria_id, cidade_id, descricao, regiao_atendida, exibir_whatsapp, status)
SELECT u.id,
       (SELECT id FROM categoria WHERE nome = 'Cozinheiro(a)'),
       (SELECT id FROM cidade WHERE nome = 'Brejo dos Santos' AND uf = 'PB'),
       'Meu nome é Pedro Victor e sou responsável por uma equipe formada por três cozinheiros apaixonados pela arte da gastronomia. Trabalhamos com dedicação e criatividade para oferecer pratos saborosos e preparados com qualidade, carinho e atenção aos detalhes.

Nosso cardápio é diversificado, com especialidades da culinária brasileira, massas variadas e algumas opções da gastronomia francesa e italiana. Buscamos proporcionar uma experiência gastronômica especial, unindo sabores tradicionais, técnicas culinárias e um toque de criatividade em cada prato.

Nosso compromisso é oferecer uma comida de qualidade, preparada com dedicação, para tornar cada refeição um momento especial.',
       'Brejo dos Santos, Catolé do Rocha, Jericó, Pombal', TRUE, 'PUBLICADO'
FROM usuario u WHERE u.email = 'pedro.victor@exemplo.com'
ON CONFLICT (usuario_id) DO NOTHING;

INSERT INTO servico (perfil_id, nome, tipo_cobranca, valor)
SELECT p.id, 'Refeições e cozinha para eventos', 'A_COMBINAR', NULL
FROM perfil_prestador p JOIN usuario u ON u.id = p.usuario_id
WHERE u.email = 'pedro.victor@exemplo.com'
  AND NOT EXISTS (SELECT 1 FROM servico s WHERE s.perfil_id = p.id AND s.nome = 'Refeições e cozinha para eventos');

-- ---------------------------------------------------------------- José Sousa
INSERT INTO usuario (nome, email, senha_hash, telefone_whatsapp, tipo, cidade_id)
SELECT 'José Sousa', 'jose.sousa@exemplo.com',
       '$2a$10$sOyhIMeUJFuWomDa61l5ieqkyF1o5lFxVTGCCb85SBelO4sPJ1fLK', '84900000002', 'PRESTADOR', c.id
FROM cidade c WHERE c.nome = 'Alexandria' AND c.uf = 'RN'
ON CONFLICT (email) DO NOTHING;

INSERT INTO perfil_prestador (usuario_id, categoria_id, cidade_id, descricao, regiao_atendida, exibir_whatsapp, status)
SELECT u.id,
       (SELECT id FROM categoria WHERE nome = 'Eletricista'),
       (SELECT id FROM cidade WHERE nome = 'Alexandria' AND uf = 'RN'),
       'Profissional eletricista especializado em instalações, manutenções e reparos elétricos. Trabalho com responsabilidade, segurança e dedicação, oferecendo serviços de qualidade para residências e estabelecimentos comerciais, sempre buscando a satisfação dos clientes.',
       'Alexandria, Marcelino Vieira, Bom Sucesso', TRUE, 'PUBLICADO'
FROM usuario u WHERE u.email = 'jose.sousa@exemplo.com'
ON CONFLICT (usuario_id) DO NOTHING;

INSERT INTO servico (perfil_id, nome, tipo_cobranca, valor)
SELECT p.id, 'Instalações, manutenções e reparos elétricos', 'A_COMBINAR', NULL
FROM perfil_prestador p JOIN usuario u ON u.id = p.usuario_id
WHERE u.email = 'jose.sousa@exemplo.com'
  AND NOT EXISTS (SELECT 1 FROM servico s WHERE s.perfil_id = p.id
                  AND s.nome = 'Instalações, manutenções e reparos elétricos');

-- ---------------------------------------------------------------- Anna Celestino
INSERT INTO usuario (nome, email, senha_hash, telefone_whatsapp, tipo, cidade_id)
SELECT 'Anna Celestino', 'anna.celestino@exemplo.com',
       '$2a$10$VJ67hVGRzYsYdICHYJBrZuBd66tjacefpcVilzrwHou3SQt3ZiWL6', '83900000003', 'PRESTADOR', c.id
FROM cidade c WHERE c.nome = 'Sousa' AND c.uf = 'PB'
ON CONFLICT (email) DO NOTHING;

INSERT INTO perfil_prestador (usuario_id, categoria_id, cidade_id, descricao, regiao_atendida, exibir_whatsapp, status)
SELECT u.id,
       (SELECT id FROM categoria WHERE nome = 'Professor(a) particular'),
       (SELECT id FROM cidade WHERE nome = 'Sousa' AND uf = 'PB'),
       'Professora particular de Matemática, História e Inglês, com formação em duas dessas áreas e curso de inglês. Atuo como forma de renda extra.',
       'Sousa, Aparecida, Nazarezinho', TRUE, 'PUBLICADO'
FROM usuario u WHERE u.email = 'anna.celestino@exemplo.com'
ON CONFLICT (usuario_id) DO NOTHING;

INSERT INTO servico (perfil_id, nome, tipo_cobranca, valor)
SELECT p.id, 'Aulas particulares', 'A_COMBINAR', NULL
FROM perfil_prestador p JOIN usuario u ON u.id = p.usuario_id
WHERE u.email = 'anna.celestino@exemplo.com'
  AND NOT EXISTS (SELECT 1 FROM servico s WHERE s.perfil_id = p.id AND s.nome = 'Aulas particulares');
