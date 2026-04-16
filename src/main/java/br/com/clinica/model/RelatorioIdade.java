package br.com.clinica.model;

public class RelatorioIdade {

    private int idade;
    private int totalMedicos;

    public RelatorioIdade() {
    }

    public RelatorioIdade(int idade, int totalMedicos) {
        this.idade = idade;
        this.totalMedicos = totalMedicos;
    }

    public int getIdade() {
        return idade;
    }

    public void setIdade(int idade) {
        this.idade = idade;
    }

    public int getTotalMedicos() {
        return totalMedicos;
    }

    public void setTotalMedicos(int totalMedicos) {
        this.totalMedicos = totalMedicos;
    }
}