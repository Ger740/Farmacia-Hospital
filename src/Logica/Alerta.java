package Logica;

import java.time.LocalDate;

public class Alerta {
    private int idAlerta;
    private String tipo;
    private String mensaje;
    private LocalDate fecha;
    private boolean atendida;

    public Alerta() {}

    public Alerta(int idAlerta, String tipo, String mensaje, LocalDate fecha, boolean atendida) {
        this.idAlerta = idAlerta;
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.fecha = fecha;
        this.atendida = atendida;
    }

    public static Alerta crearStockMinimo(Medicamento med) {
        String msg = "Stock bajo en " + med.getNombre()
                + " (Actual: " + med.calcularStockTotal()
                + ", Minimo: " + med.getStockMinimo() + ")";
        return new Alerta(0, "STOCK_MINIMO", msg, LocalDate.now(), false);
    }

    public static Alerta crearVencimientoProximo(Lote lote) {
        String msg = "Lote " + lote.getNumeroLote()
                + " vence el " + lote.getFechaVencimiento()
                + " (Cant: " + lote.getCantidad() + ")";
        return new Alerta(0, "VENCIMIENTO_PROXIMO", msg, LocalDate.now(), false);
    }

    public void marcarAtendida() {
        this.atendida = true;
    }

    public int getIdAlerta() { return idAlerta; }
    public void setIdAlerta(int idAlerta) { this.idAlerta = idAlerta; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public boolean isAtendida() { return atendida; }
    public void setAtendida(boolean atendida) { this.atendida = atendida; }
}
