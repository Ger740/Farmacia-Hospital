package Logica;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RecetaMedica {
    private int idReceta;
    private LocalDate fechaEmision;
    private String estado;
    private Paciente paciente;
    private Medico medico;
    private List<DetalleReceta> detalles = new ArrayList<>();

    public RecetaMedica() {}

    public RecetaMedica(int idReceta, LocalDate fechaEmision, String estado, Paciente paciente, Medico medico) {
        this.idReceta = idReceta;
        this.fechaEmision = fechaEmision;
        this.estado = estado;
        this.paciente = paciente;
        this.medico = medico;
    }

    public void agregarDetalle(DetalleReceta detalle) {
        this.detalles.add(detalle);
    }

    public boolean validarReceta() {
        return "VIGENTE".equalsIgnoreCase(this.estado);
    }

    public void marcarDispensada() {
        this.estado = "DISPENSADA";
    }

    public void anular() {
        this.estado = "ANULADA";
    }

    public int calcularTotalPrescrito(int idMedicamento) {
        int total = 0;
        for (DetalleReceta d : detalles) {
            if (d.getMedicamento() != null && d.getMedicamento().getIdMedicamento() == idMedicamento) {
                total += d.getCantidadPrescrita();
            }
        }
        return total;
    }

    public int getIdReceta() { return idReceta; }
    public void setIdReceta(int idReceta) { this.idReceta = idReceta; }
    public LocalDate getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDate fechaEmision) { this.fechaEmision = fechaEmision; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Paciente getPaciente() { return paciente; }
    public void setPaciente(Paciente paciente) { this.paciente = paciente; }
    public Medico getMedico() { return medico; }
    public void setMedico(Medico medico) { this.medico = medico; }
    public List<DetalleReceta> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleReceta> detalles) { this.detalles = detalles; }
}
