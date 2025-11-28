/*
 * Clase BlockChain: administra toda la cadena de bloques.
 * Autor: PC de ASTRID PEREZ
 * Cada bloque se enlaza con el anterior para garantizar la integridad de los datos.
 * Pertenece al paquete farmaciav2.blockchain.
 */
package farmaciav2.blockchain;


import conexion.BlockDAO;
import java.io.Serializable;

import java.util.ArrayList;


/**
 * Clase que define la estructura y funciones principales de una cadena de bloques.
 * Se encarga de crear, validar y mostrar los bloques.
 * Autor: PC
 */
public class BlockChain implements Serializable{
    
    private static final long serialVersionUID = 11;

    private ArrayList<Block> blocks; // Lista de bloques
    public int difficulty = 4;       // Dificultad de minado
   
   // private BlockDAO dao = new BlockDAO();
    private transient BlockDAO dao;
    // -------------------
    // Constructor
    // -------------------
    public BlockChain() {
        dao = new BlockDAO();
        // Cargar bloques desde la base de datos
        blocks = dao.obtenerTodos();

        // Si la BD está vacía, crear el bloque génesis
        if (blocks.isEmpty()) {
            Block genesis = new Block(0, "0"); // Primer bloque, hash previo "0"
            genesis.addTransaction("Génesis", "Inicio de cadena");
            genesis.mineBlock(difficulty); // Generar hash válido
            blocks.add(genesis);
            dao.insertarBloque(genesis);
            System.out.println("Bloque génesis creado y guardado en BD.");
        }
    }

    // -------------------
    // Obtener último bloque
    // -------------------
    public Block getLastBlock() {
        return blocks.get(blocks.size() - 1);
    }

    // -------------------
    // Agregar nuevo bloque
    // -------------------
    public void addBlock(Block block) {
        // Establecer hash previo del bloque nuevo
        block.setPreviousHash(getLastBlock().getHash());
        // Minar bloque para cumplir dificultad
        block.mineBlock(difficulty);

        // Agregar a la lista y guardar en BD
        blocks.add(block);
        dao.insertarBloque(block);

        System.out.println("Bloque #" + block.getIndex() + " agregado y guardado correctamente.");
    }

    // -------------------
    // Validar cadena
    // -------------------
    public boolean isChainValid() {
        for (int i = 1; i < blocks.size(); i++) {
            Block current = blocks.get(i);
            Block previous = blocks.get(i - 1);

            // Validar hash
            if (!current.getHash().equals(current.calculateHash())) {
                System.out.println(" Hash inválido en bloque #" + i);
                return false;
            }

            // Validar enlace al bloque anterior
            if (!current.getPreviousHash().equals(previous.getHash())) {
                System.out.println(" Enlace roto con bloque anterior en bloque #" + i);
                return false;
            }
        }
        return true;
    }

    // -------------------
    // Obtener todos los bloques
    // -------------------
    public ArrayList<Block> getBlocks() {
        return blocks;
    }

    // -------------------
    // Mostrar cadena en consola
    // -------------------
    public void mostrarCadena() {
        System.out.println("\n📘 Cadena completa:");
        for (Block b : blocks) {
            System.out.println("--------------------------");
            System.out.println("Bloque #" + b.getIndex());
            System.out.println("Hash: " + b.getHash());
            System.out.println("PrevHash: " + b.getPreviousHash());
            System.out.println("Transacciones:");
            for (Transaction t : b.getTransactions()) {
                System.out.println("  - Tipo: " + t.getTipo() + " | Detalle: " + t.getDetalle());
            }
        }
    }

    // -------------------
    // Mostrar cadena como string
    // -------------------
    public String mostrarBloque() {
        StringBuilder sb = new StringBuilder();
        for (Block b : blocks) {
            sb.append("--------------------------------------------------\n");
            sb.append("Bloque #" + b.getIndex() + "\n");
            sb.append("ID: " + b.getIndex() + "\n");
            sb.append("Hash: " + b.getHash() + "\n");
            sb.append("PrevHash: " + b.getPreviousHash() + "\n");
            sb.append("Transacciones:\n");
            for (Transaction t : b.getTransactions()) {
                sb.append("  - Tipo: " + t.getTipo() + " | Detalle: " + t.getDetalle() + "\n");
            }
        }
        return sb.toString();
    }
   

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    /**
 * Auditoría completa de la blockchain.
 * Recalcula los hashes de todos los bloques y muestra si hay diferencias.
 */
public void auditarCadena() {
    System.out.println("\n🔍 Iniciando auditoría de la cadena...");

    for (int i = 0; i < blocks.size(); i++) {
        Block b = blocks.get(i);

        // Recalcular hash
        String hashRecalculado = b.calculateHash();

        // Imprimir datos usados para hash
        StringBuilder sbTx = new StringBuilder();
        for (Transaction t : b.getTransactions()) {
            sbTx.append(t.getTipo()).append("|").append(t.getDetalle()).append(";");
        }

        System.out.println("Bloque #" + b.getIndex());
        System.out.println("  Hash almacenado : " + b.getHash());
        System.out.println("  Hash recalculado: " + hashRecalculado);
        System.out.println("  Datos usados para hash: " + b.getIndex() + "|" + b.getPreviousHash() 
                           + "|" + b.getTimeStamp() + "|" + sbTx.toString());

        if (!b.getHash().equals(hashRecalculado)) {
            System.out.println("❌ Bloque #" + b.getIndex() + " alterado o corrupto!");
        } else {
            System.out.println("✅ Bloque #" + b.getIndex() + " OK");
        }
        System.out.println("----------------------------------------");
    }

    System.out.println("🔍 Auditoría finalizada.");
  }       
}
