/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package farmaciav2;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 *
 * @author ccerr
 */
public class Sucursal {
    private String nombre;
    private List<Producto> inventario = new ArrayList<>();

    public Sucursal(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() { return nombre; }

    public List<Producto> getInventario() { return inventario; }

    // Busca producto padre por código
    public Producto buscarProducto(String codigo) {
        for (Producto p : inventario) {
            if (p.codigo.equalsIgnoreCase(codigo)) return p;
        }
        return null;
    }

    // Agrega o suma cantidad a un producto padre (crea si no existe)
    public Producto agregarProductoPadre(String codigo, String nombre, int cantidad, Date fechaRegistro) {
        Producto p = buscarProducto(codigo);
        if (p == null) {
            p = new Producto(codigo, nombre, cantidad, fechaRegistro);
            inventario.add(p);
        } else {
            p.cantidad += cantidad;
        }
        return p;
    }

    // Busca un subproducto dentro de un padre (por tipoPresentacion + laboratorio)
    public Producto buscarSubproducto(Producto padre, String tipoPresentacion, String laboratorio) {
        if (padre == null) return null;
        for (Producto sub : padre.subProductos) {
            if (sub.tipoPresentacion != null && sub.laboratorio != null &&
                sub.tipoPresentacion.equalsIgnoreCase(tipoPresentacion) &&
                sub.laboratorio.equalsIgnoreCase(laboratorio)) {
                return sub;
            }
        }
        return null;
    }

    // Agrega un subproducto al padre (crea padre si es necesario)
    public Producto agregarSubproducto(String codigoPadre, String nombrePadre,
                                       String laboratorio, int cantidad, double precio,
                                       String tipoPresentacion, double cantidadPresentacion,
                                       Date fechaRegistro, Date fechaFabricacion, Date fechaVencimiento) {
        Producto padre = buscarProducto(codigoPadre);
        if (padre == null) {
            padre = agregarProductoPadre(codigoPadre, nombrePadre, 0, fechaRegistro);
        }
        // Si subproducto ya existe (mismo laboratorio + presentación) suma cantidad
        Producto existente = buscarSubproducto(padre, tipoPresentacion, laboratorio);
        if (existente != null) {
            existente.cantidad += cantidad;
            return existente;
        } else {
            Producto sub = new Producto(laboratorio, cantidad, precio, tipoPresentacion,
                                        cantidadPresentacion, fechaRegistro, fechaFabricacion, fechaVencimiento);
            padre.subProductos.add(sub);
            return sub;
        }
    }

    // Resta cantidad de un subproducto en el padre (devuelve true si se pudo restar)
    public boolean restarSubproducto(String codigoPadre, String tipoPresentacion, String laboratorio, int cantidad) {
        Producto padre = buscarProducto(codigoPadre);
        if (padre == null) return false;
        Producto sub = buscarSubproducto(padre, tipoPresentacion, laboratorio);
        if (sub == null || sub.cantidad < cantidad) return false;
        sub.cantidad -= cantidad;
        return true;
    }

    // Devuelve representación textual del inventario (útil para mostrar)
    public String mostrarInventario() {
        StringBuilder sb = new StringBuilder();
        sb.append("Inventario ").append(nombre).append(":\n");
        for (Producto p : inventario) {
            sb.append(p.codigo).append(" - ").append(p.nombre).append(" | Total padre: ").append(p.cantidad).append("\n");
            for (Producto sub : p.subProductos) {
                sb.append("    -> ").append(sub.tipoPresentacion)
                  .append(" | Lab: ").append(sub.laboratorio)
                  .append(" | Cant: ").append(sub.cantidad)
                  .append(" | Precio: ").append(sub.precio)
                  .append("\n");
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return nombre;
    }
}