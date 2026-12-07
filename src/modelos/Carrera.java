package modelos;

public class Carrera {
    private int idCarrera;
    private int idCentro;
    private String nombreCentro;
    private String nombreCarrera;
    private String claveCarrera;
    private String estatus;

    public Carrera() {}

    public int getIdCarrera() { return idCarrera; }
    public void setIdCarrera(int idCarrera) { this.idCarrera = idCarrera; }

    public int getIdCentro() { return idCentro; }
    public void setIdCentro(int idCentro) { this.idCentro = idCentro; }

    public String getNombreCentro() { return nombreCentro; }
    public void setNombreCentro(String nombreCentro) { this.nombreCentro = nombreCentro; }

    public String getNombreCarrera() { return nombreCarrera; }
    public void setNombreCarrera(String nombreCarrera) { this.nombreCarrera = nombreCarrera; }

    public String getClaveCarrera() { return claveCarrera; }
    public void setClaveCarrera(String claveCarrera) { this.claveCarrera = claveCarrera; }

    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    @Override
    public String toString() {
        return claveCarrera + " - " + nombreCarrera;
    }
}
