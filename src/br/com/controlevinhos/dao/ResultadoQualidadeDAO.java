
package br.com.controlevinhos.dao;

import br.com.controlevinhos.conexao.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Scanner;

public class ResultadoQualidadeDAO {

    public void executarConsulta(String titulo, String sql) {

        try (
            Connection conexao = Conexao.conectar();
            PreparedStatement comando = conexao.prepareStatement(sql);
            ResultSet resultado = comando.executeQuery()
        ) {

            System.out.println("\n====================================");
            System.out.println(titulo);
            System.out.println("====================================");

            ResultSetMetaData colunas = resultado.getMetaData();
            int totalColunas = colunas.getColumnCount();
            boolean encontrou = false;

            while (resultado.next()) {
                encontrou = true;

                for (int i = 1; i <= totalColunas; i++) {
                    System.out.print(
                        colunas.getColumnLabel(i) + ": " +
                        resultado.getObject(i) + " | "
                    );
                }

                System.out.println();
            }

            if (!encontrou) {
                System.out.println("Nenhum resultado encontrado.");
            }

        } catch (SQLException e) {
            System.out.println("Erro ao executar consulta:");
            e.printStackTrace();
        }
    }

    public void executarMenu(Scanner scanner) {

        int opcao;

        do {
            System.out.println("\n==========================================");
            System.out.println("       ANALISES DE QUALIDADE DOS VINHOS");
            System.out.println("==========================================");
            System.out.println("1 - Distribuicao das notas de qualidade");
            System.out.println("2 - Media geral de qualidade");
            System.out.println("3 - Estatisticas do teor alcoolico");
            System.out.println("4 - Estatisticas da acidez fixa");
            System.out.println("5 - Alcool medio por qualidade");
            System.out.println("6 - Acidez volatil por qualidade");
            System.out.println("7 - Medias das caracteristicas quimicas");
            System.out.println("8 - Qualidade media por faixa de alcool");
            System.out.println("9 - Relatorio geral do sistema");
            System.out.println("0 - Voltar ao menu principal");
            System.out.println("==========================================");

            opcao = lerOpcao(scanner);

            switch (opcao) {

                case 1:
                    executarConsulta(
                        "DISTRIBUICAO DAS NOTAS DE QUALIDADE",
                        """
                        SELECT
                            quality AS qualidade,
                            COUNT(*) AS quantidade
                        FROM resultados_qualidade
                        GROUP BY quality
                        ORDER BY quality
                        """
                    );
                    break;

                case 2:
                    executarConsulta(
                        "MEDIA GERAL DE QUALIDADE",
                        """
                        SELECT
                            ROUND(AVG(quality), 2) AS media_qualidade
                        FROM resultados_qualidade
                        """
                    );
                    break;

                case 3:
                    executarConsulta(
                        "ESTATISTICAS DO TEOR ALCOOLICO",
                        """
                        SELECT
                            ROUND(AVG(alcohol), 2) AS media_alcool,
                            ROUND(MAX(alcohol), 2) AS maior_alcool,
                            ROUND(MIN(alcohol), 2) AS menor_alcool
                        FROM analises_laboratoriais
                        """
                    );
                    break;

                case 4:
                    executarConsulta(
                        "ESTATISTICAS DA ACIDEZ FIXA",
                        """
                        SELECT
                            ROUND(AVG(fixed_acidity), 2) AS media_acidez,
                            ROUND(MAX(fixed_acidity), 2) AS maior_acidez,
                            ROUND(MIN(fixed_acidity), 2) AS menor_acidez
                        FROM analises_laboratoriais
                        """
                    );
                    break;

                case 5:
                    executarConsulta(
                        "ALCOOL MEDIO POR QUALIDADE",
                        """
                        SELECT
                            rq.quality AS qualidade,
                            ROUND(AVG(al.alcohol), 2) AS media_alcool
                        FROM resultados_qualidade rq
                        JOIN analises_laboratoriais al
                            ON rq.amostra_id = al.amostra_id
                        GROUP BY rq.quality
                        ORDER BY rq.quality
                        """
                    );
                    break;

                case 6:
                    executarConsulta(
                        "ACIDEZ VOLATIL POR QUALIDADE",
                        """
                        SELECT
                            rq.quality AS qualidade,
                            ROUND(AVG(al.volatile_acidity), 3)
                                AS media_acidez_volatil
                        FROM resultados_qualidade rq
                        JOIN analises_laboratoriais al
                            ON rq.amostra_id = al.amostra_id
                        GROUP BY rq.quality
                        ORDER BY rq.quality
                        """
                    );
                    break;

                case 7:
                    executarConsulta(
                        "MEDIAS DAS CARACTERISTICAS QUIMICAS",
                        """
                        SELECT
                            ROUND(AVG(volatile_acidity), 3)
                                AS acidez_volatil,
                            ROUND(AVG(citric_acid), 3)
                                AS acido_citrico,
                            ROUND(AVG(residual_sugar), 3)
                                AS acucar_residual
                        FROM analises_laboratoriais
                        """
                    );
                    break;

                case 8:
                    executarConsulta(
                        "QUALIDADE MEDIA POR FAIXA DE ALCOOL",
                        """
                        SELECT
                            CASE
                                WHEN al.alcohol < 10 THEN 'Baixo'
                                WHEN al.alcohol < 12 THEN 'Medio'
                                ELSE 'Alto'
                            END AS faixa_alcool,
                            COUNT(*) AS quantidade,
                            ROUND(AVG(rq.quality), 2)
                                AS media_qualidade
                        FROM analises_laboratoriais al
                        JOIN resultados_qualidade rq
                            ON al.amostra_id = rq.amostra_id
                        GROUP BY faixa_alcool
                        ORDER BY media_qualidade DESC
                        """
                    );
                    break;

                case 9:
                    executarConsulta(
                        "RELATORIO GERAL DO SISTEMA",
                        """
                        SELECT
                            COUNT(a.id) AS total_amostras,
                            ROUND(AVG(rq.quality), 2)
                                AS media_qualidade,
                            ROUND(AVG(al.alcohol), 2)
                                AS media_alcool,
                            MAX(rq.quality) AS maior_qualidade,
                            MIN(rq.quality) AS menor_qualidade,
                            ROUND(MAX(al.alcohol), 2)
                                AS maior_teor_alcoolico,
                            ROUND(MIN(al.alcohol), 2)
                                AS menor_teor_alcoolico
                        FROM amostras a
                        JOIN analises_laboratoriais al
                            ON a.id = al.amostra_id
                        JOIN resultados_qualidade rq
                            ON a.id = rq.amostra_id
                        """
                    );
                    break;

                case 0:
                    System.out.println("Voltando ao menu principal...");
                    break;

                default:
                    System.out.println("Opcao invalida!");
            }

        } while (opcao != 0);
    }

    private int lerOpcao(Scanner scanner) {

        while (true) {
            try {
                System.out.print("Escolha uma opcao: ");
                return Integer.parseInt(scanner.nextLine().trim());

            } catch (NumberFormatException e) {
                System.out.println("Digite uma opcao numerica valida.");
            }
        }
    }
}
