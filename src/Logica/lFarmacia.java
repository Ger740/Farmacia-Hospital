package Logica;

import Datos.daoAlerta;
import Datos.daoLote;
import Datos.daoMedicamento;
import Datos.daoReceta;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class lFarmacia {
    private daoMedicamento dMed = new daoMedicamento();
    private daoLote dLote = new daoLote();
    private daoReceta dReceta = new daoReceta();
    private daoAlerta dAlerta = new daoAlerta();

    public List<Alerta> procesarDispensacion(Dispensacion disp, int diasUmbralVencimiento) throws Exception {
        if (!disp.validarContraReceta()) {
            throw new IllegalArgumentException("La dispensacion no es valida o la receta no esta vigente.");
        }

        LocalDate hoy = LocalDate.now();
        List<Alerta> nuevasAlertas = new ArrayList<>();

        for (DetalleDispensacion det : disp.getDetalles()) {
            Lote lote = det.getLote();
            Medicamento med = det.getMedicamento();

            if (lote.estaVencido(hoy)) {
                throw new IllegalStateException("No se puede entregar el lote vencido: " + lote.getNumeroLote());
            }

            lote.reducirStock(det.getCantidadEntregada());
            dLote.actualizarCantidad(lote.getIdLote(), lote.getCantidad());

            if (lote.estaProximoAVencer(diasUmbralVencimiento, hoy)) {
                if (!dAlerta.existeAlertaPendienteSimilar("VENCIMIENTO_PROXIMO", lote.getNumeroLote())) {
                    Alerta alertaVenc = Alerta.crearVencimientoProximo(lote);
                    dAlerta.insertar(alertaVenc);
                    nuevasAlertas.add(alertaVenc);
                }
            }

            Medicamento medActualizado = dMed.buscarPorId(med.getIdMedicamento());
            if (medActualizado != null && medActualizado.verificarStockMinimo()) {
                if (!dAlerta.existeAlertaPendienteSimilar("STOCK_MINIMO", medActualizado.getNombre())) {
                    Alerta alertaStock = Alerta.crearStockMinimo(medActualizado);
                    dAlerta.insertar(alertaStock);
                    nuevasAlertas.add(alertaStock);
                }
            }
        }

        disp.getReceta().marcarDispensada();
        dReceta.actualizarEstado(disp.getReceta().getIdReceta(), "DISPENSADA");

        return nuevasAlertas;
    }

    public List<Alerta> auditarInventario(int diasUmbralVencimiento) throws Exception {
        LocalDate hoy = LocalDate.now();
        List<Alerta> generadas = new ArrayList<>();
        List<Medicamento> medicamentos = dMed.listarTodos();

        for (Medicamento med : medicamentos) {
            if (med.verificarStockMinimo()) {
                if (!dAlerta.existeAlertaPendienteSimilar("STOCK_MINIMO", med.getNombre())) {
                    Alerta aStock = Alerta.crearStockMinimo(med);
                    dAlerta.insertar(aStock);
                    generadas.add(aStock);
                }
            }

            for (Lote l : med.getLotes()) {
                if (l.getCantidad() > 0 && l.estaVencido(hoy)) {
                    if (!dAlerta.existeAlertaPendienteSimilar("LOTE_VENCIDO", l.getNumeroLote())) {
                        Alerta aVenc = new Alerta(0, "LOTE_VENCIDO",
                            "Lote VENCIDO " + l.getNumeroLote() + " de " + med.getNombre()
                            + " (Venció el " + l.getFechaVencimiento() + ", Cant: " + l.getCantidad() + ")",
                            hoy, false);
                        dAlerta.insertar(aVenc);
                        generadas.add(aVenc);
                    }
                } else if (l.getCantidad() > 0 && l.estaProximoAVencer(diasUmbralVencimiento, hoy)) {
                    if (!dAlerta.existeAlertaPendienteSimilar("VENCIMIENTO_PROXIMO", l.getNumeroLote())) {
                        Alerta aProx = Alerta.crearVencimientoProximo(l);
                        dAlerta.insertar(aProx);
                        generadas.add(aProx);
                    }
                }
            }
        }
        return generadas;
    }
}
