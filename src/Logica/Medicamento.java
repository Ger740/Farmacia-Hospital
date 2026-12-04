package Logica;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Medicamento {
    private int idMedicamento;
    private String nombre;
    private String descripcion;
    private int stockMinimo;
    private List<Lote> lotes = new ArrayList<>();

    public Medicamento() {}

    public Medicamento(int idMedicamento, String nombre, String descripcion, int stockMinimo) {
        this.idMedicamento = idMedicamento;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.stockMinimo = stockMinimo;
    }

    public void agregarLote(Lote lote) {
        this.lotes.add(lote);
    }

    public int calcularStockTotal() {
        int total = 0;
        LocalDate hoy = LocalDate.now();
        for (Lote l : lotes) {
            if (!l.estaVencido(hoy)) {
                total += l.getCantidad();
            }
        }
        return total;
    }

    public boolean verificarStockMinimo() {
        return calcularStockTotal() <= this.stockMinimo;
    }

    public List<Lote> obtenerLotesDisponibles() {
        LocalDate hoy = LocalDate.now();
        List<Lote> disponibles = new ArrayList<>();
        for (Lote l : lotes) {
            if (!l.estaVencido(hoy) && l.getCantidad() > 0) {
                disponibles.add(l);
            }
        }
        disponibles.sort(Comparator.comparing(Lote::getFechaVencimiento));
        return disponibles;
    }

    public int getIdMedicamento() { return idMedicamento; }
    public void setIdMedicamento(int idMedicamento) { this.idMedicamento = idMedicamento; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }
    public List<Lote> getLotes() { return lotes; }
    public void setLotes(List<Lote> lotes) { this.lotes = lotes; }
}
