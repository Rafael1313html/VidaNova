package org.vidanova;

import org.vidanova.controller.Banco;

public class Main {

    public static void main(String[] args) {

        Banco banco = new Banco();

        banco.executarScript();

        banco.desconectar(); // agora vai funcionar
    }
}