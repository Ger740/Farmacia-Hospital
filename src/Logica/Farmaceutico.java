package Logica;

public class Farmaceutico {
    private int idUsuario;
    private String nombre;
    private String matricula;

    public Farmaceutico() {}

    public Farmaceutico(int idUsuario, String nombre, String matricula) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.matricula = matricula;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
}
