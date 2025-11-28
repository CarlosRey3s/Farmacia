package farmaciav2;

import java.util.ArrayList;
import java.util.Date;

public class FarmaciasV2 {

    public ArrayList<Producto> inventario;
    private String nombre;
    private ArrayList<FarmaciasV2> sucursales;

    // Lista global de todas las farmacias (incluye sucursales)
    private static ArrayList<FarmaciasV2> todasFarmacias = new ArrayList<>();

    public FarmaciasV2(String nombre) {
        this.nombre = nombre;
        this.inventario = new ArrayList<>();
        this.sucursales = new ArrayList<>();
        // Registrar esta farmacia en la lista global
        todasFarmacias.add(this);
    }

    // ===============================
    // GESTIÓN DE INVENTARIO
    // ===============================

    public void agregarProductoPadre(String codigo, String nombre, int cantidad, Date fechaRegistro) {
        Producto p = new Producto(codigo, nombre, cantidad, fechaRegistro);
        inventario.add(p);
    }

    public Producto buscarProducto(String codigo) {
        for (Producto p : inventario) {
            if (p.codigo.equalsIgnoreCase(codigo)) return p;
        }
        return null;
    }

    public boolean agregarSubProducto(String codigoPadre, String laboratorio,
                                     int cantidad, double precio,
                                     String tipoPresentacion, double cantidadPresentacion,
                                     Date fechaRegistro, Date fechaFabricacion, Date fechaVencimiento) {
        Producto padre = buscarProducto(codigoPadre);
        if (padre != null) {
            int totalSub = 0;
            for (Producto sub : padre.subProductos) {
                if (sub.tipoPresentacion.equalsIgnoreCase(tipoPresentacion)) totalSub += sub.cantidad;
            }
            if (totalSub + cantidad > padre.cantidad) return false;

            for (Producto sub : padre.subProductos) {
                if (sub.tipoPresentacion.equalsIgnoreCase(tipoPresentacion) &&
                    sub.laboratorio.equalsIgnoreCase(laboratorio)) {
                    sub.cantidad += cantidad;
                    return true;
                }
            }

            Producto hijo = new Producto(laboratorio, cantidad, precio, tipoPresentacion,
                                        cantidadPresentacion, fechaRegistro, fechaFabricacion, fechaVencimiento);
            padre.subProductos.add(hijo);
            return true;
        }
        return false;
    }

    // ===============================
    // GESTIÓN DE SUCURSALES
    // ===============================

    public FarmaciasV2 getSucursalPorNombre(String nombreSucursal) {
        for (FarmaciasV2 suc : sucursales) {
            if (suc.getNombre().equalsIgnoreCase(nombreSucursal)) {
                return suc;
            }
        }
        return null;
    }

    public void agregarSucursal(FarmaciasV2 sucursal) {
        sucursales.add(sucursal);
        // Registrar sucursal también en la lista global
        if (!todasFarmacias.contains(sucursal)) {
            todasFarmacias.add(sucursal);
        }
    }

    // Devuelve todas las farmacias registradas
    public static ArrayList<FarmaciasV2> getTodasSucursales() {
        return new ArrayList<>(todasFarmacias);
    }

    // ===============================
    // MOSTRAR INVENTARIO
    // ===============================

    public String mostrarInventario() {
        StringBuilder sb = new StringBuilder();
        sb.append("Inventario de la farmacia ").append(nombre).append(":\n");

        for (Producto p : inventario) {
            sb.append("\n--- ").append(p.nombre)
              .append(" (").append(p.codigo).append(")")
              .append(" | Cantidad: ").append(p.cantidad)
              .append(" | Registrado: ").append(p.fechaRegistro)
              .append("\n");

            for (Producto sub : p.subProductos) {
                sb.append("    → Lab: ").append(sub.laboratorio)
                  .append(" | Cantidad: ").append(sub.cantidad)
                  .append(" | Precio: $").append(sub.precio)
                  .append(" | Presentación: ").append(sub.tipoPresentacion)
                  .append(" (").append(sub.cantidadPresentacion)
                  .append(sub.tipoPresentacion.toLowerCase().contains("pastilla") ? " mg" : " ml").append(")")
                  .append(" | Fab: ").append(sub.fechaFabricacion)
                  .append(" | Vence: ").append(sub.fechaVencimiento)
                  .append(" | Registrado: ").append(sub.fechaRegistro)
                  .append("\n");
            }
        }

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
