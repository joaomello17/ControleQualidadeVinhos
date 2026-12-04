

package br.com.controlevinhos.dao;

import br.com.controlevinhos.conexao.Conexao;
import br.com.controlevinhos.model.AmostraDTO;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AmostraDAO {

    private static final String CONSULTA_BASE = """
        SELECT
            a.id,
            a.id_original,
            al.fixed_acidity,
            al.volatile_acidity,
            al.citric_acid,
            al.residual_sugar,
            al.chlorides,
            al.free_sulfur_dioxide,
            al.total_sulfur_dioxide,
            al.density,
            al.ph,
            al.sulphates,
            al.alcohol,
            rq.quality
        FROM amostras a
        INNER JOIN analises_laboratoriais al
            ON a.id = al.amostra_id
        INNER JOIN resultados_qualidade rq
            ON a.id = rq.amostra_id
        """;

    // IMPORTAÇÃO DO CSV
    public void importarCSV() {

        String caminho =
            "C:\\Users\\Multilaser\\Downloads\\WineQT.csv";

        String sql = """
            INSERT INTO wineqt_import (
                `Id`, `fixed acidity`, `volatile acidity`,
                `citric acid`, `residual sugar`, `chlorides`,
                `free sulfur dioxide`, `total sulfur dioxide`,
                `density`, `pH`, `sulphates`, `alcohol`, `quality`
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        int total = 0;

        try (
            BufferedReader leitor =
                new BufferedReader(new FileReader(caminho));
            Connection conexao = Conexao.conectar();
            PreparedStatement comando =
                conexao.prepareStatement(sql)
        ) {

            leitor.readLine();

            String linha;

            while ((linha = leitor.readLine()) != null) {

                String[] dados = linha.split(",", -1);

                if (dados.length != 13) {
                    throw new IllegalArgumentException(
                        "Quantidade incorreta de colunas: " + linha
                    );
                }

                comando.setInt(1, Integer.parseInt(dados[12]));

                for (int i = 0; i <= 10; i++) {
                    comando.setDouble(
                        i + 2,
                        Double.parseDouble(dados[i])
                    );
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

    // CADASTRAR NOVA AMOSTRA
    public boolean cadastrar(AmostraDTO amostra) throws SQLException {

        String sqlId = """
            SELECT COALESCE(MIN(id_original), 0) - 1
            FROM amostras
            """;

        String sqlAmostra =
            "INSERT INTO amostras (id_original) VALUES (?)";

        String sqlAnalise = """
            INSERT INTO analises_laboratoriais (
                amostra_id, fixed_acidity, volatile_acidity,
                citric_acid, residual_sugar, chlorides,
                free_sulfur_dioxide, total_sulfur_dioxide,
                density, ph, sulphates, alcohol
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        String sqlQualidade = """
            INSERT INTO resultados_qualidade (amostra_id, quality)
            VALUES (?, ?)
            """;

        try (Connection conexao = Conexao.conectar()) {

            conexao.setAutoCommit(false);

            try {

                int idOriginal;

                try (PreparedStatement consulta =
                         conexao.prepareStatement(sqlId);
                     ResultSet resultado = consulta.executeQuery()) {

                    resultado.next();
                    idOriginal = resultado.getInt(1);
                }

                int idAmostra;

                try (PreparedStatement comando =
                         conexao.prepareStatement(
                             sqlAmostra,
                             Statement.RETURN_GENERATED_KEYS
                         )) {

                    comando.setInt(1, idOriginal);
                    comando.executeUpdate();

                    try (ResultSet chaves =
                             comando.getGeneratedKeys()) {

                        if (!chaves.next()) {
                            throw new SQLException(
                                "Não foi possível gerar o ID da amostra."
                            );
                        }

                        idAmostra = chaves.getInt(1);
                    }
                }

                try (PreparedStatement comando =
                         conexao.prepareStatement(sqlAnalise)) {

                    comando.setInt(1, idAmostra);
                    preencherAnalise(comando, amostra, 2);
                    comando.executeUpdate();
                }

                try (PreparedStatement comando =
                         conexao.prepareStatement(sqlQualidade)) {

                    comando.setInt(1, idAmostra);
                    comando.setInt(2, amostra.getQualidade());
                    comando.executeUpdate();
                }

                conexao.commit();
                return true;

            } catch (SQLException e) {

                conexao.rollback();
                throw e;

            } finally {

                conexao.setAutoCommit(true);
            }
        }
    }

    // CONSULTAR UMA AMOSTRA PELO ID
    public AmostraDTO consultarPorId(int id) throws SQLException {

        String sql = CONSULTA_BASE + " WHERE a.id = ?";

        try (
            Connection conexao = Conexao.conectar();
            PreparedStatement comando =
                conexao.prepareStatement(sql)
        ) {

            comando.setInt(1, id);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return mapearAmostra(resultado);
                }

                return null;
            }
        }
    }

    // LISTAR TODAS AS AMOSTRAS
    public List<AmostraDTO> listarTodos() throws SQLException {

        String sql = CONSULTA_BASE + " ORDER BY a.id";

        List<AmostraDTO> amostras = new ArrayList<>();

        try (
            Connection conexao = Conexao.conectar();
            PreparedStatement comando =
                conexao.prepareStatement(sql);
            ResultSet resultado = comando.executeQuery()
        ) {

            while (resultado.next()) {
                amostras.add(mapearAmostra(resultado));
            }
        }

        return amostras;
    }

    // ATUALIZAR UMA AMOSTRA
    public boolean atualizar(AmostraDTO amostra) throws SQLException {

        String sqlVerificar =
            "SELECT id FROM amostras WHERE id = ?";

        String sqlAnalise = """
            UPDATE analises_laboratoriais SET
                fixed_acidity = ?,
                volatile_acidity = ?,
                citric_acid = ?,
                residual_sugar = ?,
                chlorides = ?,
                free_sulfur_dioxide = ?,
                total_sulfur_dioxide = ?,
                density = ?,
                ph = ?,
                sulphates = ?,
                alcohol = ?
            WHERE amostra_id = ?
            """;

        String sqlQualidade = """
            UPDATE resultados_qualidade
            SET quality = ?
            WHERE amostra_id = ?
            """;

        try (Connection conexao = Conexao.conectar()) {

            conexao.setAutoCommit(false);

            try {

                try (PreparedStatement consulta =
                         conexao.prepareStatement(sqlVerificar)) {

                    consulta.setInt(1, amostra.getId());

                    try (ResultSet resultado =
                             consulta.executeQuery()) {

                        if (!resultado.next()) {
                            conexao.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement comando =
                         conexao.prepareStatement(sqlAnalise)) {

                    preencherAnalise(comando, amostra, 1);
                    comando.setInt(12, amostra.getId());
                    comando.executeUpdate();
                }

                try (PreparedStatement comando =
                         conexao.prepareStatement(sqlQualidade)) {

                    comando.setInt(1, amostra.getQualidade());
                    comando.setInt(2, amostra.getId());
                    comando.executeUpdate();
                }

                conexao.commit();
                return true;

            } catch (SQLException e) {

                conexao.rollback();
                throw e;

            } finally {

                conexao.setAutoCommit(true);
            }
        }
    }

    // EXCLUIR UMA AMOSTRA
    public boolean excluir(int id) throws SQLException {

        String sqlQualidade =
            "DELETE FROM resultados_qualidade WHERE amostra_id = ?";

        String sqlAnalise =
            "DELETE FROM analises_laboratoriais WHERE amostra_id = ?";

        String sqlAmostra =
            "DELETE FROM amostras WHERE id = ?";

        try (Connection conexao = Conexao.conectar()) {

            conexao.setAutoCommit(false);

            try {

                try (PreparedStatement comando =
                         conexao.prepareStatement(sqlQualidade)) {

                    comando.setInt(1, id);
                    comando.executeUpdate();
                }

                try (PreparedStatement comando =
                         conexao.prepareStatement(sqlAnalise)) {

                    comando.setInt(1, id);
                    comando.executeUpdate();
                }

                int linhasAfetadas;

                try (PreparedStatement comando =
                         conexao.prepareStatement(sqlAmostra)) {

                    comando.setInt(1, id);
                    linhasAfetadas = comando.executeUpdate();
                }

                conexao.commit();
                return linhasAfetadas > 0;

            } catch (SQLException e) {

                conexao.rollback();
                throw e;

            } finally {

                conexao.setAutoCommit(true);
            }
        }
    }

    // PREENCHER OS CAMPOS DA ANÁLISE
    private void preencherAnalise(
        PreparedStatement comando,
        AmostraDTO amostra,
        int inicio
    ) throws SQLException {

        comando.setDouble(inicio, amostra.getAcidezFixa());
        comando.setDouble(inicio + 1, amostra.getAcidezVolatil());
        comando.setDouble(inicio + 2, amostra.getAcidoCitrico());
        comando.setDouble(inicio + 3, amostra.getAcucarResidual());
        comando.setDouble(inicio + 4, amostra.getCloretos());
        comando.setDouble(inicio + 5, amostra.getDioxidoEnxofreLivre());
        comando.setDouble(inicio + 6, amostra.getDioxidoEnxofreTotal());
        comando.setDouble(inicio + 7, amostra.getDensidade());
        comando.setDouble(inicio + 8, amostra.getPh());
        comando.setDouble(inicio + 9, amostra.getSulfatos());
        comando.setDouble(inicio + 10, amostra.getAlcool());
    }

    // CONVERTER RESULTADO DO BANCO EM DTO
    private AmostraDTO mapearAmostra(ResultSet resultado)
        throws SQLException {

        AmostraDTO amostra = new AmostraDTO();

        amostra.setId(resultado.getInt("id"));
        amostra.setIdOriginal(resultado.getInt("id_original"));

        amostra.setAcidezFixa(resultado.getDouble("fixed_acidity"));
        amostra.setAcidezVolatil(resultado.getDouble("volatile_acidity"));
        amostra.setAcidoCitrico(resultado.getDouble("citric_acid"));
        amostra.setAcucarResidual(resultado.getDouble("residual_sugar"));
        amostra.setCloretos(resultado.getDouble("chlorides"));
        amostra.setDioxidoEnxofreLivre(
            resultado.getDouble("free_sulfur_dioxide")
        );
        amostra.setDioxidoEnxofreTotal(
            resultado.getDouble("total_sulfur_dioxide")
        );
        amostra.setDensidade(resultado.getDouble("density"));
        amostra.setPh(resultado.getDouble("ph"));
        amostra.setSulfatos(resultado.getDouble("sulphates"));
        amostra.setAlcool(resultado.getDouble("alcohol"));
        amostra.setQualidade(resultado.getInt("quality"));

        return amostra;
    }
}

