/*
 * Clase: ExportarJSON
 * Autor: PC de ASTRID PEREZ
 * Descripción: Esta clase se encarga de exportar la información completa del inventario
 * de la farmacia junto con los bloques de la blockchain (incluyendo el bloque génesis)
 * a un archivo en formato JSON.
 */

package farmaciav2;

import farmaciav2.blockchain.Block;
import farmaciav2.blockchain.BlockChain;
import farmaciav2.blockchain.Transaction;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

public class ExportarJSON {

    // Método principal para guardar el inventario y la blockchain en formato JSON
    public static void guardarInventario(FarmaciasV2 farmacias, BlockChain blockchain) {
        try {
            // Cuadro de diálogo para elegir dónde guardar el archivo JSON
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Guardar inventario con bloque génesis");
            int userSelection = fileChooser.showSaveDialog(null);
            if (userSelection != JFileChooser.APPROVE_OPTION) return; // si el usuario cancela

            // Ruta del archivo seleccionado
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.endsWith(".json")) filePath += ".json"; // agregar extensión si no está

            // Formato de fecha en estilo ISO
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
            StringBuilder json = new StringBuilder();
            json.append("[\n"); // inicio del arreglo JSON

            // Recorre todos los bloques en la blockchain
            for (int i = 0; i < blockchain.getBlocks().size(); i++) {
                Block b = blockchain.getBlocks().get(i);
                String prevHash = (i == 0) ? "0" : blockchain.getBlocks().get(i - 1).getHash(); // hash previo

                json.append("  {\n");
                json.append("    \"index\": ").append(b.getIndex()).append(",\n"); // índice del bloque
                json.append("    \"timestamp\": \"").append(sdf.format(new Date(b.getTimeStamp()))).append("\",\n"); // fecha
                json.append("    \"hashBlockchain\": \"").append(b.getHash()).append("\",\n"); // hash del bloque
                json.append("    \"prevHashBlockchain\": \"").append(prevHash).append("\",\n"); // hash anterior

                // ====================== TRANSACCIONES ======================
                if (!b.getTransactions().isEmpty()) {
                    json.append("    \"transacciones\": [\n");
                    for (Transaction t : b.getTransactions()) {
                        json.append("      {\n");
                        json.append("        \"tipo\": \"").append(t.getTipo()).append("\",\n"); // tipo de transacción
                        json.append("        \"detalle\": \"").append(t.getDetalle()).append("\"\n"); // detalle
                        json.append("      },\n");
                    }
                    // Quitar la última coma sobrante
                    json.setLength(json.length() - 2);
                    json.append("\n    ]");
                }

                // ====================== INVENTARIO ======================
                // Si es el último bloque, se guarda la información de la farmacia
                if (i == blockchain.getBlocks().size() - 1 && farmacias != null) {
                    json.append(",\n    \"farmacia\": {\n");
                    json.append("      \"nombre\": \"").append(farmacias.getNombre()).append("\",\n");
                    json.append("      \"inventario\": [\n");

                    // Recorre todos los productos del inventario
                    for (Producto p : farmacias.inventario) {
                        json.append("        {\n");
                        json.append("          \"codigo\": \"").append(p.codigo).append("\",\n");
                        json.append("          \"nombre\": \"").append(p.nombre).append("\",\n");
                        json.append("          \"cantidadTotal\": ").append(p.cantidad).append(",\n");
                        json.append("          \"subproductos\": [\n");

                        // Recorre los subproductos (presentaciones del producto)
                        for (Producto sub : p.subProductos) {
                            json.append("            {\n");
                            json.append("              \"laboratorio\": \"").append(sub.laboratorio).append("\",\n");
                            json.append("              \"cantidad\": ").append(sub.cantidad).append(",\n");
                            json.append("              \"precio\": ").append(sub.precio).append(",\n");
                            json.append("              \"tipoPresentacion\": \"").append(sub.tipoPresentacion).append("\",\n");
                            json.append("              \"cantidadPresentacion\": ").append(sub.cantidadPresentacion).append(",\n");
                            json.append("              \"fechaRegistro\": \"").append(sdf.format(sub.fechaRegistro)).append("\",\n");
                            json.append("              \"fechaFabricacion\": \"").append(sdf.format(sub.fechaFabricacion)).append("\",\n");
                            json.append("              \"fechaVencimiento\": \"").append(sdf.format(sub.fechaVencimiento)).append("\"\n");
                            json.append("            },\n");
                        }

                        // Quita la última coma de los subproductos
                        if (!p.subProductos.isEmpty()) json.setLength(json.length() - 2);
                        json.append("\n          ]\n"); // cierra subproductos
                        json.append("        },\n");
                    }

                    // Quita la última coma del inventario
                    if (!farmacias.inventario.isEmpty()) json.setLength(json.length() - 2);
                    json.append("\n      ]\n"); // cierra inventario
                    json.append("    }\n"); // cierra farmacia
                } else {
                    json.append("\n");
                }

                json.append("  },\n"); // cierra bloque
            }

            // Quita la última coma sobrante del arreglo principal
            if (json.charAt(json.length() - 2) == ',') {
                json.setLength(json.length() - 2);
                json.append("\n");
            }

            json.append("]"); // cierre final del JSON

            // ====================== GUARDAR ARCHIVO ======================
            try (FileWriter writer = new FileWriter(filePath)) {
                writer.write(json.toString()); // escribe el JSON al archivo
            }

            JOptionPane.showMessageDialog(null, "Inventario + Blockchain guardado correctamente incluyendo bloque génesis.");

        } catch (Exception e) {
            // Manejo de errores al guardar
            JOptionPane.showMessageDialog(null, "Error al guardar JSON: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
