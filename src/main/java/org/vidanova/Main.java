package org.vidanova;

import org.vidanova.controller.Banco;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {

        Banco banco = new Banco();
        Connection conexao = banco.conectar();

        // Verificar se a conexão foi estabelecida
        if (conexao == null) {
            System.out.println("❌ Falha ao conectar ao banco de dados!");
            return;
        }

        // Executar script de inicialização
        banco.executarScript(conexao);

        // Desconectar (sem parâmetros)
        banco.desconectar( );
    }
}