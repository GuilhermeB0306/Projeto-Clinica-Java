package br.com.clinica.model;

public class Ambulatorios {
    private int nroa;
    private int andar;
    private int capacidade;

    public Ambulatorios(){};

    public Ambulatorios(int nroa, int andar, int capacidade) {
        setNroa(nroa);
        setAndar(andar);
        setCapacidade(capacidade);
    }

    public int getNroa() {
        return this.nroa;
    }

    public void setNroa(int nroa) {
        this.nroa = nroa;
    }

    public int getAndar() {
        return this.andar;
    }

    public void setAndar(int andar) {
        this.andar = andar;
    }

    public int getCapacidade() {
        return this.capacidade;
    }

    public void setCapacidade(int capacidade) {
        this.capacidade = capacidade;
    }
}
