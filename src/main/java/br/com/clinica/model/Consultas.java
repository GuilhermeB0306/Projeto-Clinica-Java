package br.com.clinica.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Consultas {
    private int codm;
    private int codp;
    private LocalDate data_consulta;
    private LocalTime hora;

    public Consultas(){};

    public Consultas(int codm, int codp, LocalDate data_consulta, LocalTime hora) {
        this.codm = codm;
        this.codp = codp;
        this.data_consulta = data_consulta;
        this.hora = hora;
    }

    public void setCodm(int codm) {
        this.codm = codm;
    }

    public int getCodm() {
        return codm;
    }

    public void setCodp(int codp) {
        this.codp = codp;
    }

    public int getCodp() {
        return codp;
    }

    public void setData_consulta(LocalDate data_consulta) {
        this.data_consulta = data_consulta;
    }

    public LocalDate getData_consulta() {
        return data_consulta;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public LocalTime getHora() {
        return hora;
    }
}
