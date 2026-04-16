package br.com.clinica.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class RelatorioAgenda {

    private int codm;
    private String nomeMedico;
    private int codp;
    private String nomePaciente;
    private LocalDate dataConsulta;
    private LocalTime hora;

    public RelatorioAgenda() {
    }

    public RelatorioAgenda(int codm, String nomeMedico, int codp, String nomePaciente, LocalDate dataConsulta, LocalTime hora) {
        this.codm = codm;
        this.nomeMedico = nomeMedico;
        this.codp = codp;
        this.nomePaciente = nomePaciente;
        this.dataConsulta = dataConsulta;
        this.hora = hora;
    }

    public int getCodm() {
        return codm;
    }

    public void setCodm(int codm) {
        this.codm = codm;
    }

    public String getNomeMedico() {
        return nomeMedico;
    }

    public void setNomeMedico(String nomeMedico) {
        this.nomeMedico = nomeMedico;
    }

    public int getCodp() {
        return codp;
    }

    public void setCodp(int codp) {
        this.codp = codp;
    }

    public String getNomePaciente() {
        return nomePaciente;
    }

    public void setNomePaciente(String nomePaciente) {
        this.nomePaciente = nomePaciente;
    }

    public LocalDate getDataConsulta() {
        return dataConsulta;
    }

    public void setDataConsulta(LocalDate dataConsulta) {
        this.dataConsulta = dataConsulta;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }
}