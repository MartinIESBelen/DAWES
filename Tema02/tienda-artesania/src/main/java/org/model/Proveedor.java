package org.model;

public class Proveedor {

    private int idProveedor;
    private String nombre;
    private String email;
    private String telefono;
    private String direccion;


    public int getIdProveedor() {return idProveedor;}

    public void setIdProveedor(int idProveedor) {this.idProveedor = idProveedor;}

    public String getNombre() {return nombre;}

    public void setNombre(String nombre) {this.nombre = nombre;}

    public String getEmail() {return email;}

    public void setEmail(String email) {this.email = email;}

    public String getTelefono() {return telefono;}

    public void setTelefono(String telefono) {this.telefono = telefono;}

    public String getDireccion() {return direccion;}

    public void setDireccion(String direccion) {this.direccion = direccion;}

    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Proveedor that = (Proveedor) o;

        if (idProveedor != that.idProveedor) return false;
        if (nombre != null ? !nombre.equals(that.nombre) : that.nombre != null) return false;

        return true;
    }

}
