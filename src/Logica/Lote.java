package Logica;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Lote {
    private int idLote;
    private int idMedicamento;
    private String numeroLote;
    private LocalDate fechaVencimiento;
    private int cantidad;

    public Lote() {}

    public Lote(int idLote, int idMedicamento, String numeroLote, LocalDate fechaVencimiento, int cantidad) {
        this.idLote = idLote;
        this.idMedicamento = idMedicamento;
        this.numeroLote = numeroLote;
        this.fechaVencimiento = fechaVencimiento;
        this.cantidad = cantidad;
    }

    public void reducirStock(int cant) {
        if (cant <= 0) {
            throw new IllegalArgumentException("La cantidad a reducir debe ser mayor a cero.");
        }
        if (cant > this.cantidad) {
            throw new IllegalStateException("Stock insuficiente en el lote " + this.numeroLote);
        }
        this.cantidad -= cant;
    }

    public boolean estaVencido(LocalDate fechaReferencia) {
        return fechaReferencia.isAfter(this.fechaVencimiento);
    }

    public long diasParaVencer(LocalDate fechaReferencia) {
        return ChronoUnit.DAYS.between(fechaReferencia, this.fechaVencimiento);
    }

    public boolean estaProximoAVencer(int diasUmbral, LocalDate fechaReferencia) {
        long dias = diasParaVencer(fechaReferencia);
        return dias >= 0 && dias <= diasUmbral;
    }

    public int getIdLote() { return idLote; }
    public void setIdLote(int idLote) { this.idLote = idLote; }
    public int getIdMedicamento() { return idMedicamento; }
    public void setIdMedicamento(int idMedicamento) { this.idMedicamento = idMedicamento; }
    public String getNumeroLote() { return numeroLote; }
    public void setNumeroLote(String numeroLote) { this.numeroLote = numeroLote; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
