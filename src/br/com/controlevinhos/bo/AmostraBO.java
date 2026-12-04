
package br.com.controlevinhos.bo;

import br.com.controlevinhos.dao.AmostraDAO;
import br.com.controlevinhos.model.AmostraDTO;

import java.sql.SQLException;
import java.util.List;

public class AmostraBO {

    private final AmostraDAO dao;

    public AmostraBO() {
        this.dao = new AmostraDAO();
    }

    // VALIDAR DADOS DA AMOSTRA
    public boolean validarAmostra(AmostraDTO amostra) {

        if (amostra == null) {
            return false;
        }

        if (!Double.isFinite(amostra.getAcidezFixa()) ||
            !Double.isFinite(amostra.getAcidezVolatil()) ||
            !Double.isFinite(amostra.getAcidoCitrico()) ||
            !Double.isFinite(amostra.getAcucarResidual()) ||
            !Double.isFinite(amostra.getCloretos()) ||
            !Double.isFinite(amostra.getDioxidoEnxofreLivre()) ||
            !Double.isFinite(amostra.getDioxidoEnxofreTotal()) ||
            !Double.isFinite(amostra.getDensidade()) ||
            !Double.isFinite(amostra.getPh()) ||
            !Double.isFinite(amostra.getSulfatos()) ||
            !Double.isFinite(amostra.getAlcool())) {
            return false;
        }

        if (amostra.getAcidezFixa() <= 0 ||
            amostra.getAcidezVolatil() < 0 ||
            amostra.getAcidoCitrico() < 0 ||
            amostra.getAcucarResidual() < 0 ||
            amostra.getCloretos() < 0 ||
            amostra.getDioxidoEnxofreLivre() < 0 ||
            amostra.getDioxidoEnxofreTotal() < 0 ||
            amostra.getDensidade() <= 0 ||
            amostra.getPh() <= 0 ||
            amostra.getSulfatos() < 0 ||
            amostra.getAlcool() <= 0) {
            return false;
        }

        return amostra.getQualidade() >= 0 &&
               amostra.getQualidade() <= 10;
    }

    // CADASTRAR
    public boolean cadastrar(AmostraDTO amostra)
            throws SQLException {

        if (!validarAmostra(amostra)) {
            throw new IllegalArgumentException(
                "Os dados da amostra são inválidos."
            );
        }

        return dao.cadastrar(amostra);
    }

    // CONSULTAR POR ID
    public AmostraDTO consultarPorId(int id)
            throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "O ID deve ser maior que zero."
            );
        }

        return dao.consultarPorId(id);
    }

    // LISTAR TODOS
    public List<AmostraDTO> listarTodos()
            throws SQLException {

        return dao.listarTodos();
    }

    // ATUALIZAR
    public boolean atualizar(AmostraDTO amostra)
            throws SQLException {

        if (amostra == null || amostra.getId() <= 0) {
            throw new IllegalArgumentException(
                "Amostra ou ID inválido."
            );
        }

        if (!validarAmostra(amostra)) {
            throw new IllegalArgumentException(
                "Os dados da amostra são inválidos."
            );
        }

        return dao.atualizar(amostra);
    }

    // EXCLUIR
    public boolean excluir(int id)
            throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "O ID deve ser maior que zero."
            );
        }

        return dao.excluir(id);
    }
}
