package org.dao;

import org.model.Proveedor;

import java.util.List;
import java.util.Optional;

public interface ProveedorDAO {
    public void create(Proveedor proveedor);
    public List<Proveedor> getAll();
    public Optional<Proveedor> find(int id);
    public void update(Proveedor proveedor);
    public void delete(int id);
}
