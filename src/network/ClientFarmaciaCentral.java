/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package network;

import farmaciav2.blockchain.Block;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 *
 * @author ccerr
 */
public class ClientFarmaciaCentral {
    private final String nodeName;     // p.ej. "Farmacia Central"
    private final String serverHost;   // p.ej. "192.168.1.6"
    private final int serverPort;      // 5000
    private final int localListenPort; // 5001 (puerto donde la farmacia escucha respuestas)
    
    public ClientFarmaciaCentral(String nodeName, String serverHost, int serverPort, int localListenPort) {
        this.nodeName = nodeName;
        this.serverHost = serverHost;
        this.serverPort = serverPort;
        this.localListenPort = localListenPort;
    }

    // Enviar un String con el protocolo (ej. "REGISTER|name|host|port" o "TX|from|to|item|qty")
    public boolean sendStringToServer(String message) {
        try (Socket socket = new Socket(serverHost, serverPort);
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {
            oos.writeObject(message);
            oos.flush();
            return true;
        } catch (Exception e) {
            System.err.println("Error enviando string al servidor: " + e.getMessage());
            return false;
        }
    }

    // Enviar un Block (serializable) al servidor
    public boolean sendBlockToServer(Block block) {
        try (Socket socket = new Socket(serverHost, serverPort);
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {
            oos.writeObject(block);
            oos.flush();
            return true;
        } catch (Exception e) {
            System.err.println("Error enviando bloque al servidor: " + e.getMessage());
            return false;
        }
    }

    // Comandos convenientes:
    public boolean register(String hostForRegister) {
        // REGISTER|name|host|port
        String msg = "REGISTER|" + nodeName + "|" + hostForRegister + "|" + localListenPort;
        return sendStringToServer(msg);
    }

    public boolean requestFullBlockchain() {
        // Usaremos REQUEST_INVENTORY para que el servidor responda con bc.mostrarBloque()
        String msg = "REQUEST_INVENTORY|" + nodeName;
        return sendStringToServer(msg);
    }

    public boolean sendAddProductCommand(String codigo, String nombre, int cantidad) {
        // ADD_PRODUCT|codigo|nombre|cantidad
        String msg = "ADD_PRODUCT|" + codigo + "|" + nombre + "|" + cantidad;
        return sendStringToServer(msg);
    }

    public boolean sendTx(String from, String to, String item, int qty) {
        String msg = "TX|" + from + "|" + to + "|" + item + "|" + qty;
        return sendStringToServer(msg);
    }
}
