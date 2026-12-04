package Logica;

public class DetalleReceta {
    private int idDetalle;
    private Medicamento medicamento;
    private int cantidadPrescrita;
    private String posologia;

    public DetalleReceta() {}

    public DetalleReceta(int idDetalle, Medicamento medicamento, int cantidadPrescrita, String posologia) {
        this.idDetalle = idDetalle;
        this.medicamento = medicamento;
        this.cantidadPrescrita = cantidadPrescrita;
        this.posologia = posologia;
    }

    public int obtenerCantidadPendiente(int cantidadYaDispensada) {
        return Math.max(this.cantidadPrescrita - cantidadYaDispensada, 0);
    }

    public int getIdDetalle() { return idDetalle; }
    public void setIdDetalle(int idDetalle) { this.idDetalle = idDetalle; }
    public Medicamento getMedicamento() { return medicamento; }
    public void setMedicamento(Medicamento medicamento) { this.medicamento = medicamento; }
    public int getCantidadPrescrita() { return cantidadPrescrita; }
    public void setCantidadPrescrita(int cantidadPrescrita) { this.cantidadPrescrita = cantidadPrescrita; }
    public String getPosologia() { return posologia; }
    public void setPosologia(String posologia) { this.posologia = posologia; }
}
