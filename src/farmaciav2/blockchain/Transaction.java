package farmaciav2.blockchain;

import java.io.Serializable;

public class Transaction implements Serializable{  // 🔹 Debe ser public
    
    private static final long serialVersionUID = 11;
    private int id;
    private String tipo;
    private String detalle;

    public Transaction(int id, String tipo, String detalle) {  // 🔹 Constructor público
        this.id = id;
        this.tipo = tipo;
        this.detalle = detalle;
    }

    @Override
    public String toString() {
        return "Transaction{" + "id=" + id + ", tipo=" + tipo + ", detalle=" + detalle + '}';
    }

    // Getters y setters públicos
    public int getId() { return id; }
    public String getTipo() { return tipo; }
    public String getDetalle() { return detalle; }
    public void setId(int id) { this.id = id; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
}
