package org.vidanova.model;

public class Medico {
    private int id;       // ID gerado no banco
    private String nome;  // Nome do médico
    private String crm;   // Código de registro (CRM)

    // 🔹 Construtor padrão
    public Medico() {}

    // 🔹 Construtor completo
    public Medico(int id, String nome, String crm) {
        this.id = id;
        this.nome = nome;
        this.crm = crm;
    }

    // 🔹 Construtor sem ID (para novos cadastros)
    public Medico(String nome, String crm) {
        this.nome = nome;
        this.crm = crm;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCrm() {
        return crm;
    }

    public void setCrm(String crm) {
        this.crm = crm;
    }

    @Override
    public String toString() {
        return "Medico{" +
                "crm='" + crm + '\'' +
                ", id=" + id +
                ", nome='" + nome + '\'' +
                '}';
    }
}
