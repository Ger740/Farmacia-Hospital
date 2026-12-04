package Logica;

public class DetalleDispensacion {
    private int idDetalleDispensacion;
    private Medicamento medicamento;
    private Lote lote;
    private int cantidadEntregada;

    public DetalleDispensacion() {}

    public DetalleDispensacion(int idDetalleDispensacion, Medicamento medicamento, Lote lote, int cantidadEntregada) {
        this.idDetalleDispensacion = idDetalleDispensacion;
        this.medicamento = medicamento;
        this.lote = lote;
        this.cantidadEntregada = cantidadEntregada;
    }

    public int getIdDetalleDispensacion() { return idDetalleDispensacion; }
    public void setIdDetalleDispensacion(int idDetalleDispensacion) { this.idDetalleDispensacion = idDetalleDispensacion; }
    public Medicamento getMedicamento() { return medicamento; }
    public void setMedicamento(Medicamento medicamento) { this.medicamento = medicamento; }
    public Lote getLote() { return lote; }
    public void setLote(Lote lote) { this.lote = lote; }
    public int getCantidadEntregada() { return cantidadEntregada; }
    public void setCantidadEntregada(int cantidadEntregada) { this.cantidadEntregada = cantidadEntregada; }
}
