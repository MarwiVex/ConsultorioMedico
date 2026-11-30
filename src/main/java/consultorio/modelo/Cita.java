package consultorio.modelo;

import consultorio.modelo.enums.EstadoCita;

import java.time.LocalDateTime;

public class Cita {
    private Integer id;
    private Integer pacienteID;
    private Integer medicoID;
    private Integer asistenteID;
    private LocalDateTime fechaHora;
    private EstadoCita estado;
    private String observaciones;

    public Cita(Integer id, Integer pacienteID, Integer medicoID, Integer asistenteID, LocalDateTime fechaHora, EstadoCita estado, String observaciones) {
        this.id = id;
        this.pacienteID = pacienteID;
        this.medicoID = medicoID;
        this.asistenteID = asistenteID;
        this.fechaHora = fechaHora;
        this.estado = estado;
        this.observaciones = observaciones;
    }

    public Cita(Integer pacienteID, Integer medicoID, Integer asistenteID, LocalDateTime fechaHora, String observaciones) {
        this.pacienteID = pacienteID;
        this.medicoID = medicoID;
        this.asistenteID = asistenteID;
        this.fechaHora = fechaHora;
        this.observaciones = observaciones;
        this.estado = EstadoCita.PROGRAMADA;
    }

    public Cita(Integer pacienteID, Integer medicoID, Integer asistenteID, LocalDateTime fechaHora) {
        this.pacienteID = pacienteID;
        this.medicoID = medicoID;
        this.asistenteID = asistenteID;
        this.fechaHora = fechaHora;
        this.estado = EstadoCita.PROGRAMADA;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPacienteID() {
        return pacienteID;
    }

    public void setPacienteID(Integer pacienteID) {
        this.pacienteID = pacienteID;
    }

    public Integer getMedicoID() {
        return medicoID;
    }

    public void setMedicoID(Integer medicoID) {
        this.medicoID = medicoID;
    }

    public Integer getAsistenteID() {
        return asistenteID;
    }

    public void setAsistenteID(Integer asistenteID) {
        this.asistenteID = asistenteID;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public void setEstado(EstadoCita estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
