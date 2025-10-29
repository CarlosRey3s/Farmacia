/*
 * Clase: FarmaciasV2
 * Autor: PC de ASTRID PEREZ
 * Descripción: Representa una farmacia con su inventario de productos,
 * sus subproductos y la posibilidad de tener sucursales enlazadas.
 * También incluye métodos para gestionar productos, subproductos
 * e imprimir el inventario completo.
 */

package farmaciav2;

import java.util.ArrayList;
import java.util.Date;

public class FarmaciasV2 {
    
    // Lista principal del inventario (productos padres)
    public ArrayList<Producto> inventario;
    
    // Nombre de la farmacia
    private String nombre;
    
    // Lista de sucursales asociadas (estructura jerárquica tipo blockchain)
    private ArrayList<FarmaciasV2> sucursales;

    // Constructor: inicializa nombre, inventario y sucursales
    public FarmaciasV2(String nombre) {
        this.nombre = nombre;
        this.inventario = new ArrayList<>();
        this.sucursales = new ArrayList<>();
    }

    // ===============================
    // GESTIÓN DE INVENTARIO
    // ===============================

    // Agrega un nuevo producto principal al inventario
    public void agregarProductoPadre(String codigo, String nombre, int cantidad, Date fechaRegistro) {
        Producto p = new Producto(codigo, nombre, cantidad, fechaRegistro);
        inventario.add(p);
    }

    // Busca un producto principal por su código
    public Producto buscarProducto(String codigo) {
        for (Producto p : inventario) {
            if (p.codigo.equalsIgnoreCase(codigo)) return p;
        }
        return null; // si no lo encuentra, devuelve null
    }

    /*
     * Agrega un subproducto (una presentación o lote) al producto padre.
     * Verifica que la suma de cantidades no exceda la cantidad total del producto.
     * Si ya existe un subproducto con el mismo laboratorio y tipo de presentación,
     * simplemente actualiza la cantidad.
     */
    public boolean agregarSubProducto(String codigoPadre, String laboratorio,
                                     int cantidad, double precio,
                                     String tipoPresentacion, double cantidadPresentacion,
                                     Date fechaRegistro, Date fechaFabricacion, Date fechaVencimiento) {
        Producto padre = buscarProducto(codigoPadre); // busca el producto padre
        if (padre != null) {
            int totalSub = 0;
            // Calcula la cantidad total de subproductos del mismo tipo
            for (Producto sub : padre.subProductos) {
                if (sub.tipoPresentacion.equalsIgnoreCase(tipoPresentacion)) totalSub += sub.cantidad;
            }
            // Si supera la cantidad total permitida del producto padre, no se agrega
            if (totalSub + cantidad > padre.cantidad) return false;

            // Si ya existe el mismo laboratorio y tipo de presentación, se suma la cantidad
            for (Producto sub : padre.subProductos) {
                if (sub.tipoPresentacion.equalsIgnoreCase(tipoPresentacion) &&
                    sub.laboratorio.equalsIgnoreCase(laboratorio)) {
                    sub.cantidad += cantidad;
                    return true;
                }
            }

            // Si no existe, se crea un nuevo subproducto
            Producto hijo = new Producto(laboratorio, cantidad, precio, tipoPresentacion,
                                        cantidadPresentacion, fechaRegistro, fechaFabricacion, fechaVencimiento);
            padre.subProductos.add(hijo);
            return true;
        }
        return false; // producto padre no encontrado
    }
    
    // ===============================
    // GESTIÓN DE SUCURSALES
    // ===============================

    // Busca una sucursal por su nombre (no distingue mayúsculas/minúsculas)
    public FarmaciasV2 getSucursalPorNombre(String nombreSucursal) {
        for (FarmaciasV2 suc : sucursales) {
            if (suc.getNombre().equalsIgnoreCase(nombreSucursal)) {
                return suc;
            }
        }
        return null; // si no se encuentra
    }

    // Agrega una nueva sucursal a la lista
    public void agregarSucursal(FarmaciasV2 sucursal) {
        sucursales.add(sucursal);
    }

    // Devuelve una copia de la lista de sucursales para evitar modificaciones externas
    public ArrayList<FarmaciasV2> getSucursales() {
        return new ArrayList<>(sucursales);
    }

    // ===============================
    // MOSTRAR INVENTARIO
    // ===============================

    // Genera un texto con el inventario completo de la farmacia y sus sucursales
    public String mostrarInventario() {
        StringBuilder sb = new StringBuilder();
        sb.append("Inventario de la farmacia ").append(nombre).append(":\n");

        // Recorre todos los productos principales
        for (Producto p : inventario) {
            sb.append("\n--- ").append(p.nombre)
              .append(" (").append(p.codigo).append(")")
              .append(" | Cantidad: ").append(p.cantidad)
              .append(" | Registrado: ").append(p.fechaRegistro)
              .append("\n");

            // Recorre los subproductos del producto
            for (Producto sub : p.subProductos) {
                sb.append("    → Lab: ").append(sub.laboratorio)
                  .append(" | Cantidad: ").append(sub.cantidad)
                  .append(" | Precio: $").append(sub.precio)
                  .append(" | Presentación: ").append(sub.tipoPresentacion)
                  .append(" (").append(sub.cantidadPresentacion)
                  // Muestra mg o ml según el tipo de presentación
                  .append(sub.tipoPresentacion.toLowerCase().contains("pastilla") ? " mg" : " ml").append(")")
                  .append(" | Fab: ").append(sub.fechaFabricacion)
                  .append(" | Vence: ").append(sub.fechaVencimiento)
                  .append(" | Registrado: ").append(sub.fechaRegistro)
                  .append("\n");
            }
        }

        // Muestra el inventario de cada sucursal (recursivamente)
        for (FarmaciasV2 sucursal : sucursales) {
            sb.append("\n--- Sucursal: ").append(sucursal.getNombre()).append(" ---\n");
            sb.append(sucursal.mostrarInventario());
        }

        return sb.toString();
    }

    // ===============================
    // GETTERS
    // ===============================

    public String getNombre() {
        return nombre;
    }
}
