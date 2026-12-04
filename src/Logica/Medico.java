package Logica;

import java.time.LocalDate;
import java.util.List;

public class Medico {
    private int idMedico;
    private String nombre;
    private String especialidad;

    public Medico() {}

    public Medico(int idMedico, String nombre, String especialidad) {
        this.idMedico = idMedico;
        this.nombre = nombre;
        this.especialidad = especialidad;
    }

    public RecetaMedica emitirReceta(int idReceta, Paciente paciente, List<DetalleReceta> detalles) {
        RecetaMedica receta = new RecetaMedica(idReceta, LocalDate.now(), "VIGENTE", paciente, this);
        for (DetalleReceta d : detalles) {
            receta.agregarDetalle(d);
        }
        if (paciente != null) {
            paciente.agregarReceta(receta);
        }
        return receta;
    }

    public void anularReceta(RecetaMedica receta) {
        if (receta != null) {
            receta.anular();
        }
    }

    public int getIdMedico() { return idMedico; }
    public void setIdMedico(int idMedico) { this.idMedico = idMedico; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
}
