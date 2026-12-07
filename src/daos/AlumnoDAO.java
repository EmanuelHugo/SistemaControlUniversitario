package daos;

import conexion.ConexionAcademica;
import conexion.ConexionFinanciera;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import modelos.Alumno;
import seguridad.PasswordUtil;

public class AlumnoDAO {

    public List<Alumno> listarTodos() throws SQLException {
        List<Alumno> lista = new ArrayList<>();
        String sql = "SELECT * FROM v_alumnos_detalle ORDER BY id_alumno";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearAlumno(rs));
            }
        }
        // Enriquecer con saldo disponible desde bd_financiera
        FinancieroDAO finDAO = new FinancieroDAO();
        for (Alumno a : lista) {
            a.setSaldoDisponible(finDAO.obtenerSaldoAlumno(a.getIdAlumno()));
        }
        return lista;
    }

    public Alumno buscarPorId(int idAlumno) throws SQLException {
        String sql = "SELECT * FROM v_alumnos_detalle WHERE id_alumno = ?";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAlumno);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Alumno a = mapearAlumno(rs);
                    a.setSaldoDisponible(new FinancieroDAO().obtenerSaldoAlumno(idAlumno));
                    return a;
                }
            }
        }
        return null;
    }

    private Alumno mapearAlumno(ResultSet rs) throws SQLException {
        Alumno a = new Alumno();
        a.setIdAlumno(rs.getInt("id_alumno"));
        a.setMatricula(rs.getString("matricula"));
        a.setNombre(rs.getString("nombre"));
        a.setApellidoPaterno(rs.getString("apellido_paterno"));
        a.setApellidoMaterno(rs.getString("apellido_materno"));
        a.setCurp(rs.getString("curp"));
        a.setCorreo(rs.getString("correo"));
        a.setTelefono(rs.getString("telefono"));
        Date fn = rs.getDate("fecha_nacimiento");
        if (fn != null) a.setFechaNacimiento(fn.toLocalDate());
        a.setIdCarrera(rs.getInt("id_carrera"));
        a.setNombreCarrera(rs.getString("nombre_carrera"));
        a.setSemestre(rs.getInt("semestre"));
        a.setEstatusAcademico(rs.getString("estatus_academico"));
        a.setIdCentro(rs.getInt("id_centro"));
        a.setNombreCentro(rs.getString("nombre_centro"));
        a.setRutaLogoCentro(rs.getString("ruta_logo"));
        return a;
    }

    public int registrarAlumnoCompleto(Alumno a, String username, String passwordPlano, BigDecimal saldoInicial) throws SQLException {
        int idPersona;
        try (Connection conn = ConexionAcademica.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sqlPersona = "INSERT INTO persona(nombre, apellido_paterno, apellido_materno, curp, correo, telefono, fecha_nacimiento) " +
                                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, a.getNombre());
                    ps.setString(2, a.getApellidoPaterno());
                    ps.setString(3, a.getApellidoMaterno());
                    ps.setString(4, a.getCurp());
                    ps.setString(5, a.getCorreo());
                    ps.setString(6, a.getTelefono());
                    ps.setDate(7, Date.valueOf(a.getFechaNacimiento()));
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        idPersona = rs.getInt(1);
                    }
                }

                String sqlAlumno = "INSERT INTO alumno(id_alumno, matricula, id_carrera, semestre, estatus_academico) " +
                                   "VALUES (?, ?, ?, ?, 'ACTIVO')";
                try (PreparedStatement ps = conn.prepareStatement(sqlAlumno)) {
                    ps.setInt(1, idPersona);
                    ps.setString(2, a.getMatricula());
                    ps.setInt(3, a.getIdCarrera());
                    ps.setInt(4, a.getSemestre());
                    ps.executeUpdate();
                }

                String salt = PasswordUtil.generarSalt();
                String hash = PasswordUtil.hashSha256(salt, passwordPlano);
                String sqlUser = "INSERT INTO usuario(id_persona, id_rol, username, password_hash, salt, activo) " +
                                 "VALUES (?, 3, ?, ?, ?, 1)";
                try (PreparedStatement ps = conn.prepareStatement(sqlUser)) {
                    ps.setInt(1, idPersona);
                    ps.setString(2, username);
                    ps.setString(3, hash);
                    ps.setString(4, salt);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }

        // Crear cuenta de saldo en bd_financiera
        String sqlCuenta = "INSERT INTO cuenta_alumno(id_alumno, saldo_disponible) VALUES (?, ?)";
        try (Connection connFin = ConexionFinanciera.getConnection();
             PreparedStatement psFin = connFin.prepareStatement(sqlCuenta)) {
            psFin.setInt(1, idPersona);
            psFin.setBigDecimal(2, saldoInicial != null ? saldoInicial : BigDecimal.ZERO);
            psFin.executeUpdate();
        }
        return idPersona;
    }

    public void actualizarAlumno(Alumno a) throws SQLException {
        try (Connection conn = ConexionAcademica.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sqlP = "UPDATE persona SET nombre=?, apellido_paterno=?, apellido_materno=?, curp=?, correo=?, telefono=?, fecha_nacimiento=? " +
                              "WHERE id_persona=?";
                try (PreparedStatement ps = conn.prepareStatement(sqlP)) {
                    ps.setString(1, a.getNombre());
                    ps.setString(2, a.getApellidoPaterno());
                    ps.setString(3, a.getApellidoMaterno());
                    ps.setString(4, a.getCurp());
                    ps.setString(5, a.getCorreo());
                    ps.setString(6, a.getTelefono());
                    ps.setDate(7, Date.valueOf(a.getFechaNacimiento()));
                    ps.setInt(8, a.getIdAlumno());
                    ps.executeUpdate();
                }

                String sqlA = "UPDATE alumno SET matricula=?, id_carrera=?, semestre=? WHERE id_alumno=?";
                try (PreparedStatement ps = conn.prepareStatement(sqlA)) {
                    ps.setString(1, a.getMatricula());
                    ps.setInt(2, a.getIdCarrera());
                    ps.setInt(3, a.getSemestre());
                    ps.setInt(4, a.getIdAlumno());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }
}
