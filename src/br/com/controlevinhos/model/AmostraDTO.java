
package br.com.controlevinhos.model;

public class AmostraDTO {

    private int id;
    private int idOriginal;

    private double acidezFixa;
    private double acidezVolatil;
    private double acidoCitrico;
    private double acucarResidual;
    private double cloretos;
    private double dioxidoEnxofreLivre;
    private double dioxidoEnxofreTotal;
    private double densidade;
    private double ph;
    private double sulfatos;
    private double alcool;

    private int qualidade;

    public AmostraDTO() {
    }

    // Getters e Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdOriginal() {
        return idOriginal;
    }

    public void setIdOriginal(int idOriginal) {
        this.idOriginal = idOriginal;
    }

    public double getAcidezFixa() {
        return acidezFixa;
    }

    public void setAcidezFixa(double acidezFixa) {
        this.acidezFixa = acidezFixa;
    }

    public double getAcidezVolatil() {
        return acidezVolatil;
    }

    public void setAcidezVolatil(double acidezVolatil) {
        this.acidezVolatil = acidezVolatil;
    }

    public double getAcidoCitrico() {
        return acidoCitrico;
    }

    public void setAcidoCitrico(double acidoCitrico) {
        this.acidoCitrico = acidoCitrico;
    }

    public double getAcucarResidual() {
        return acucarResidual;
    }

    public void setAcucarResidual(double acucarResidual) {
        this.acucarResidual = acucarResidual;
    }

    public double getCloretos() {
        return cloretos;
    }

    public void setCloretos(double cloretos) {
        this.cloretos = cloretos;
    }

    public double getDioxidoEnxofreLivre() {
        return dioxidoEnxofreLivre;
    }

    public void setDioxidoEnxofreLivre(double dioxidoEnxofreLivre) {
        this.dioxidoEnxofreLivre = dioxidoEnxofreLivre;
    }

    public double getDioxidoEnxofreTotal() {
        return dioxidoEnxofreTotal;
    }

    public void setDioxidoEnxofreTotal(double dioxidoEnxofreTotal) {
        this.dioxidoEnxofreTotal = dioxidoEnxofreTotal;
    }

    public double getDensidade() {
        return densidade;
    }

    public void setDensidade(double densidade) {
        this.densidade = densidade;
    }

    public double getPh() {
        return ph;
    }

    public void setPh(double ph) {
        this.ph = ph;
    }

    public double getSulfatos() {
        return sulfatos;
    }

    public void setSulfatos(double sulfatos) {
        this.sulfatos = sulfatos;
    }

    public double getAlcool() {
        return alcool;
    }

    public void setAlcool(double alcool) {
        this.alcool = alcool;
    }

    public int getQualidade() {
        return qualidade;
    }

    public void setQualidade(int qualidade) {
        this.qualidade = qualidade;
    }
}
