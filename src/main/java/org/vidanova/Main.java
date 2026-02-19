package org.vidanova;

import org.vidanova.controller.Banco;

public class Main {

    public static void main(String[] args) {

        // Cria objeto Banco (já conecta automaticamente)
        Banco banco = new Banco();

        try {

            System.out.println("🔄 Executando backup...");

            // Executa o arquivo que está em src/main/resources
            banco.executarScript("backup.sql");

            System.out.println("✅ Processo concluído com sucesso!");

        } catch (Exception e) {

            System.out.println("❌ Erro durante execução: " + e.getMessage());
            e.printStackTrace();

        } finally {

            // Fecha conexão
            banco.desconectar();
        }
    }
}
