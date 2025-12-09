package org.vidanova;

import org.vidanova.controller.Banco;
import org.vidanova.model.Endereco;
import org.vidanova.model.Paciente;
import org.vidanova.model.Telefone;

import java.sql.Connection;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {

        Banco banco = new Banco();
        Connection conexao = banco.conectar();

        //objeto paciente
        Paciente paciente = new Paciente("Rafael Ferreira", "131");




        //objeto endereco desse paciente
        Endereco endereco = new Endereco("Franco da Rocha", "Vila virginia", 25  );



        //arraylist de telefones
        Telefone telefone1 = new Telefone("16994567865");
        Telefone telefone2 = new Telefone("13456876544");
        Telefone telefone3 = new Telefone("14765343433");


        ArrayList<Telefone> telefones = new  ArrayList<>();

        banco.adicionar(paciente, endereco, telefones, conexao);



        banco.desconectar();
    }
}
