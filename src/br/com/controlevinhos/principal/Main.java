
package br.com.controlevinhos.principal;

import br.com.controlevinhos.bo.AmostraBO;
import br.com.controlevinhos.model.AmostraDTO;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final AmostraBO bo = new AmostraBO();

    public static void main(String[] args) {

        int opcao;

        do {
            System.out.println("\n==================================");
            System.out.println("   CONTROLE DE QUALIDADE DE VINHOS");
            System.out.println("==================================");
            System.out.println("1 - Cadastrar amostra");
            System.out.println("2 - Consultar amostra por ID");
            System.out.println("3 - Listar todas as amostras");
            System.out.println("4 - Atualizar amostra");
            System.out.println("5 - Excluir amostra");
            System.out.println("0 - Sair");
            System.out.println("==================================");

            opcao = lerInteiro("Escolha uma opção: ");

            try {
                switch (opcao) {
                    case 1:
                        cadastrar();
                        break;
                    case 2:
                        consultar();
                        break;
                    case 3:
                        listar();
                        break;
                    case 4:
                        atualizar();
                        break;
                    case 5:
                        excluir();
                        break;
                    case 0:
                        System.out.println("Sistema encerrado!");
                        break;
                    default:
                        System.out.println("Opção inválida!");
                }
            } catch (SQLException e) {
                System.out.println("Erro no banco de dados: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Dados inválidos: " + e.getMessage());
            }

        } while (opcao != 0);

        scanner.close();
    }

    private static void cadastrar() throws SQLException {
        System.out.println("\n--- CADASTRAR AMOSTRA ---");

        AmostraDTO amostra = lerDadosAmostra();
        bo.cadastrar(amostra);

        System.out.println("Amostra cadastrada com sucesso!");
    }

    private static void consultar() throws SQLException {
        System.out.println("\n--- CONSULTAR AMOSTRA ---");

        int id = lerInteiro("Informe o ID da amostra: ");
        AmostraDTO amostra = bo.consultarPorId(id);

        if (amostra == null) {
            System.out.println("Amostra não encontrada.");
        } else {
            exibirAmostra(amostra);
        }
    }

    private static void listar() throws SQLException {
        System.out.println("\n--- LISTA DE AMOSTRAS ---");

        List<AmostraDTO> amostras = bo.listarTodos();

        if (amostras.isEmpty()) {
            System.out.println("Nenhuma amostra cadastrada.");
            return;
        }

        for (AmostraDTO amostra : amostras) {
            exibirAmostra(amostra);
        }

        System.out.println("\nTotal de amostras: " + amostras.size());
    }

    private static void atualizar() throws SQLException {
        System.out.println("\n--- ATUALIZAR AMOSTRA ---");

        int id = lerInteiro("Informe o ID da amostra: ");
        AmostraDTO amostra = bo.consultarPorId(id);

        if (amostra == null) {
            System.out.println("Amostra não encontrada.");
            return;
        }

        System.out.println("Informe os novos dados:");
        AmostraDTO novosDados = lerDadosAmostra();

        novosDados.setId(id);
        novosDados.setIdOriginal(amostra.getIdOriginal());

        if (bo.atualizar(novosDados)) {
            System.out.println("Amostra atualizada com sucesso!");
        } else {
            System.out.println("Não foi possível atualizar a amostra.");
        }
    }

    private static void excluir() throws SQLException {
        System.out.println("\n--- EXCLUIR AMOSTRA ---");

        int id = lerInteiro("Informe o ID da amostra: ");
        AmostraDTO amostra = bo.consultarPorId(id);

        if (amostra == null) {
            System.out.println("Amostra não encontrada.");
            return;
        }

        exibirAmostra(amostra);

        System.out.print("\nConfirma a exclusão? (S/N): ");
        String confirmacao = scanner.nextLine().trim();

        if (confirmacao.equalsIgnoreCase("S")) {
            if (bo.excluir(id)) {
                System.out.println("Amostra excluída com sucesso!");
            } else {
                System.out.println("Não foi possível excluir a amostra.");
            }
        } else {
            System.out.println("Exclusão cancelada.");
        }
    }

    private static AmostraDTO lerDadosAmostra() {

        AmostraDTO amostra = new AmostraDTO();

        amostra.setAcidezFixa(lerDouble("Acidez fixa: "));
        amostra.setAcidezVolatil(lerDouble("Acidez volátil: "));
        amostra.setAcidoCitrico(lerDouble("Ácido cítrico: "));
        amostra.setAcucarResidual(lerDouble("Açúcar residual: "));
        amostra.setCloretos(lerDouble("Cloretos: "));
        amostra.setDioxidoEnxofreLivre(lerDouble("Dióxido de enxofre livre: "));
        amostra.setDioxidoEnxofreTotal(lerDouble("Dióxido de enxofre total: "));
        amostra.setDensidade(lerDouble("Densidade: "));
        amostra.setPh(lerDouble("pH: "));
        amostra.setSulfatos(lerDouble("Sulfatos: "));
        amostra.setAlcool(lerDouble("Álcool: "));
        amostra.setQualidade(lerInteiro("Qualidade (0 a 10): "));

        return amostra;
    }

    private static void exibirAmostra(AmostraDTO a) {

        System.out.println("\n----------------------------------");
        System.out.println("ID: " + a.getId());
        System.out.println("ID original: " + a.getIdOriginal());
        System.out.println("Acidez fixa: " + a.getAcidezFixa());
        System.out.println("Acidez volátil: " + a.getAcidezVolatil());
        System.out.println("Ácido cítrico: " + a.getAcidoCitrico());
        System.out.println("Açúcar residual: " + a.getAcucarResidual());
        System.out.println("Cloretos: " + a.getCloretos());
        System.out.println("Dióxido de enxofre livre: " + a.getDioxidoEnxofreLivre());
        System.out.println("Dióxido de enxofre total: " + a.getDioxidoEnxofreTotal());
        System.out.println("Densidade: " + a.getDensidade());
        System.out.println("pH: " + a.getPh());
        System.out.println("Sulfatos: " + a.getSulfatos());
        System.out.println("Álcool: " + a.getAlcool());
        System.out.println("Qualidade: " + a.getQualidade());
        System.out.println("----------------------------------");
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private static double lerDouble(String mensagem) {
        while (true) {
            try {
                System.out.print(mensagem);
                String valor = scanner.nextLine().trim().replace(",", ".");
                return Double.parseDouble(valor);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }
}
