package modelos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CuentaCentro {
    private int idCuentaCentro;
    private int idCentro;
    private String claveCentro;
    private String nombreCentro;
    private String rutaLogo;
    private BigDecimal saldoTotal;
    private int totalPagos;
    private LocalDateTime fechaActualizacion;

    public CuentaCentro() {}

    public int getIdCuentaCentro() { return idCuentaCentro; }
    public void setIdCuentaCentro(int idCuentaCentro) { this.idCuentaCentro = idCuentaCentro; }

    public int getIdCentro() { return idCentro; }
    public void setIdCentro(int idCentro) { this.idCentro = idCentro; }

    public String getClaveCentro() { return claveCentro; }
    public void setClaveCentro(String claveCentro) { this.claveCentro = claveCentro; }

    public String getNombreCentro() { return nombreCentro; }
    public void setNombreCentro(String nombreCentro) { this.nombreCentro = nombreCentro; }

    public String getRutaLogo() { return rutaLogo; }
    public void setRutaLogo(String rutaLogo) { this.rutaLogo = rutaLogo; }

    public BigDecimal getSaldoTotal() { return saldoTotal; }
    public void setSaldoTotal(BigDecimal saldoTotal) { this.saldoTotal = saldoTotal; }

    public int getTotalPagos() { return totalPagos; }
    public void setTotalPagos(int totalPagos) { this.totalPagos = totalPagos; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
