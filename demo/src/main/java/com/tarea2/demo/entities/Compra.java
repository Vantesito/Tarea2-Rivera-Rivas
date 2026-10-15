package com.tarea2.demo.entities;

public class Compra {
    private int id;
    private String producto;
    private int monto;
    private String unidad;
    private String fecha;

    public Compra (int id, String nombreProducto, int monto, String unidad, String fecha){
        this.id = id;
        this.producto = nombreProducto;
        this.monto = monto;
        this.unidad = unidad;
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }
    public String getProducto() {
        return producto;
    }
    public double getMonto() {
        return monto;
    }
    public String getUnidad() {
        return unidad;
    }
    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }
    public void setId(int id) {
        this.id = id;
    }
    public void setMonto(int monto) {
        this.monto = monto;
    }
    public void setProducto(String nombreProducto) {
        this.producto = nombreProducto;
    }
    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }
}
