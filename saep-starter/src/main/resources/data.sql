-- ============================================================
-- SAEP Starter - dados iniciais
-- INSERT IGNORE + ids fixos = pode rodar várias vezes sem duplicar.
-- Datas relativas a CURDATE(): sempre existe um empréstimo atrasado.
--
-- LOGIN:  admin / admin123        (ADMIN)
--         bibliotecario / biblio123 (USER)
-- ============================================================

INSERT IGNORE INTO usuarios (id, nome, username, password, role, ativo) VALUES
 (1, 'Administrador do Sistema', 'admin',         '$2a$10$h624TXpcXYey7wChlB42M.zEbkOmp7JucRt0FgvnNszzednDWliVu', 'ADMIN', TRUE),
 (2, 'Maria Bibliotecária',      'bibliotecario', '$2a$10$lDvO5EdkBQoOx5wMk2wOquKYPqKp/r.1uDGtojB7PBXFroTrAI5VC', 'USER',  TRUE),
 (3, 'Conta Desativada',         'inativo',       '$2a$10$lDvO5EdkBQoOx5wMk2wOquKYPqKp/r.1uDGtojB7PBXFroTrAI5VC', 'USER',  FALSE);

INSERT IGNORE INTO alunos (id, nome, matricula, email, telefone, ativo) VALUES
 (1, 'Ana Souza',       '2024001', 'ana.souza@escola.edu.br',   '(15) 99111-2233', TRUE),
 (2, 'Bruno Lima',      '2024002', 'bruno.lima@escola.edu.br',  '(15) 99222-3344', TRUE),
 (3, 'Carla Mendes',    '2024003', 'carla.mendes@escola.edu.br', NULL,             TRUE),
 (4, 'Diego Ferreira',  '2024004', 'diego.ferreira@escola.edu.br', '(15) 99444-5566', FALSE);

-- quantidade_disponivel = quantidade - empréstimos ATIVOS do livro
INSERT IGNORE INTO livros (id, titulo, autor, isbn, categoria, quantidade, quantidade_disponivel) VALUES
 (1, 'Dom Casmurro',                 'Machado de Assis',      '978-85-0001-001-1', 'Literatura', 3, 2),
 (2, 'Código Limpo',                 'Robert C. Martin',      '978-85-0001-002-8', 'Tecnologia', 2, 0),
 (3, 'O Pequeno Príncipe',           'Antoine de Saint-Exupéry', '978-85-0001-003-5', 'Infantojuvenil', 4, 4),
 (4, 'Banco de Dados: Projeto e Implementação', 'Carlos Heuser', '978-85-0001-004-2', 'Tecnologia', 5, 5);

INSERT IGNORE INTO emprestimos (id, aluno_id, livro_id, data_emprestimo, data_devolucao_prevista, data_devolucao_real, status) VALUES
 (1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 6 DAY),  NULL,                                'ATIVO'),
 (2, 2, 2, DATE_SUB(CURDATE(), INTERVAL 3 DAY),  DATE_ADD(CURDATE(), INTERVAL 11 DAY), NULL,                                'ATIVO'),
 (3, 3, 3, DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_SUB(CURDATE(), INTERVAL 16 DAY), DATE_SUB(CURDATE(), INTERVAL 18 DAY), 'DEVOLVIDO'),
 (4, 1, 2, DATE_SUB(CURDATE(), INTERVAL 1 DAY),  DATE_ADD(CURDATE(), INTERVAL 13 DAY), NULL,                                'ATIVO');
