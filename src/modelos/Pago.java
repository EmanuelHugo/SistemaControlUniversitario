package modelos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Pago {
    private int idPago;
    private int idAlumno;
    private String matriculaAlumno;
    private String nombreAlumno;
    private int idCentro;
    private String nombreCentro;
    private String rutaLogoCentro;
    private String periodo;
    private int cantidadMaterias;
    private BigDecimal montoTotal;
    private String metodoPago;
    private String folioRecibo;
    private String estado;
    private LocalDateTime fechaPago;

    public Pago() {}

    public int getIdPago() { return idPago; }
    public void setIdPago(int idPago) { this.idPago = idPago; }

    public int getIdAlumno() { return idAlumno; }
    public void setIdAlumno(int idAlumno) { this.idAlumno = idAlumno; }

    public String getMatriculaAlumno() { return matriculaAlumno; }
    public void setMatriculaAlumno(String matriculaAlumno) { this.matriculaAlumno = matriculaAlumno; }

    public String getNombreAlumno() { return nombreAlumno; }
    public void setNombreAlumno(String nombreAlumno) { this.nombreAlumno = nombreAlumno; }

    public int getIdCentro() { return idCentro; }
    public void setIdCentro(int idCentro) { this.idCentro = idCentro; }

    public String getNombreCentro() { return nombreCentro; }
    public void setNombreCentro(String nombreCentro) { this.nombreCentro = nombreCentro; }

    public String getRutaLogoCentro() { return rutaLogoCentro; }
    public void setRutaLogoCentro(String rutaLogoCentro) { this.rutaLogoCentro = rutaLogoCentro; }

    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }

    public int getCantidadMaterias() { return cantidadMaterias; }
    public void setCantidadMaterias(int cantidadMaterias) { this.cantidadMaterias = cantidadMaterias; }

    public BigDecimal getMontoTotal() { return montoTotal; }
    public void setMontoTotal(BigDecimal montoTotal) { this.montoTotal = montoTotal; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public String getFolioRecibo() { return folioRecibo; }
    public void setFolioRecibo(String folioRecibo) { this.folioRecibo = folioRecibo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDateTime fechaPago) { this.fechaPago = fechaPago; }
}
