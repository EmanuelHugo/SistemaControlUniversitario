package modelos;

public class Docente extends Persona {
    private int idCentro;
    private String nombreCentro;
    private String rutaLogoCentro;
    private String numeroEmpleado;
    private String especialidad;
    private String estatusLaboral;

    public Docente() {}

    public int getIdDocente() { return getIdPersona(); }
    public void setIdDocente(int idDocente) { setIdPersona(idDocente); }

    public int getIdCentro() { return idCentro; }
    public void setIdCentro(int idCentro) { this.idCentro = idCentro; }

    public String getNombreCentro() { return nombreCentro; }
    public void setNombreCentro(String nombreCentro) { this.nombreCentro = nombreCentro; }

    public String getRutaLogoCentro() { return rutaLogoCentro; }
    public void setRutaLogoCentro(String rutaLogoCentro) { this.rutaLogoCentro = rutaLogoCentro; }

    public String getNumeroEmpleado() { return numeroEmpleado; }
    public void setNumeroEmpleado(String numeroEmpleado) { this.numeroEmpleado = numeroEmpleado; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public String getEstatusLaboral() { return estatusLaboral; }
    public void setEstatusLaboral(String estatusLaboral) { this.estatusLaboral = estatusLaboral; }

    @Override
    public String toString() {
        return numeroEmpleado + " - " + getNombreCompleto();
    }
}
