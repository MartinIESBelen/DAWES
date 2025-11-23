package org.model;

import java.util.Date;

public class Pedidos {

    private int idPedido;
    private int idCliente;
    private String estado;

    public int getIdPedido() {return idPedido;}
    public void setIdPedido(int idPedido) {this.idPedido = idPedido;}

    public int getIdCliente() {return idCliente;}
    public void setIdCliente(int idCliente) {this.idCliente = idCliente;}

    public String getEstado() {return estado;}
    public void setEstado(String estado) {this.estado = estado;}
}
