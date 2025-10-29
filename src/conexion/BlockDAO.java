/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package conexion;
import farmaciav2.blockchain.Block;
import farmaciav2.blockchain.SHA256;
import farmaciav2.blockchain.Transaction;
import java.sql.*;
import java.util.ArrayList;


/**
 *
 * @author ccerr
 */
public class BlockDAO {
  // -------------------
    // Insertar un bloque en la base de datos
    // -------------------
 public void insertarBloque(Block block) {
    String sqlBloque = "INSERT INTO bloques (indice, nonce, hash, hashprevio, timestamp) VALUES (?, ?, ?, ?, ?) RETURNING id";
    String sqlTransaccion = "INSERT INTO transacciones (bloque_id, tipo, detalle) VALUES (?, ?, ?)";

    try (Connection conexion = Conexion.conectar();
         PreparedStatement psBloque = conexion.prepareStatement(sqlBloque);
         PreparedStatement psTransaccion = conexion.prepareStatement(sqlTransaccion)) {

        // 1️⃣ Insertar bloque
        psBloque.setInt(1, block.getIndex());
        psBloque.setLong(2, block.getNonce());
        psBloque.setString(3, block.getHash());
        psBloque.setString(4, block.getPreviousHash());
        psBloque.setTimestamp(5, new java.sql.Timestamp(block.getTimeStamp()));

        // Ejecutar y recuperar ID generado
        ResultSet rs = psBloque.executeQuery();
        int bloqueId = -1;
        if (rs.next()) {
            bloqueId = rs.getInt(1);
        }

        System.out.println("✅ Bloque #" + block.getIndex() + " insertado correctamente en la BD con ID: " + bloqueId);

        // 2️⃣ Insertar transacciones del bloque
        for (Transaction t : block.getTransactions()) {
            psTransaccion.setInt(1, bloqueId);
            psTransaccion.setString(2, t.getTipo());
            psTransaccion.setString(3, t.getDetalle());
            psTransaccion.addBatch();
        }

        psTransaccion.executeBatch(); // Ejecutar todas las transacciones
        System.out.println("✅ Transacciones del bloque insertadas correctamente en la BD.");

    } catch (SQLException e) {
        System.err.println("❌ Error al insertar bloque o transacciones: " + e.getMessage());
        e.printStackTrace();
    }
}

    
    
    // -------------------
    // Obtener todos los bloques
    // -------------------
    public ArrayList<Block> obtenerTodos() {
        ArrayList<Block> bloques = new ArrayList<>();
        String sql = "SELECT * FROM Bloques ORDER BY indice ASC";

        try (Connection conn = Conexion.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Block bloque = new Block(
                        rs.getInt("indice"),
                        rs.getString("hashPrevio")
                );

                bloque.setNonce(rs.getInt("nonce"));
                bloque.setHash(rs.getString("hash"));
                bloque.setTimeStamp(rs.getTimestamp("timestamp").getTime());

                bloques.add(bloque);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al obtener los bloques:");
            e.printStackTrace();
        }

        return bloques;
    }

    // -------------------
    // Obtener el último bloque de la base de datos
    // -------------------
  
     // -------------------
    // Obtener el bloque por indice
    // -------------------
    public Block obtenerPorIndice(int indice) {
    String sql = "SELECT * FROM bloques WHERE indice = ?";
    Block bloque = null;

    try (Connection conn = Conexion.conectar();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, indice);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            bloque = new Block(
                rs.getInt("indice"),
                rs.getString("hashprevio")
            );
            bloque.setNonce(rs.getInt("nonce"));
            bloque.setHash(rs.getString("hash"));
            bloque.setTimeStamp(rs.getTimestamp("timestamp").getTime());
        }

    } catch (SQLException e) {
        System.err.println("❌ Error al obtener el bloque por índice:");
        e.printStackTrace();
    }

    return bloque;
}

     // -------------------
    // Validar Cadena de Bloques
    // -------------------
    
  public boolean validarBlockchain() {
    String sqlBloques = "SELECT * FROM bloques ORDER BY indice ASC";
    String sqlTransacciones = "SELECT id, tipo, detalle FROM transacciones WHERE bloque_id = ? ORDER BY id ASC";
    ArrayList<Block> bloques = new ArrayList<>();

    try (Connection conn = Conexion.conectar();
         PreparedStatement psBloques = conn.prepareStatement(sqlBloques);
         ResultSet rsBloques = psBloques.executeQuery()) {

        System.out.println("Iniciando validación de blockchain...");

        // 1️⃣ Cargar todos los bloques
        while (rsBloques.next()) {
            Block bloque = new Block(rsBloques.getInt("indice"), rsBloques.getString("hashprevio"));
            
            bloque.setNonce(rsBloques.getInt("nonce"));
            bloque.setHash(rsBloques.getString("hash"));
            bloque.setTimeStamp(rsBloques.getTimestamp("timestamp").getTime());

            int bloqueId = rsBloques.getInt("id");

            // 2️⃣ Cargar transacciones de manera determinista
            ArrayList<Transaction> transacciones = new ArrayList<>();
            try (PreparedStatement psTrans = conn.prepareStatement(sqlTransacciones)) {
                psTrans.setInt(1, bloqueId);
                try (ResultSet rsTrans = psTrans.executeQuery()) {
                    while (rsTrans.next()) {
                        int idTrans = rsTrans.getInt("id");
                        String tipo = rsTrans.getString("tipo");
                        String detalle = rsTrans.getString("detalle");
                        transacciones.add(new Transaction(idTrans, tipo, detalle));
                    }
                }
            }

            bloque.setTransactions(transacciones);
            bloques.add(bloque);

            System.out.println("Bloque #" + bloque.getIndex() + " cargado con " + transacciones.size() + " transacciones.");
            System.out.println("DEBUG Bloque #" + bloque.getIndex() +
                               " - Hash almacenado: " + bloque.getHash() +
                               " - Hash recalculado: " + bloque.calculateHash());
        }

        // 3️⃣ Validar integridad de cada bloque
        for (int i = 0; i < bloques.size(); i++) {
            Block actual = bloques.get(i);
            String hashRecalculado = actual.calculateHash();

            // a) Verificar hash
            if (!hashRecalculado.equals(actual.getHash())) {
                System.out.println("Bloque #" + actual.getIndex() + " alterado. Hash no coincide.");
                return false;
            } else {
                System.out.println("Bloque #" + actual.getIndex() + " hash válido.");
            }

            // b) Verificar enlace con bloque anterior
            if (i > 0) {
                Block anterior = bloques.get(i - 1);
                if (!actual.getPreviousHash().equals(anterior.getHash())) {
                    System.out.println("Bloque #" + actual.getIndex() + " roto. Hash previo no coincide.");
                    return false;
                } else {
                    System.out.println("Bloque #" + actual.getIndex() + " enlace con bloque anterior válido.");
                }
            }
        }

    } catch (SQLException e) {
        System.out.println("Error al validar blockchain: " + e.getMessage());
        return false;
    }

    System.out.println("Blockchain validada correctamente.");
    return true;
}




}