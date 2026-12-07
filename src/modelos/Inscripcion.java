package modelos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Inscripcion {
    private int idInscripcion;
    private int idAlumno;
    private String matricula;
    private String nombreAlumno;
    private int idAsignacion;
    private String nombreMateria;
    private BigDecimal costoMateria;
    private String claveGrupo;
    private int semestre;
    private String nombreDocente;
    private String periodo;
    private LocalDateTime fechaInscripcion;
    private BigDecimal parcial1;
    private BigDecimal parcial2;
    private BigDecimal calificacionFinal;
    private String estado;

    public Inscripcion() {}

    public int getIdInscripcion() { return idInscripcion; }
    public void setIdInscripcion(int idInscripcion) { this.idInscripcion = idInscripcion; }

    public int getIdAlumno() { return idAlumno; }
    public void setIdAlumno(int idAlumno) { this.idAlumno = idAlumno; }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getNombreAlumno() { return nombreAlumno; }
    public void setNombreAlumno(String nombreAlumno) { this.nombreAlumno = nombreAlumno; }

    public int getIdAsignacion() { return idAsignacion; }
    public void setIdAsignacion(int idAsignacion) { this.idAsignacion = idAsignacion; }

    public String getNombreMateria() { return nombreMateria; }
    public void setNombreMateria(String nombreMateria) { this.nombreMateria = nombreMateria; }

    public BigDecimal getCostoMateria() { return costoMateria; }
    public void setCostoMateria(BigDecimal costoMateria) { this.costoMateria = costoMateria; }

    public String getClaveGrupo() { return claveGrupo; }
    public void setClaveGrupo(String claveGrupo) { this.claveGrupo = claveGrupo; }

    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }

    public String getNombreDocente() { return nombreDocente; }
    public void setNombreDocente(String nombreDocente) { this.nombreDocente = nombreDocente; }

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public LocalDateTime getFechaInscripcion() { return fechaInscripcion; }
    public void setFechaInscripcion(LocalDateTime fechaInscripcion) { this.fechaInscripcion = fechaInscripcion; }

    public BigDecimal getParcial1() { return parcial1; }
    public void setParcial1(BigDecimal parcial1) { this.parcial1 = parcial1; }

    public BigDecimal getParcial2() { return parcial2; }
    public void setParcial2(BigDecimal parcial2) { this.parcial2 = parcial2; }

    public BigDecimal getCalificacionFinal() { return calificacionFinal; }
    public void setCalificacionFinal(BigDecimal calificacionFinal) { this.calificacionFinal = calificacionFinal; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
