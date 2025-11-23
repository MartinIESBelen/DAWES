package org.dao;

import org.model.Categorias;

import java.util.List;
import java.util.Optional;

public interface CategoriasDAO {

public void create(Categorias categorias);
public List<Categorias> getAll();
public Optional<Categorias> find(int id);
public void update(Categorias categorias);
public void delete(int idCategoria);

}
