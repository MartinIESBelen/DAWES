package org.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.model.Proveedor;

public class ProveedorDAOImpl extends AbstractDAOImpl implements ProveedorDAO {

    @Override
    public synchronized void create(Proveedor proveedor) {

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        ResultSet rsGenKeys = null;

        try {
            conn = connectDB();

            ps = conn.prepareStatement(
                    "INSERT INTO proveedores (nombre) VALUES (?)",
                    Statement.RETURN_GENERATED_KEYS
            );

            int idx = 1;
            ps.setString(idx++, proveedor.getNombre());

            int rows = ps.executeUpdate();
            if (rows == 0)
                System.out.println("INSERT de proveedor con 0 filas insertadas.");

            rsGenKeys = ps.getGeneratedKeys();
            if (rsGenKeys.next())
                proveedor.setIdProveedor(rsGenKeys.getInt(1));

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            closeDb(conn, ps, rs);
        }
    }

    @Override
    public List<Proveedor> getAll() {

        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;

        List<Proveedor> listProv = new ArrayList<>();

        try {
            conn = connectDB();

            st = conn.createStatement();
            rs = st.executeQuery("SELECT * FROM proveedores");

            while (rs.next()) {
                Proveedor prov = new Proveedor();
                int idx = 1;
                prov.setIdProveedor(rs.getInt(idx++));
                prov.setNombre(rs.getString(idx));

                listProv.add(prov);
            }

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            closeDb(conn, st, rs);
        }

        return listProv;
    }

    @Override
    public Optional<Proveedor> find(int id) {

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = connectDB();

            ps = conn.prepareStatement(
                    "SELECT * FROM proveedores WHERE idProveedor = ?"
            );

            int idx = 1;
            ps.setInt(idx, id);

            rs = ps.executeQuery();

            if (rs.next()) {
                Proveedor prov = new Proveedor();
                idx = 1;
                prov.setIdProveedor(rs.getInt(idx++));
                prov.setNombre(rs.getString(idx));

                return Optional.of(prov);
            }

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            closeDb(conn, ps, rs);
        }

        return Optional.empty();
    }


    @Override
    public void update(Proveedor proveedor) {

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = connectDB();

            ps = conn.prepareStatement(
                    "UPDATE proveedores SET nombre = ? WHERE idProveedor = ?"
            );

            int idx = 1;
            ps.setString(idx++, proveedor.getNombre());
            ps.setInt(idx, proveedor.getIdProveedor());

            int rows = ps.executeUpdate();

            if (rows == 0)
                System.out.println("Update de proveedor con 0 registros actualizados.");

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            closeDb(conn, ps, rs);
        }
    }

    @Override
    public void delete(int id) {

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = connectDB();

            ps = conn.prepareStatement(
                    "DELETE FROM proveedores WHERE idProveedor = ?"
            );

            int idx = 1;
            ps.setInt(idx, id);

            int rows = ps.executeUpdate();

            if (rows == 0)
                System.out.println("Delete de proveedor con 0 registros eliminados.");

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            closeDb(conn, ps, rs);
        }
    }

}
