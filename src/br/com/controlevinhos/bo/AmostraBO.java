package br.com.controlevinhos.bo;

import br.com.controlevinhos.model.AmostraDTO;

public class AmostraBO {

    public boolean validarAmostra(AmostraDTO amostra) {

        if (amostra == null) {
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

        if (amostra.getQualidade() < 0 ||
            amostra.getQualidade() > 10) {

            return false;
        }

        return true;
    }

}