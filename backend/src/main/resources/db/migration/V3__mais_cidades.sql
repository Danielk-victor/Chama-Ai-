-- Mais cidades da região. Nomes já existentes são ignorados (UNIQUE nome+uf).
INSERT INTO cidade (nome, uf) VALUES
 ('João Pessoa', 'PB'), ('Santa Luzia', 'PB'), ('São Mamede', 'PB'), ('Junco do Seridó', 'PB'),
 ('Salgadinho', 'PB'), ('Soledade', 'PB'), ('Pocinhos', 'PB'), ('Barra de Santa Rosa', 'PB'),
 ('Nova Floresta', 'PB'), ('Frei Martinho', 'PB'), ('Nova Palmeira', 'PB'), ('Baraúna', 'PB'),
 ('Tenório', 'PB'), ('Taperoá', 'PB'), ('São José do Sabugi', 'PB'), ('Várzea', 'PB'),
 ('Teixeira', 'PB'), ('Bom Sucesso', 'PB'), ('Catolé do Rocha', 'PB'), ('Alexandria', 'RN')
ON CONFLICT (nome, uf) DO NOTHING;
