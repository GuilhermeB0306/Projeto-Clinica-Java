package br.com.clinica.model;

public class RelatorioCapacidade {

    private int andar;
    private double mediaCapacidade;

    public RelatorioCapacidade() {
    }

    public RelatorioCapacidade(int andar, double mediaCapacidade) {
        this.andar = andar;
        this.mediaCapacidade = mediaCapacidade;
    }

    public int getAndar() {
        return andar;
    }

    public void setAndar(int andar) {
        this.andar = andar;
    }

    public double getMediaCapacidade() {
        return mediaCapacidade;
    }

    public void setMediaCapacidade(double mediaCapacidade) {
        this.mediaCapacidade = mediaCapacidade;
    }
}