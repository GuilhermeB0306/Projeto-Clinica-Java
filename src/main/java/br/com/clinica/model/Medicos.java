package br.com.clinica.model;

import java.awt.*;

public class Medicos {
    private int codm;
    private String nome;
    private int idade;
    private String especialidade;
    private long RG;
    private String cidade;
    private int fkNroa;

    public Medicos(){};

    public Medicos(int codm, String nome, int idade, String especialidade, long RG, String cidade, int fkNroa){
        setCodm(codm);
        setNome(nome);
        setIdade(idade);
        setEspecialidade(especialidade);
        setRG(RG);
        setCidade(cidade);
        setFkNroa(fkNroa);
    }

    public int getCodm() {
        return codm;
    }

    public void setCodm(int codm) {
        this.codm = codm;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getIdade() {
        return idade;
    }

    public void setIdade(int idade) {
        this.idade = idade;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    public long getRG() {
        return RG;
    }

    public void setRG(long RG) {
        this.RG = RG;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public int getFkNroa() {
        return fkNroa;
    }

    public void setFkNroa(int fkNroa) {
        this.fkNroa = fkNroa;
    }
}
