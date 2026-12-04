
package br.com.controlevinhos.dao;

import br.com.controlevinhos.conexao.Conexao;

import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AmostraDAO {

    public void importarCSV() {

        String caminho = "C:\\Users\\Multilaser\\Downloads\\WineQT.csv";

        String sql = "INSERT INTO wineqt_import (" +
                "`Id`, `fixed acidity`, `volatile acidity`, " +
                "`citric acid`, `residual sugar`, `chlorides`, " +
                "`free sulfur dioxide`, `total sulfur dioxide`, " +
                "`density`, `pH`, `sulphates`, `alcohol`, `quality`" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        int total = 0;

        try (
            BufferedReader leitor = new BufferedReader(
                new FileReader("C:\\Users\\Multilaser\\Downloads\\WineQT.csv")
            );
            Connection conexao = Conexao.conectar();
            PreparedStatement comando = conexao.prepareStatement(sql)
        ) {

            // Ignora o cabeçalho do CSV
            leitor.readLine();

            String linha;

            while ((linha = leitor.readLine()) != null) {

                String[] dados = linha.split(",", -1);

                if (dados.length != 13) {
                    throw new IllegalArgumentException(
                        "Linha com quantidade incorreta de colunas: " + linha
                    );
                }

                comando.setInt(1, Integer.parseInt(dados[12]));

                for (int i = 0; i <= 10; i++) {
                    comando.setDouble(i + 2, Double.parseDouble(dados[i]));
                }

                comando.setInt(13, Integer.parseInt(dados[11]));

                comando.addBatch();
                total++;

                if (total % 500 == 0) {
                    comando.executeBatch();
                }
            }

            comando.executeBatch();

            System.out.println("Importação concluída!");
            System.out.println("Registros processados: " + total);

        } catch (Exception e) {
            System.out.println("Erro na importação:");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        AmostraDAO dao = new AmostraDAO();
        dao.importarCSV();
    }
}
