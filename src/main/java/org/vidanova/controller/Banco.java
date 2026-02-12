package org.vidanova.controller;

import org.vidanova.model.Atendimento;
import org.vidanova.model.Medico;
import org.vidanova.model.Paciente;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Banco {

    private Connection conexao;

    // Construtor: ao criar Banco, já conecta
    public Banco() {
        conectar();
    }

    // ============================================================
    // 🔌 CONECTAR AO BANCO
    // ============================================================
    public Connection conectar() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306";
            String usuario = "root";
            String senha = "roop";

            conexao = DriverManager.getConnection(url, usuario, senha);
            System.out.println("✅ Conectado ao banco de dados com sucesso!");
            return conexao;

        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("❌ Erro ao conectar: " + e.getMessage());
            return null;
        }
    }

    public Connection getConexao() {
        return conexao;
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
    // ➕ ADICIONAR MÉDICO
    // ============================================================
    public int adicionar(Medico medico) {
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
    // ✏ ATUALIZAR MÉDICO
    // ============================================================
    public boolean atualizar(Medico medico) {
        if (medico == null || medico.getId() == 0) return false;

        String sql = "UPDATE medico SET nome = ?, crm = ? WHERE id = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, medico.getNome());
            stmt.setString(2, medico.getCrm());
            stmt.setInt(3, medico.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("❌ Erro ao atualizar médico: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // 📋 PESQUISAR TODOS OS MÉDICOS
    // ============================================================
    public List<Medico> pesquisarTodosMedicos(Connection conexao) {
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

            System.out.println("✅ Médicos encontrados com sucesso!");

        } catch (SQLException e) {
            System.out.println("❌ Erro ao buscar os cadastros dos médicos!");
            e.printStackTrace();
        }

        return medicos;
    }

    // ============================================================
    // ➕ ADICIONAR PACIENTE
    // ============================================================
    public boolean adicionar(Paciente paciente, Connection conexao) {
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
    // ➕ ADICIONAR ATENDIMENTO
    // ============================================================
    public boolean adicionarAtendimento(String crm, String cpf,
                                        java.sql.Date dataDeAtendimento, Connection conexao) {

        // busca médico pelo CRM
        Medico medico = pesquisarMedicoPorCrm(crm, conexao);

        // busca paciente pelo CPF
        Paciente paciente = pesquisarPacientePorCpf(cpf, conexao);

        // valida se achou os dois
        if (medico == null || paciente == null) {
            System.out.println("❌ Médico ou paciente não encontrados.");
            return false;
        }

        int idMedico = medico.getId();
        int idPaciente = paciente.getId();

        String sql = "INSERT INTO atendimento (paciente_id, medico_id, data_atendimento) " +
                "VALUES (?,?,?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, idPaciente);
            stmt.setInt(2, idMedico);
            stmt.setDate(3, dataDeAtendimento);

            stmt.executeUpdate();
            System.out.println("O atendimento do médico " + medico.getNome() +
                    " para o paciente " + paciente.getNome() + " foi adicionado com sucesso!");
            return true;

        } catch (SQLException e) {
            System.out.println("❌ Erro ao adicionar atendimento: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // ============================================================
    // 📋 LISTAR TODOS ATENDIMENTOS
    // ============================================================
    public ArrayList<Atendimento> listarTodosAtendimentos(Connection conexao) {
        String sql = "SELECT id, medico_id, paciente_id, data_atendimento FROM atendimento";
        ArrayList<Atendimento> atendimentos = new ArrayList<>();

        try (PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Atendimento a = new Atendimento();
                a.setId(rs.getInt("id"));
                a.setMedico_id(rs.getInt("medico_id"));
                a.setPaciente_id(rs.getInt("paciente_id"));
                a.setData(rs.getString("data_atendimento"));
                atendimentos.add(a);
            }

            System.out.println("✅ Todos os atendimentos foram lidos com sucesso!");
        } catch (SQLException e) {
            System.out.println("❌ Não foi possível pesquisar todos os dados dos atendimentos");
            e.printStackTrace();
        }

        return atendimentos;
    }

    // ============================================================
    // 🔍 BUSCAR MÉDICO POR CRM
    // ============================================================
    public Medico pesquisarMedicoPorCrm(String crm, Connection conexao) {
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
            System.out.println("❌ Erro ao pesquisar médico pelo CRM: " + e.getMessage());
            e.printStackTrace();
        }

        return medico;
    }

    // ============================================================
    // 🔍 BUSCAR PACIENTE POR ID
    // ============================================================
    public Paciente pesquisarPacientePorId(String id) {
        String sql = "SELECT id, nome, cpf FROM paciente WHERE id = ?";
        Paciente paciente = null;

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, Integer.parseInt(id));

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    paciente = new Paciente();
                    paciente.setId(rs.getInt("id"));
                    paciente.setNome(rs.getString("nome"));
                    paciente.setCpf(rs.getString("cpf"));
                }
            }
        } catch (SQLException | NumberFormatException e) {
            System.out.println("❌ Erro ao pesquisar paciente pelo ID: " + e.getMessage());
        }

        return paciente;
    }

    // ============================================================
    // 🔍 BUSCAR PACIENTE POR CPF
    // ============================================================
    public Paciente pesquisarPacientePorCpf(String cpf, Connection conexao) {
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
            System.out.println("❌ Erro ao pesquisar paciente pelo CPF: " + e.getMessage());
            e.printStackTrace();
        }

        return paciente;
    }

    // ============================================================
    // 🗑️ DELETAR PACIENTE
    // ============================================================
    public boolean deletarPaciente(String id) {
        Paciente paciente = pesquisarPacientePorId(id);
        if (paciente == null) {
            System.out.println("❌ Paciente não encontrado");
            return false;
        }

        int pacienteId = paciente.getId();

        // Deletar telefones
        String sqlTelefone = "DELETE FROM telefone WHERE paciente_id = ?";
        try (PreparedStatement stmtTelefone = conexao.prepareStatement(sqlTelefone)) {
            stmtTelefone.setInt(1, pacienteId);
            stmtTelefone.executeUpdate();
        } catch (SQLException e) {
            System.out.println("❌ Não foi possível deletar os telefones do paciente");
            e.printStackTrace();
        }

        // Deletar endereços
        String sqlEndereco = "DELETE FROM endereco WHERE paciente_id = ?";
        try (PreparedStatement stmtEndereco = conexao.prepareStatement(sqlEndereco)) {
            stmtEndereco.setInt(1, pacienteId);
            stmtEndereco.executeUpdate();
        } catch (SQLException e) {
            System.out.println("❌ Não foi possível deletar os endereços do paciente");
            e.printStackTrace();
        }

        // Deletar paciente
        String sqlPaciente = "DELETE FROM paciente WHERE id = ?";
        try (PreparedStatement stmtPaciente = conexao.prepareStatement(sqlPaciente)) {
            stmtPaciente.setInt(1, pacienteId);
            return stmtPaciente.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("❌ Não foi possível deletar o paciente");
            e.printStackTrace();
            return false;
        }
    }

    // ============================================================
    // 🔍 PESQUISAR ATENDIMENTO POR ID
    // ============================================================
    public Atendimento pesquisarAtendimentoPorId(int id, Connection conexao) {
        String sql = "SELECT id, medico_id, paciente_id, data_atendimento " +
                "FROM atendimento WHERE id = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Atendimento a = new Atendimento();
                    a.setId(rs.getInt("id"));
                    a.setMedico_id(rs.getInt("medico_id"));
                    a.setPaciente_id(rs.getInt("paciente_id"));
                    a.setData(rs.getString("data_atendimento"));
                    System.out.println("Atendimento encontrado com sucesso!");
                    return a;
                }
            }

            System.out.println("Atendimento não encontrado para o ID: " + id);
            return null;

        } catch (SQLException e) {
            System.err.println("Erro ao pesquisar atendimento pelo ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // ============================================================
    // 📜 EXECUTAR SCRIPT EXTERNO MYSQL
    // ============================================================
    public void executarScript(Connection conexao) {
        try {
            String script = new String(Files.readAllBytes(Paths.get("banco.sql")));
            System.out.println("O Arquivo foi lido com Sucesso!");

            try (Statement stmt = conexao.createStatement()) {
                String[] comandos = script.split(";");

                for (String comando : comandos) {
                    comando = comando.trim();

                    if (!comando.isEmpty()) {
                        stmt.execute(comando);
                    }
                }

                System.out.println("O script banco.sql foi executado corretamente!");
            } catch (SQLException sqlException) {
                System.out.println("Não foi possível executar o script!");
                sqlException.printStackTrace();
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo!");
            e.printStackTrace();
        }
    }
}