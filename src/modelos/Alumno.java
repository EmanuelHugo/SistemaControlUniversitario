package modelos;

import java.math.BigDecimal;

public class Alumno extends Persona {
    private String matricula;
    private int idCarrera;
    private String nombreCarrera;
    private int idCentro;
    private String nombreCentro;
    private String rutaLogoCentro;
    private int semestre;
    private String estatusAcademico;
    private BigDecimal saldoDisponible = BigDecimal.ZERO;

    public Alumno() {}

    public int getIdAlumno() { return getIdPersona(); }
    public void setIdAlumno(int idAlumno) { setIdPersona(idAlumno); }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public int getIdCarrera() { return idCarrera; }
    public void setIdCarrera(int idCarrera) { this.idCarrera = idCarrera; }

    public String getNombreCarrera() { return nombreCarrera; }
    public void setNombreCarrera(String nombreCarrera) { this.nombreCarrera = nombreCarrera; }

    public int getIdCentro() { return idCentro; }
    public void setIdCentro(int idCentro) { this.idCentro = idCentro; }

    public String getNombreCentro() { return nombreCentro; }
    public void setNombreCentro(String nombreCentro) { this.nombreCentro = nombreCentro; }

    public String getRutaLogoCentro() { return rutaLogoCentro; }
    public void setRutaLogoCentro(String rutaLogoCentro) { this.rutaLogoCentro = rutaLogoCentro; }

    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }

    public String getEstatusAcademico() { return estatusAcademico; }
    public void setEstatusAcademico(String estatusAcademico) { this.estatusAcademico = estatusAcademico; }

    public BigDecimal getSaldoDisponible() { return saldoDisponible; }
    public void setSaldoDisponible(BigDecimal saldoDisponible) { this.saldoDisponible = saldoDisponible; }

    @Override
    public String toString() {
        return matricula + " - " + getNombreCompleto();
    }
}
