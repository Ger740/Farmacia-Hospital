package Logica;

import java.util.ArrayList;
import java.util.List;

public class Paciente {
    private int idPaciente;
    private String nombre;
    private String dni;
    private List<RecetaMedica> recetas = new ArrayList<>();
    private List<Dispensacion> historialDispensaciones = new ArrayList<>();

    public Paciente() {}

    public Paciente(int idPaciente, String nombre, String dni) {
        this.idPaciente = idPaciente;
        this.nombre = nombre;
        this.dni = dni;
    }

    public void agregarReceta(RecetaMedica receta) {
        this.recetas.add(receta);
    }

    public void agregarDispensacion(Dispensacion dispensacion) {
        this.historialDispensaciones.add(dispensacion);
    }

    public List<RecetaMedica> consultarRecetasActivas() {
        List<RecetaMedica> activas = new ArrayList<>();
        for (RecetaMedica r : recetas) {
            if (r.validarReceta()) {
                activas.add(r);
            }
        }
        return activas;
    }

    public List<Dispensacion> consultarHistorialDispensaciones() {
        return historialDispensaciones;
    }

    public int getIdPaciente() { return idPaciente; }
    public void setIdPaciente(int idPaciente) { this.idPaciente = idPaciente; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
}
