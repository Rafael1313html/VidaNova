package org.vidanova.controller;

import org.vidanova.model.Atendimento;
import org.vidanova.model.Medico;
import org.vidanova.model.Paciente;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Banco {

    private Connection conexao;

    // ============================================================
    // 🔌 CONSTRUTOR
    // ============================================================
    public Banco() {
        conectar();
    }

    // ============================================================
    // 🔌 CONECTAR
    // ============================================================
    private void conectar() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String urlSemBanco = "jdbc:mysql://localhost:3306?serverTimezone=UTC";
            String usuario = "root";
            String senha = "roop";

            // conecta sem banco
            Connection tempConnection = DriverManager.getConnection(urlSemBanco, usuario, senha);

            // cria banco se não existir
            try (Statement stmt = tempConnection.createStatement()) {
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS vidanova");
            }

            tempConnection.close();

            // conecta agora no banco vidanova
            String urlComBanco = "jdbc:mysql://localhost:3306/vidanova?allowMultiQueries=true&serverTimezone=UTC";
            conexao = DriverManager.getConnection(urlComBanco, usuario, senha);

            System.out.println("✅ Banco criado/verificado e conectado com sucesso!");

        } catch (Exception e) {
            throw new RuntimeException("❌ Erro ao conectar ao banco", e);
        }
    }

    public void desconectar() {
        try {
            if (conexao != null && !conexao.isClosed()) {
                conexao.close();
                System.out.println("🔌 Conexão encerrada.");
            }
        } catch (SQLException e) {
            System.out.println("❌ Erro ao encerrar conexão: " + e.getMessage());
        }
    }

    // ============================================================
    // 📜 EXECUTAR SCRIPT SQL
    // ============================================================
    public void executarScript() {
        try {
            System.out.println("🔄 Executando script...");

            InputStream input = getClass()
                    .getClassLoader()
                    .getResourceAsStream("banco.sql");

            if (input == null) {
                throw new RuntimeException("Arquivo banco.sql não encontrado em resources!");
            }

            String sql = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            String[] comandos = sql.split(";");

            try (Statement stmt = conexao.createStatement()) {
                for (String comando : comandos) {
                    if (!comando.trim().isEmpty()) {
                        stmt.execute(comando.trim());
                    }
                }
            }

            System.out.println("✅ banco.sql executado com sucesso!");

        } catch (Exception e) {
            throw new RuntimeException("Erro ao executar script", e);
        }
    }

    // ============================================================
    // ➕ ADICIONAR MÉDICO
    // ============================================================
    public int adicionarMedico(Medico medico) {
        String sql = "INSERT INTO medico (nome, crm) VALUES (?, ?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, medico.getNome());
            stmt.setString(2, medico.getCrm());

            int affected = stmt.executeUpdate();
            if (affected == 0) return -1;

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("❌ Erro ao adicionar médico: " + e.getMessage());
        }

        return -1;
    }

    // ============================================================
    // 📋 LISTAR MÉDICOS
    // ============================================================
    public List<Medico> listarMedicos() {
        List<Medico> medicos = new ArrayList<>();
        String sql = "SELECT id, nome, crm FROM medico";

        try (PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Medico medico = new Medico();
                medico.setId(rs.getInt("id"));
                medico.setNome(rs.getString("nome"));
                medico.setCrm(rs.getString("crm"));
                medicos.add(medico);
            }

        } catch (SQLException e) {
            System.out.println("❌ Erro ao listar médicos: " + e.getMessage());
        }

        return medicos;
    }

    // ============================================================
    // ➕ ADICIONAR PACIENTE
    // ============================================================
    public boolean adicionarPaciente(Paciente paciente) {
        String sql = "INSERT INTO paciente (nome, cpf) VALUES (?, ?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, paciente.getNome());
            stmt.setString(2, paciente.getCpf());
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("❌ Erro ao adicionar paciente: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // 🔍 BUSCAR MÉDICO POR CRM
    // ============================================================
    public Medico pesquisarMedicoPorCrm(String crm) {
        String sql = "SELECT id, nome, crm FROM medico WHERE crm = ?";
        Medico medico = null;

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, crm);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    medico = new Medico();
                    medico.setId(rs.getInt("id"));
                    medico.setNome(rs.getString("nome"));
                    medico.setCrm(rs.getString("crm"));
                }
            }

        } catch (SQLException e) {
            System.out.println("❌ Erro ao pesquisar médico: " + e.getMessage());
        }

        return medico;
    }

    // ============================================================
    // 🔍 BUSCAR PACIENTE POR CPF
    // ============================================================
    public Paciente pesquisarPacientePorCpf(String cpf) {
        String sql = "SELECT id, nome, cpf FROM paciente WHERE cpf = ?";
        Paciente paciente = null;

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, cpf);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    paciente = new Paciente();
                    paciente.setId(rs.getInt("id"));
                    paciente.setNome(rs.getString("nome"));
                    paciente.setCpf(rs.getString("cpf"));
                }
            }

        } catch (SQLException e) {
            System.out.println("❌ Erro ao pesquisar paciente: " + e.getMessage());
        }

        return paciente;
    }

    // ============================================================
    // ➕ ADICIONAR ATENDIMENTO
    // ============================================================
    public boolean adicionarAtendimento(String crm, String cpf, Date data) {

        Medico medico = pesquisarMedicoPorCrm(crm);
        Paciente paciente = pesquisarPacientePorCpf(cpf);

        if (medico == null || paciente == null) {
            System.out.println("❌ Médico ou paciente não encontrados.");
            return false;
        }

        String sql = "INSERT INTO atendimento (paciente_id, medico_id, data_atendimento) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, paciente.getId());
            stmt.setInt(2, medico.getId());
            stmt.setDate(3, data);

            stmt.executeUpdate();
            System.out.println("✅ Atendimento registrado com sucesso!");
            return true;

        } catch (SQLException e) {
            System.out.println("❌ Erro ao adicionar atendimento: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // 📋 LISTAR ATENDIMENTOS
    // ============================================================
    public List<Atendimento> listarAtendimentos() {

        String sql = "SELECT id, medico_id, paciente_id, data_atendimento FROM atendimento";
        List<Atendimento> lista = new ArrayList<>();

        try (PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Atendimento a = new Atendimento();
                a.setId(rs.getInt("id"));
                a.setMedico_id(rs.getInt("medico_id"));
                a.setPaciente_id(rs.getInt("paciente_id"));
                a.setData(rs.getString("data_atendimento"));
                lista.add(a);
            }

        } catch (SQLException e) {
            System.out.println("❌ Erro ao listar atendimentos: " + e.getMessage());
        }

        return lista;
    }
}
