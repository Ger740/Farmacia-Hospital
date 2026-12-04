package Logica;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Dispensacion {
    private int idDispensacion;
    private LocalDateTime fecha;
    private RecetaMedica receta;
    private Farmaceutico farmaceutico;
    private List<DetalleDispensacion> detalles = new ArrayList<>();

    public Dispensacion() {}

    public Dispensacion(int idDispensacion, LocalDateTime fecha, RecetaMedica receta, Farmaceutico farmaceutico) {
        this.idDispensacion = idDispensacion;
        this.fecha = fecha;
        this.receta = receta;
        this.farmaceutico = farmaceutico;
    }

    public void agregarDetalle(DetalleDispensacion detalle) {
        this.detalles.add(detalle);
    }

    public boolean validarContraReceta() {
        if (receta == null || !receta.validarReceta()) {
            return false;
        }
        for (DetalleDispensacion det : detalles) {
            int prescrito = receta.calcularTotalPrescrito(det.getMedicamento().getIdMedicamento());
            if (prescrito <= 0 || det.getCantidadEntregada() <= 0 || det.getCantidadEntregada() > prescrito) {
                return false;
            }
        }
        return true;
    }

    public int getIdDispensacion() { return idDispensacion; }
    public void setIdDispensacion(int idDispensacion) { this.idDispensacion = idDispensacion; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public RecetaMedica getReceta() { return receta; }
    public void setReceta(RecetaMedica receta) { this.receta = receta; }
    public Farmaceutico getFarmaceutico() { return farmaceutico; }
    public void setFarmaceutico(Farmaceutico farmaceutico) { this.farmaceutico = farmaceutico; }
    public List<DetalleDispensacion> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleDispensacion> detalles) { this.detalles = detalles; }
}
