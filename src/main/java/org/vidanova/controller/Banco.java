package org.vidanova.controller;

import org.vidanova.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Banco {

    private Connection conexao;

    // Ao criar o Banco(), já tenta conectar
    public Banco() {
        conectar();
    }

    // ============================================================
    // 🔌 CONECTAR AO BANCO (RETORNA Connection)
    // ============================================================
    public Connection conectar() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            String url = "jdbc:mysql://localhost:3306/vidanova?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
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

    // ============================================================
    // 🔌 DESCONECTAR
    // ============================================================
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
                if (rs.next()) {
                    return rs.getInt(1);
                }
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
    // ➕ ADICIONAR PACIENTE
    // ============================================================
    public boolean adicionar(Paciente paciente) {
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
    // ➕ ADICIONAR ENDEREÇO
    // ============================================================
    public boolean adicionar(Endereco endereco) {
        String sql = "INSERT INTO endereco (rua, bairro, numero) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, endereco.getRua());
            stmt.setString(2, endereco.getBairro());
            stmt.setInt(3, endereco.getNumero());
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("❌ Erro ao adicionar endereço: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // ➕ ADICIONAR TELEFONE
    // ============================================================
    public boolean adicionar(Telefone telefone) {
        String sql = "INSERT INTO telefone (numero) VALUES (?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, telefone.getNumero());
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("❌ Erro ao adicionar telefone: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // ➕ ADICIONAR ATENDIMENTO
    // ============================================================
    public boolean adicionar(Atendimento atendimento) {
        String sql = "INSERT INTO atendimento (medico_id, paciente_id, data) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, atendimento.getMedico_id());
            stmt.setInt(2, atendimento.getPaciente_id());
            stmt.setString(3, atendimento.getData());
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("❌ Erro ao adicionar atendimento: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // 🔍 BUSCAR TODOS OS MÉDICOS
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

        } catch (SQLException e) {
            System.out.println("❌ Erro ao buscar os médicos: " + e.getMessage());
        }

        return medicos;
    }

    // ============================================================
    // 🗑 DELETAR MÉDICO POR ID
    // ============================================================
    public boolean deletarMedico(int id) {

        if (id <= 0) {
            System.out.println("⚠️ ID inválido. Não é possível deletar.");
            return false;
        }

        String sql = "DELETE FROM medico WHERE id = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int linhas = stmt.executeUpdate();

            if (linhas > 0) {
                System.out.println("🗑️ Médico deletado com sucesso!");
                return true;
            } else {
                System.out.println("⚠️ Nenhum médico encontrado com esse ID.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("❌ Erro ao deletar médico: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // 🔍 BUSCAR MÉDICO POR CRM
    // ============================================================
    public Medico pesquisarMedico(String crm) {
        String sql = "SELECT id, nome, crm FROM medico WHERE crm = ?";
        Medico medico = null;

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, crm); // corrigido
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                medico = new Medico();
                medico.setId(rs.getInt("id"));
                medico.setNome(rs.getString("nome"));
                medico.setCrm(rs.getString("crm"));
            }

        } catch (SQLException e) {
            System.out.println("❌ Erro ao pesquisar médico pelo CRM: " + e.getMessage());
        }

        return medico;
    }

    public  void  adicionar(Paciente paciente, Endereco endereco, ArrayList<Telefone> telefones,Connection conexao){
        String sql=  "insert into paciente(nome, cpf) values(?,?)";


         try {
             // parte 1 - Cadastramento do Paciente

             PreparedStatement stmtPaciente = conexao.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
             stmtPaciente.setString(1, paciente.getNome());
             stmtPaciente.setString(2, paciente.getCpf());

             stmtPaciente.executeUpdate();

             ResultSet rsPaciente = stmtPaciente.getGeneratedKeys();
             int pacienteid = 0;

             if (rsPaciente.next()) {
                 pacienteid = rsPaciente.getInt(1);
             }

             rsPaciente.close();
             stmtPaciente.close();

             // Parte 2 - Cadastramento o Endereco usando a Chave Estrangeira de paciente

             String sqlEndereco = "insert into endereco(paciente_id, numero, bairro, rua) values(?,?,?,?)";

             PreparedStatement stmtEndereco = conexao.prepareStatement(sqlEndereco);
             stmtEndereco.setInt(1, pacienteid);
             stmtEndereco.setInt(2, endereco.getNumero());
             stmtEndereco.setString(3, endereco.getBairro());
             stmtEndereco.setString(4, endereco.getRua());

             stmtEndereco.executeUpdate();
             stmtEndereco.close();


             // Parte 3 CAdastrando os Telefones de Contato usando a chave Estrangeira de Paciente

             String sqlTelefone = "insert into Telefone(paciente_id, numero) values(?,?)";

             for (int i = 0; i < telefones.size(); i++) {
                 Telefone telefone = telefones.get(i);

             PreparedStatement stmtTelefone = conexao.prepareStatement(sqlTelefone);
             stmtTelefone.setInt(1, pacienteid);
             stmtTelefone.setString(2, telefone.getNumero());

             stmtTelefone.executeUpdate();
             stmtTelefone.close();
         }

             System.out.println("Paciente foi cadastrado com sucesso!");

    } catch (SQLException e){
            System.out.print("Nâo foi possivel inserir o paciente no banco de dados! - "+e.getMessage());
            e.printStackTrace();
        }

    //public void adicionar(Endereco endereco, Connection conexao){


    }

    //public void  adicionar(Telefone telefone, Connection conexao){

    //}

    //public void  adicionar(Atendimento atendimento, Connection conexao){


    //}


}
