package modelos;

import java.math.BigDecimal;

public class Asignacion {
    private int idAsignacion;
    private int idDocente;
    private String nombreDocente;
    private int idMateria;
    private String nombreMateria;
    private BigDecimal costoMateria;
    private int idGrupo;
    private String claveGrupo;
    private int semestre;
    private int idCarrera;
    private String nombreCarrera;
    private String periodo;
    private int inscritosActuales;
    private int cupoMaximo;

    public Asignacion() {}

    public int getIdAsignacion() { return idAsignacion; }
    public void setIdAsignacion(int idAsignacion) { this.idAsignacion = idAsignacion; }

    public int getIdDocente() { return idDocente; }
    public void setIdDocente(int idDocente) { this.idDocente = idDocente; }

    public String getNombreDocente() { return nombreDocente; }
    public void setNombreDocente(String nombreDocente) { this.nombreDocente = nombreDocente; }

    public int getIdMateria() { return idMateria; }
    public void setIdMateria(int idMateria) { this.idMateria = idMateria; }

    public String getNombreMateria() { return nombreMateria; }
    public void setNombreMateria(String nombreMateria) { this.nombreMateria = nombreMateria; }

    public BigDecimal getCostoMateria() { return costoMateria; }
    public void setCostoMateria(BigDecimal costoMateria) { this.costoMateria = costoMateria; }

    public int getIdGrupo() { return idGrupo; }
    public void setIdGrupo(int idGrupo) { this.idGrupo = idGrupo; }

    public String getClaveGrupo() { return claveGrupo; }
    public void setClaveGrupo(String claveGrupo) { this.claveGrupo = claveGrupo; }

    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }

    public int getIdCarrera() { return idCarrera; }
    public void setIdCarrera(int idCarrera) { this.idCarrera = idCarrera; }

    public String getNombreCarrera() { return nombreCarrera; }
    public void setNombreCarrera(String nombreCarrera) { this.nombreCarrera = nombreCarrera; }

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public int getInscritosActuales() { return inscritosActuales; }
    public void setInscritosActuales(int inscritosActuales) { this.inscritosActuales = inscritosActuales; }

    public int getCupoMaximo() { return cupoMaximo; }
    public void setCupoMaximo(int cupoMaximo) { this.cupoMaximo = cupoMaximo; }

    @Override
    public String toString() {
        return nombreMateria + " | " + claveGrupo + " | Prof. " + nombreDocente + " ($" + costoMateria + ")";
    }
}
