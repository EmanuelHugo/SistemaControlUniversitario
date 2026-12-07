package modelos;

import java.math.BigDecimal;

public class Materia {
    private int idMateria;
    private int idCarrera;
    private String nombreCarrera;
    private String nombreMateria;
    private int creditos;
    private int semestreSugerido;
    private BigDecimal costo;
    private String estatus;

    public Materia() {}

    public int getIdMateria() { return idMateria; }
    public void setIdMateria(int idMateria) { this.idMateria = idMateria; }

    public int getIdCarrera() { return idCarrera; }
    public void setIdCarrera(int idCarrera) { this.idCarrera = idCarrera; }

    public String getNombreCarrera() { return nombreCarrera; }
    public void setNombreCarrera(String nombreCarrera) { this.nombreCarrera = nombreCarrera; }

    public String getNombreMateria() { return nombreMateria; }
    public void setNombreMateria(String nombreMateria) { this.nombreMateria = nombreMateria; }

    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }

    public int getSemestreSugerido() { return semestreSugerido; }
    public void setSemestreSugerido(int semestreSugerido) { this.semestreSugerido = semestreSugerido; }

    public BigDecimal getCosto() { return costo; }
    public void setCosto(BigDecimal costo) { this.costo = costo; }

    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    @Override
    public String toString() {
        return nombreMateria + " ($" + costo + ")";
    }
}
