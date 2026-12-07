package daos;

import conexion.ConexionAcademica;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import modelos.Docente;
import seguridad.PasswordUtil;

public class DocenteDAO {

    public List<Docente> listarTodos() throws SQLException {
        List<Docente> lista = new ArrayList<>();
        String sql = "SELECT d.id_docente, d.id_centro, cu.nombre_centro, cu.ruta_logo, " +
                     "d.numero_empleado, d.especialidad, d.estatus_laboral, " +
                     "p.nombre, p.apellido_paterno, p.apellido_materno, p.curp, p.correo, p.telefono, p.fecha_nacimiento " +
                     "FROM docente d " +
                     "JOIN persona p ON p.id_persona = d.id_docente " +
                     "JOIN centro_universitario cu ON cu.id_centro = d.id_centro " +
                     "ORDER BY d.id_docente";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearDocente(rs));
            }
        }
        return lista;
    }

    public Docente buscarPorId(int idDocente) throws SQLException {
        String sql = "SELECT d.id_docente, d.id_centro, cu.nombre_centro, cu.ruta_logo, " +
                     "d.numero_empleado, d.especialidad, d.estatus_laboral, " +
                     "p.nombre, p.apellido_paterno, p.apellido_materno, p.curp, p.correo, p.telefono, p.fecha_nacimiento " +
                     "FROM docente d " +
                     "JOIN persona p ON p.id_persona = d.id_docente " +
                     "JOIN centro_universitario cu ON cu.id_centro = d.id_centro " +
                     "WHERE d.id_docente = ?";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDocente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearDocente(rs);
                }
            }
        }
        return null;
    }

    private Docente mapearDocente(ResultSet rs) throws SQLException {
        Docente d = new Docente();
        d.setIdDocente(rs.getInt("id_docente"));
        d.setIdCentro(rs.getInt("id_centro"));
        d.setNombreCentro(rs.getString("nombre_centro"));
        d.setRutaLogoCentro(rs.getString("ruta_logo"));
        d.setNumeroEmpleado(rs.getString("numero_empleado"));
        d.setEspecialidad(rs.getString("especialidad"));
        d.setEstatusLaboral(rs.getString("estatus_laboral"));
        d.setNombre(rs.getString("nombre"));
        d.setApellidoPaterno(rs.getString("apellido_paterno"));
        d.setApellidoMaterno(rs.getString("apellido_materno"));
        d.setCurp(rs.getString("curp"));
        d.setCorreo(rs.getString("correo"));
        d.setTelefono(rs.getString("telefono"));
        Date fn = rs.getDate("fecha_nacimiento");
        if (fn != null) d.setFechaNacimiento(fn.toLocalDate());
        return d;
    }

    public int registrarDocenteCompleto(Docente d, String username, String passwordPlano) throws SQLException {
        int idPersona;
        try (Connection conn = ConexionAcademica.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sqlPersona = "INSERT INTO persona(nombre, apellido_paterno, apellido_materno, curp, correo, telefono, fecha_nacimiento) " +
                                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, d.getNombre());
                    ps.setString(2, d.getApellidoPaterno());
                    ps.setString(3, d.getApellidoMaterno());
                    ps.setString(4, d.getCurp());
                    ps.setString(5, d.getCorreo());
                    ps.setString(6, d.getTelefono());
                    ps.setDate(7, Date.valueOf(d.getFechaNacimiento()));
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        idPersona = rs.getInt(1);
                    }
                }

                String sqlDoc = "INSERT INTO docente(id_docente, id_centro, numero_empleado, especialidad, estatus_laboral) " +
                                "VALUES (?, ?, ?, ?, 'ACTIVO')";
                try (PreparedStatement ps = conn.prepareStatement(sqlDoc)) {
                    ps.setInt(1, idPersona);
                    ps.setInt(2, d.getIdCentro());
                    ps.setString(3, d.getNumeroEmpleado());
                    ps.setString(4, d.getEspecialidad());
                    ps.executeUpdate();
                }

                String salt = PasswordUtil.generarSalt();
                String hash = PasswordUtil.hashSha256(salt, passwordPlano);
                String sqlUser = "INSERT INTO usuario(id_persona, id_rol, username, password_hash, salt, activo) " +
                                 "VALUES (?, 2, ?, ?, ?, 1)";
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
        return idPersona;
    }
}
