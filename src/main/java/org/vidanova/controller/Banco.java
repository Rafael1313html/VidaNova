package org.vidanova.controller;

import org.vidanova.model.Medico;
import org.vidanova.model.Paciente;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe responsável por:
 * - Conectar ao banco de dados
 * - Executar operações CRUD
 * - Executar scripts SQL
 *
 * Atua como um DAO central (Data Access Object).
 */
public class Banco {

    // ============================================================
    // CONFIGURAÇÃO DE CONEXÃO
    // ============================================================

    // URL JDBC contendo:
    // - Protocolo (jdbc:mysql)
    // - Servidor (localhost)
    // - Porta (3306)
    // - Banco selecionado (vidanova)
    // - Configurações adicionais
    private static final String URL =
            "jdbc:mysql://localhost:3306/vidanova?useSSL=false&serverTimezone=UTC";

    // Usuário do banco
    private static final String USUARIO = "root";

    // Senha do banco
    private static final String SENHA = "roop";

    // Objeto de conexão único da classe
    private final Connection conexao;

    // ============================================================
    // CONSTRUTOR
    // ============================================================

    /**
     * Ao criar um objeto Banco,
     * a conexão já é estabelecida automaticamente.
     */
    public Banco() {
        try {
            // Cria conexão com o banco
            this.conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
            System.out.println("✅ Conectado ao banco com sucesso!");
        } catch (SQLException e) {
            // Se falhar, lança exceção em tempo de execução
            throw new RuntimeException("Erro ao conectar ao banco", e);
        }
    }

    // ============================================================
    // ENCERRAR CONEXÃO
    // ============================================================

    /**
     * Fecha a conexão com o banco.
     * Deve ser chamada ao final da aplicação.
     */
    public void desconectar() {
        try {
            if (!conexao.isClosed()) {
                conexao.close();
                System.out.println("🔌 Conexão encerrada.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar conexão: " + e.getMessage());
        }
    }

    // ============================================================
    // MÉDICO - SALVAR
    // ============================================================

    /**
     * Insere um novo médico no banco.
     * Retorna o ID gerado automaticamente.
     */
    public int salvarMedico(Medico medico) {

        String sql = "INSERT INTO medico (nome, crm) VALUES (?, ?)";

        try (PreparedStatement stmt =
                     conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Define os valores nos "?" da query
            stmt.setString(1, medico.getNome());
            stmt.setString(2, medico.getCrm());

            // Executa o INSERT
            stmt.executeUpdate();

            // Recupera o ID gerado automaticamente
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar médico", e);
        }

        return -1; // Caso falhe
    }

    // ============================================================
    // MÉDICO - LISTAR
    // ============================================================

    /**
     * Retorna todos os médicos cadastrados.
     */
    public List<Medico> listarMedicos() {

        List<Medico> lista = new ArrayList<>();

        String sql = "SELECT id, nome, crm FROM medico";

        try (PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            // Percorre cada linha retornada
            while (rs.next()) {

                // Cria objeto e popula com dados do banco
                Medico m = new Medico();
                m.setId(rs.getInt("id"));
                m.setNome(rs.getString("nome"));
                m.setCrm(rs.getString("crm"));

                // Adiciona à lista
                lista.add(m);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar médicos", e);
        }

        return lista;
    }

    // ============================================================
    // PACIENTE - SALVAR
    // ============================================================

    /**
     * Insere um novo paciente.
     */
    public int salvarPaciente(Paciente paciente) {

        String sql = "INSERT INTO paciente (nome, cpf) VALUES (?, ?)";

        try (PreparedStatement stmt =
                     conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, paciente.getNome());
            stmt.setString(2, paciente.getCpf());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar paciente", e);
        }

        return -1;
    }

    // ============================================================
    // ATENDIMENTO - SALVAR
    // ============================================================

    /**
     * Cria um atendimento relacionando médico e paciente.
     */
    public boolean salvarAtendimento(int idMedico, int idPaciente, Date data) {

        String sql = "INSERT INTO atendimento (paciente_id, medico_id, data_atendimento) VALUES (?,?,?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idPaciente);
            stmt.setInt(2, idMedico);
            stmt.setDate(3, data);

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar atendimento", e);
        }
    }

    // ============================================================
    // DELETAR PACIENTE COM TRANSAÇÃO
    // ============================================================

    /**
     * Deleta paciente e seus relacionamentos.
     * Utiliza transação para manter integridade.
     */
    public boolean deletarPaciente(int id) {

        try {
            // Desliga commit automático
            conexao.setAutoCommit(false);

            // Deleta dependências primeiro
            try (PreparedStatement tel =
                         conexao.prepareStatement("DELETE FROM telefone WHERE paciente_id=?");
                 PreparedStatement end =
                         conexao.prepareStatement("DELETE FROM endereco WHERE paciente_id=?");
                 PreparedStatement pac =
                         conexao.prepareStatement("DELETE FROM paciente WHERE id=?")) {

                tel.setInt(1, id);
                tel.executeUpdate();

                end.setInt(1, id);
                end.executeUpdate();

                pac.setInt(1, id);
                boolean deletado = pac.executeUpdate() > 0;

                // Confirma transação
                conexao.commit();

                return deletado;
            }

        } catch (SQLException e) {

            // Se der erro, desfaz tudo
            try {
                conexao.rollback();
            } catch (SQLException ignored) {}

            throw new RuntimeException("Erro ao deletar paciente", e);

        } finally {

            try {
                conexao.setAutoCommit(true);
            } catch (SQLException ignored) {}
        }
    }

    // ============================================================
    // EXECUTAR SCRIPT SQL (resources)
    // ============================================================

    /**
     * Executa um arquivo .sql que esteja dentro
     * de src/main/resources
     */
    public void executarScript(String nomeArquivo) {

        try (InputStream input =
                     getClass().getClassLoader().getResourceAsStream(nomeArquivo)) {

            if (input == null) {
                throw new RuntimeException("Arquivo " + nomeArquivo + " não encontrado!");
            }

            // Converte arquivo para String
            String script = new String(input.readAllBytes(), StandardCharsets.UTF_8);

            // Divide comandos pelo ";"
            String[] comandos = script.split(";");

            try (Statement stmt = conexao.createStatement()) {

                for (String comando : comandos) {

                    comando = comando.trim();

                    if (!comando.isEmpty()) {
                        stmt.execute(comando);
                    }
                }
            }

            System.out.println("✅ " + nomeArquivo + " executado com sucesso!");

        } catch (Exception e) {
            throw new RuntimeException("Erro ao executar script", e);
        }
    }
}
