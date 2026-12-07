package modelos;

public class CentroUniversitario {
    private int idCentro;
    private String nombreCentro;
    private String claveCentro;
    private String rutaLogo;
    private String direccion;
    private String estatus;

    public CentroUniversitario() {}

    public CentroUniversitario(int idCentro, String nombreCentro, String claveCentro,
                               String rutaLogo, String direccion, String estatus) {
        this.idCentro = idCentro;
        this.nombreCentro = nombreCentro;
        this.claveCentro = claveCentro;
        this.rutaLogo = rutaLogo;
        this.direccion = direccion;
        this.estatus = estatus;
    }

    public int getIdCentro() { return idCentro; }
    public void setIdCentro(int idCentro) { this.idCentro = idCentro; }

    public String getNombreCentro() { return nombreCentro; }
    public void setNombreCentro(String nombreCentro) { this.nombreCentro = nombreCentro; }

    public String getClaveCentro() { return claveCentro; }
    public void setClaveCentro(String claveCentro) { this.claveCentro = claveCentro; }

    public String getRutaLogo() { return rutaLogo; }
    public void setRutaLogo(String rutaLogo) { this.rutaLogo = rutaLogo; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    @Override
    public String toString() {
        return claveCentro + " - " + nombreCentro;
    }
}
