-- ==========================================================
-- BACKUP DADOS INICIAIS VIDANOVA
-- ==========================================================

-- =========================
-- MÉDICOS
-- =========================

INSERT INTO medico (nome, crm) VALUES
('Carlos', '1010'),
('Rafael', '1011'),
('Pedro', '1012'),
('Arthur', '1013'),
('Maisa', '1014'),
('Natalia', '1015'),
('Gabriela', '1016'),
('Jose', '1017'),
('Fernando', '1018'),
('Patricia', '1019');

-- =========================
-- PACIENTES
-- =========================

INSERT INTO paciente (nome, cpf) VALUES
('Rodrigo', '14569874512'),
('Danilo', '25878936541'),
('Jaciara', '25874136978'),
('Thiago', '45625878410');

-- =========================
-- ENDEREÇOS
-- =========================

INSERT INTO endereco (paciente_id, rua, bairro, numero) VALUES
(1, 'Pedro Mota', 'Centro', 133),
(2, 'Jose Bonifacio', 'Vila Tiberio', 143),
(3, 'Dom Pedro', 'Ipiranga', 154),
(4, 'Laguna', 'JD Paulistano', 555);

-- =========================
-- TELEFONES
-- =========================

INSERT INTO telefone (paciente_id, numero) VALUES
(1, '89999992210'),
(2, '89999992247'),
(3, '89999992296'),
(4, '89999992201');

-- =========================
-- ATENDIMENTOS
-- =========================

INSERT INTO atendimento (paciente_id, medico_id, data_atendimento) VALUES
(1, 1, '2026-02-13'),
(2, 1, '2026-02-13'),
(3, 2, '2026-02-13'),
(4, 2, '2026-02-13');

-- ==========================================================
-- FIM DO BACKUP
-- ==========================================================
