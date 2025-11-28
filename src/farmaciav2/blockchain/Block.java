package farmaciav2.blockchain;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Clase que define la estructura y comportamiento de un bloque en la blockchain.
 * Autor: PC
 */
public class Block implements Serializable {
    
    private static final long serialVersionUID = 11;
    private int index;
    private String hash;
    private String previousHash;
    private long timeStamp;
    private int nonce;
    private ArrayList<Transaction> transactions;

    public Block(int index, String previousHash) {
        this.index = index;
        this.previousHash = previousHash != null ? previousHash : "0";
        this.timeStamp = new Date().getTime();
        this.nonce = 0;
        this.transactions = new ArrayList<>();
        this.hash = calculateHash();
    }

    // -------------------
    // Calcular hash de forma determinista
    // -------------------
    public String calculateHash() {
        try {
            StringBuilder sbTx = new StringBuilder();
            for (Transaction t : transactions) {
                // Concatenar tipo y detalle de forma fija
                sbTx.append(t.getTipo()).append("|").append(t.getDetalle()).append(";");
            }

            String data = index + previousHash + timeStamp + nonce + sbTx.toString();
            return SHA256.applySHA256(data);

        } catch (Exception e) {
            throw new RuntimeException("Error al calcular hash", e);
        }
    }

    // -------------------
    // Minado del bloque
    // -------------------
    public void mineBlock(int difficulty) {
        String target = new String(new char[difficulty]).replace('\0', '0');
        while (!hash.substring(0, difficulty).equals(target)) {
            nonce++;
            hash = calculateHash();
        }
        System.out.println("✅ Bloque minado: " + hash);
    }

    // -------------------
    // Agregar transacción
    // -------------------
    public void addTransaction(String tipo, String detalle) {
        this.transactions.add(new Transaction(transactions.size(), tipo, detalle));
        // Actualizar hash cada vez que agregamos transacción
        this.hash = calculateHash();
    }

    // -------------------
    // Getters y setters
    // -------------------
    public int getIndex() { return index; }
    public int getNonce() { return nonce; }
    public String getHash() { return hash; }
    public String getPreviousHash() { return previousHash; }
    public ArrayList<Transaction> getTransactions() { return transactions; }
    public long getTimeStamp() { return timeStamp; }

    public void setPreviousHash(String previousHash) { this.previousHash = previousHash; }
    public void setHash(String hash) { this.hash = hash; }
    public void setNonce(int nonce) { this.nonce = nonce; }
    public void setTimeStamp(long timeStamp) { this.timeStamp = timeStamp; }
    public void setTransactions(ArrayList<Transaction> transactions) { this.transactions = transactions; }

    public int getId() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public Object getTransaction(int i) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
