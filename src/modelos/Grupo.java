package modelos;

public class Grupo {
    private int idGrupo;
    private String claveGrupo;
    private int idCarrera;
    private String nombreCarrera;
    private int semestre;
    private String aula;
    private int cupoMaximo;

    public Grupo() {}

    public int getIdGrupo() { return idGrupo; }
    public void setIdGrupo(int idGrupo) { this.idGrupo = idGrupo; }

    public String getClaveGrupo() { return claveGrupo; }
    public void setClaveGrupo(String claveGrupo) { this.claveGrupo = claveGrupo; }

    public int getIdCarrera() { return idCarrera; }
    public void setIdCarrera(int idCarrera) { this.idCarrera = idCarrera; }

    public String getNombreCarrera() { return nombreCarrera; }
    public void setNombreCarrera(String nombreCarrera) { this.nombreCarrera = nombreCarrera; }

    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }

    public String getAula() { return aula; }
    public void setAula(String aula) { this.aula = aula; }

    public int getCupoMaximo() { return cupoMaximo; }
    public void setCupoMaximo(int cupoMaximo) { this.cupoMaximo = cupoMaximo; }

    @Override
    public String toString() {
        return claveGrupo + " (Sem " + semestre + " - " + aula + ")";
    }
}
