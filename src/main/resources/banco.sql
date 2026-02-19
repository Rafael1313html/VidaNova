-- ============================================================
-- 📊 CRIAR BANCO DE DADOS
-- ============================================================
CREATE DATABASE IF NOT EXISTS vidanova;
USE vidanova;

-- ============================================================
-- 👤 TABELA PACIENTE
-- ============================================================
CREATE TABLE IF NOT EXISTS paciente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL
);

-- ============================================================
-- 📍 TABELA ENDEREÇO
-- ============================================================
CREATE TABLE IF NOT EXISTS endereco (
    id INT AUTO_INCREMENT PRIMARY KEY, 
    paciente_id INT NOT NULL, 
    numero INT,
    bairro VARCHAR(255),
    rua VARCHAR(255),
    FOREIGN KEY (paciente_id) REFERENCES paciente(id) ON DELETE CASCADE
);

-- ============================================================
-- 📱 TABELA TELEFONE
-- ============================================================
CREATE TABLE IF NOT EXISTS telefone (
    id INT AUTO_INCREMENT PRIMARY KEY,
    paciente_id INT NOT NULL,
    numero VARCHAR(15),
    FOREIGN KEY (paciente_id) REFERENCES paciente(id) ON DELETE CASCADE
);

-- ============================================================
-- 👨‍⚕️ TABELA MÉDICO
-- ============================================================
CREATE TABLE IF NOT EXISTS medico (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    crm VARCHAR(20) UNIQUE NOT NULL
);

-- ============================================================
-- 📋 TABELA ATENDIMENTO
-- ============================================================
CREATE TABLE IF NOT EXISTS atendimento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    paciente_id INT NOT NULL,
    medico_id INT NOT NULL,
    data_atendimento DATE NOT NULL,
    FOREIGN KEY (paciente_id) REFERENCES paciente(id) ON DELETE CASCADE,
    FOREIGN KEY (medico_id) REFERENCES medico(id) ON DELETE CASCADE
);

-- ============================================================
-- ✅ TABELAS CRIADAS COM SUCESSO
-- ============================================================