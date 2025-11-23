package org.dao;

import org.model.Categorias;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.dao.AbstractDAOImpl.closeDb;
import static org.dao.AbstractDAOImpl.connectDB;

public class CategoriasDAOImpl implements CategoriasDAO{

    @Override
    public void create(Categorias categorias) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        ResultSet rsGenkeys = null;

        try{
            conn = connectDB();

            ps = conn.prepareStatement("INSERT INTO categorias (nombre) VALUES (?)", Statement.RETURN_GENERATED_KEYS);

            int idx = 1;
            ps.setString(idx++, categorias.getNombre());
            ps.setString(idx++, categorias.getDescripcion());

            int rows  = ps.executeUpdate();

            if(rows == 0)System.out.println("");

            rsGenkeys = ps.getGeneratedKeys();
            if(rsGenkeys.next()) categorias.setIdCategoria(rsGenkeys.getInt(1));

        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }finally {
            closeDb(conn, ps, rs);
        }
    }

    @Override
    public List<Categorias> getAll() {

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        List<Categorias> categorias = new ArrayList<>();

        try {
            conn = connectDB();

            ps = conn.prepareStatement("SELECT * FROM categorias");

            rs = ps.executeQuery();

            while (rs.next()) {
                Categorias categoria = new Categorias();
                int idx = 1;
                categoria.setIdCategoria(rs.getInt(idx++));
                categoria.setNombre(rs.getString(idx++));
                categoria.setDescripcion(rs.getString(idx++));

                categorias.add(categoria);
            }

        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }finally {
            closeDb(conn,ps,rs);
        }

        return categorias;

    }

    @Override
    public Optional<Categorias> find(int id) {

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        Optional<Categorias> categorias = Optional.empty();

        try{
            conn = connectDB();
            ps = conn.prepareStatement("SELECT * FROM categorias WHERE idCategoria = ?");

            int idx = 1;
            ps.setInt(idx++, id);

            rs = ps.executeQuery();

            if (rs.next()) {
                Categorias categoria = new Categorias();
                idx = 1;
                categoria.setIdCategoria(rs.getInt(idx++));
                categoria.setNombre(rs.getString(idx++));
                categoria.setDescripcion(rs.getString(idx++));

                return Optional.of(categoria);
            }
        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }finally {
            closeDb(conn,ps,rs);
        }
        return Optional.empty();
    }

    @Override
    public void update(Categorias categorias) {

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try{
            conn = connectDB();

            ps = conn.prepareStatement("UPDATE categorias SET nombre = ?, descripcion = ? WHERE idCategoria = ?");

            int idx = 1;
            ps.setString(idx++, categorias.getNombre());
            ps.setInt(idx++,categorias.getIdCategoria());
            ps.setString(idx++, categorias.getDescripcion());

            int rows  = ps.executeUpdate();

            if(rows == 0)System.out.println("");


        } catch (SQLException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }finally {
            closeDb(conn,ps,rs);
        }
    }

    @Override
    public void delete(int idCategoria) {

    }
}
