package br.com.clinica.model;

import java.math.BigDecimal;

public class Funcionarios {
    private int codf;
    private String nome;
    private int idade;
    private long RG;
    private BigDecimal salario;
    private String departamento;
    private int tempoServico;

    public Funcionarios(){};
    public Funcionarios(int codf, String nome, int idade, long RG, BigDecimal salario, String departamento, int tempoServico){
        setCodf(codf);
        setNome(nome);
        setIdade(idade);
        setRG(RG);
        setSalario(salario);
        setDepartamento(departamento);
        setTempoServico(tempoServico);
    }

    public void setCodf(int codf) {
        this.codf = codf;
    }

    public int getCodf() {
        return codf;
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

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setTempoServico(int tempoServico) {
        this.tempoServico = tempoServico;
    }

    public int getTempoServico() {
        return tempoServico;
    }
}
