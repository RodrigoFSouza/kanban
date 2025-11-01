-- Secretarias
INSERT INTO secretarias (id, nome, email) VALUES (1, 'Planejamento', 'planejamento@org.gov');
INSERT INTO secretarias (id, nome, email) VALUES (2, 'Tecnologia', 'tecnologia@org.gov');
INSERT INTO secretarias (id, nome, email) VALUES (3, 'Saúde', 'saude@org.gov');
INSERT INTO secretarias (id, nome, email) VALUES (4, 'Educação', 'educacao@org.gov');
INSERT INTO secretarias (id, nome, email) VALUES (5, 'Infraestrutura', 'infraestrutura@org.gov');

-- Responsáveis
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (1, 'Ana Silva', 'ana.silva@org.gov', 'Analista', 1);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (2, 'Bruno Santos', 'bruno.santos@org.gov', 'Coordenador', 2);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (3, 'Carla Souza', 'carla.souza@org.gov', 'Gestora', 3);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (4, 'Daniel Almeida', 'daniel.almeida@org.gov', 'Engenheiro', 5);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (5, 'Eduardo Lima', 'eduardo.lima@org.gov', 'Analista', 2);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (6, 'Fernanda Costa', 'fernanda.costa@org.gov', 'Coordenadora', 4);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (7, 'Gabriel Rocha', 'gabriel.rocha@org.gov', 'Arquiteto', 5);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (8, 'Helena Dias', 'helena.dias@org.gov', 'Analista', 1);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (9, 'Igor Martins', 'igor.martins@org.gov', 'Desenvolvedor', 2);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (10, 'Juliana Nunes', 'juliana.nunes@org.gov', 'Analista', 3);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (11, 'Karla Ferreira', 'karla.ferreira@org.gov', 'Gestora', 4);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (12, 'Leonardo Prado', 'leonardo.prado@org.gov', 'DevOps', 2);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (13, 'Mariana Teixeira', 'mariana.teixeira@org.gov', 'Analista', 1);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (14, 'Nelson Carvalho', 'nelson.carvalho@org.gov', 'Engenheiro', 5);
INSERT INTO responsaveis (id, nome, email, cargo, secretaria_id) VALUES (15, 'Olivia Mendes', 'olivia.mendes@org.gov', 'Coordenadora', 3);

-- Projetos (apenas campos obrigatórios + status)
INSERT INTO projetos (id, nome, status) VALUES (1, 'Projeto Planejamento Urbano', 'ANDAMENTO');
INSERT INTO projetos (id, nome, status) VALUES (2, 'Sistema de Gestão Escolar', 'INICIAR');
INSERT INTO projetos (id, nome, status) VALUES (3, 'Portal da Saúde', 'ANDAMENTO');
INSERT INTO projetos (id, nome, status) VALUES (4, 'Infraestrutura Viária', 'ATRASADO');
INSERT INTO projetos (id, nome, status) VALUES (5, 'Modernização de Data Center', 'ANDAMENTO');
INSERT INTO projetos (id, nome, status) VALUES (6, 'Telemedicina Municipal', 'INICIAR');
INSERT INTO projetos (id, nome, status) VALUES (7, 'Bibliotecas Digitais', 'CONCLUIDO');
INSERT INTO projetos (id, nome, status) VALUES (8, 'Rede de Fibra Óptica', 'ANDAMENTO');
INSERT INTO projetos (id, nome, status) VALUES (9, 'Aplicativo de Transporte', 'ANDAMENTO');
INSERT INTO projetos (id, nome, status) VALUES (10, 'Sistema de Pagamentos', 'INICIAR');
INSERT INTO projetos (id, nome, status) VALUES (11, 'Gestão de Obras Públicas', 'ATRASADO');
INSERT INTO projetos (id, nome, status) VALUES (12, 'Plataforma de Transparência', 'ANDAMENTO');
INSERT INTO projetos (id, nome, status) VALUES (13, 'Educação à Distância', 'CONCLUIDO');
INSERT INTO projetos (id, nome, status) VALUES (14, 'Monitoramento de Tráfego', 'ANDAMENTO');
INSERT INTO projetos (id, nome, status) VALUES (15, 'Cadastro Único Municipal', 'INICIAR');

-- Relações Projeto-Responsável (cada projeto com 1-3 responsáveis)
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (1, 1);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (1, 8);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (2, 6);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (2, 13);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (3, 10);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (3, 15);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (4, 4);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (4, 14);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (5, 2);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (5, 12);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (6, 3);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (6, 10);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (7, 6);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (8, 2);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (8, 9);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (9, 7);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (9, 5);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (10, 12);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (10, 9);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (11, 4);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (11, 7);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (12, 1);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (12, 5);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (13, 6);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (13, 11);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (14, 2);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (14, 12);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (15, 3);
INSERT INTO projeto_responsavel (projeto_id, responsavel_id) VALUES (15, 8);