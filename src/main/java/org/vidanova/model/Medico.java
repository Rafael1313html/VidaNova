package org.vidanova.model;

import java.util.ArrayList;

public class Medico {
    private int id;       // ID gerado no banco
    private String nome;  // Nome do médico
    private String crm;   // Código de registro (CRM)
    private ArrayList<Atendimento> atendimentos;


        // 🔹 Construtor completo
    public Medico(String nome, String crm) {
        this.id = 0;
        this.nome = nome;
        this.crm = crm;
        this.atendimentos = new ArrayList<>();
    }

    // 🔹 Construtor sem ID (para novos cadastros)
    public Medico() {
        this.id = 0;
        this.nome = " ";
        this.crm = " ";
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
