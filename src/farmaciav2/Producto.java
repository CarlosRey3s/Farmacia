/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package farmaciav2;

import java.util.ArrayList;
import java.util.Date;

/**
 *
 * @author PC de ASTRID PEREZ
 */
public class Producto {
    public String codigo;
    public String nombre;
    public int cantidad;             // cantidad total del padre
    public double precio;            // solo para subproductos
    public Date fechaRegistro;
    public Date fechaFabricacion;    // solo para subproductos
    public Date fechaVencimiento;    // solo para subproductos
    public String laboratorio;       // solo para subproductos
    public String tipoPresentacion;  // ej. Botella, Pastilla
    public double cantidadPresentacion; // ej. ml, gramos, unidades
    public ArrayList<Producto> subProductos;

    // Constructor para producto padre
    public Producto(String codigo, String nombre, int cantidad, Date fechaRegistro) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.fechaRegistro = fechaRegistro;
        this.subProductos = new ArrayList<>();
        this.laboratorio = null;
        this.tipoPresentacion = null;
        this.cantidadPresentacion = 0;
        this.precio = 0;
    }

    // Constructor para subproducto
    public Producto(String laboratorio,
                    int cantidad, double precio,
                    String tipoPresentacion, double cantidadPresentacion,
                    Date fechaRegistro, Date fechaFabricacion, Date fechaVencimiento) {
        this.laboratorio = laboratorio;
        this.cantidad = cantidad;
        this.precio = precio;
        this.tipoPresentacion = tipoPresentacion;
        this.cantidadPresentacion = cantidadPresentacion;
        this.fechaRegistro = fechaRegistro;
        this.fechaFabricacion = fechaFabricacion;
        this.fechaVencimiento = fechaVencimiento;
        this.subProductos = new ArrayList<>();
    }
}
