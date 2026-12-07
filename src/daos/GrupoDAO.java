package daos;

import conexion.ConexionAcademica;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelos.Grupo;

public class GrupoDAO {

    public List<Grupo> listarTodos() throws SQLException {
        List<Grupo> lista = new ArrayList<>();
        String sql = "SELECT g.id_grupo, g.clave_grupo, g.id_carrera, c.nombre_carrera, g.semestre, g.aula, g.cupo_maximo " +
                     "FROM grupo g JOIN carrera c ON c.id_carrera = g.id_carrera " +
                     "ORDER BY g.id_grupo";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Grupo g = new Grupo();
                g.setIdGrupo(rs.getInt("id_grupo"));
                g.setClaveGrupo(rs.getString("clave_grupo"));
                g.setIdCarrera(rs.getInt("id_carrera"));
                g.setNombreCarrera(rs.getString("nombre_carrera"));
                g.setSemestre(rs.getInt("semestre"));
                g.setAula(rs.getString("aula"));
                g.setCupoMaximo(rs.getInt("cupo_maximo"));
                lista.add(g);
            }
        }
        return lista;
    }

    public void insertar(Grupo g) throws SQLException {
        String sql = "INSERT INTO grupo(clave_grupo, id_carrera, semestre, aula, cupo_maximo) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, g.getClaveGrupo());
            ps.setInt(2, g.getIdCarrera());
            ps.setInt(3, g.getSemestre());
            ps.setString(4, g.getAula());
            ps.setInt(5, g.getCupoMaximo());
            ps.executeUpdate();
        }
    }

    public void eliminar(int idGrupo) throws SQLException {
        String sql = "DELETE FROM grupo WHERE id_grupo = ?";
        try (Connection conn = ConexionAcademica.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGrupo);
            ps.executeUpdate();
        }
    }
}
