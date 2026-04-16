package br.com.clinica.model;

public class Pacientes {
    private int codp;
    private String nome;
    private int idade;
    private long RG;
    private String problema;

    public Pacientes(){};

    public Pacientes(int codp, String nome, int idade, long RG, String problema){
        setCodp(codp);
        setNome(nome);
        setIdade(idade);
        setRG(RG);
        setProblema(problema);
    }
    public void setCodp(int codp) {
        this.codp = codp;
    }

    public int getCodp() {
        return codp;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public void setIdade(int idade) {
        this.idade = idade;
    }

    public int getIdade() {
        return idade;
    }

    public void setRG(long RG) {
        this.RG = RG;
    }

    public long getRG() {
        return RG;
    }

    public void setProblema(String problema) {
        this.problema = problema;
    }

    public String getProblema() {
        return problema;
    }
}


