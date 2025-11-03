package pe.edu.upeu.sysventas.DAO;

import pe.edu.upeu.sysventas.db.Conexion;
import pe.edu.upeu.sysventas.model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientesDAO {

    private static final String SQL_CHECK_DNI =
            "SELECT COUNT(*) FROM clientes WHERE dni = ?";
    private static final String SQL_INSERT =
            "INSERT INTO clientes(nombre, apellidos, direccion, dni, telefono) VALUES(?,?,?,?,?)";

    public List<Cliente> listar() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes"; // Nombre de tu tabla en SQLite
        try (Connection con = Conexion.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Cliente c = new Cliente();
                c.setId(rs.getLong("id"));
                c.setNombre(rs.getString("nombre"));
                c.setApellidos(rs.getString("apellidos"));
                c.setDireccion(rs.getString("direccion"));
                c.setDni(rs.getString("dni"));
                c.setTelefono(rs.getString("telefono"));
                lista.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Inserta un cliente sólo si el DNI no está ya registrado.
     * @param cliente Cliente a insertar
     * @return true si se insertó, false si no se insertó porque el DNI ya existe
     * @throws SQLException si hay error de base de datos
     */
    public boolean insertar(Cliente cliente) throws SQLException {
        try (Connection con = Conexion.getConexion();
             PreparedStatement psCheck = con.prepareStatement(SQL_CHECK_DNI);
             PreparedStatement psInsert = con.prepareStatement(SQL_INSERT)) {

            // Verificar DNI
            psCheck.setString(1, cliente.getDni());
            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return false;  // DNI ya registrado
                }
            }

            // Insertar
            psInsert.setString(1, cliente.getNombre());
            psInsert.setString(2, cliente.getApellidos());
            psInsert.setString(3, cliente.getDireccion());
            psInsert.setString(4, cliente.getDni());
            psInsert.setString(5, cliente.getTelefono());
            psInsert.executeUpdate();
            return true;
        }
    }

    public void actualizar(Cliente cliente) {
        String sql = "UPDATE clientes SET nombre=?, apellidos=?, direccion=?, dni=?, telefono=? WHERE id=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getApellidos());
            ps.setString(3, cliente.getDireccion());
            ps.setString(4, cliente.getDni());
            ps.setString(5, cliente.getTelefono());
            ps.setLong(6, cliente.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void eliminar(long id) {
        String sql = "DELETE FROM clientes WHERE id=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
