/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package network;

import farmaciav2.Central;
import farmaciav2.blockchain.Block;
import farmaciav2.blockchain.BlockChain;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import javax.swing.JOptionPane;

/**
 *
 * @author ccerr
 */
public class LocalServer implements Runnable {

    private int listenPort;
    private volatile boolean running = false;
    private Thread thread;
    private BlockChain blockchain;
    private Central ui; // referencia al JFrame para imprimir logs

    public LocalServer(int port, BlockChain bc) {
        this.listenPort = port;
        this.blockchain = bc;
        this.ui = ui;
    }

    public void start() {
        if (running) return;

        running = true;
        thread = new Thread(this, "LocalServer-" + listenPort);
        thread.start();
        System.out.println("LocalServer escuchando en puerto: " + listenPort);
    }

    public void stop() {
        running = false;
        System.out.println("LocalServer detenido.");
    }

    @Override
    public void run() {
        try (ServerSocket server = new ServerSocket(listenPort)) {

            while (running) {
               
               Socket socket = server.accept();
               System.out.println("Conexion entrante desde: " + socket.getRemoteSocketAddress());
            
                String sender = null;
                
               try (ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
                     ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream())) {

                    Object obj;
                    while ((obj = ois.readObject()) != null) {
                        
                         if (obj instanceof String message) {

                            if (message.startsWith("BLOCK|")) {
                                sender = message.split("\\|")[1];
                                System.out.println("➡ [LOCAL RECV] Solicitud de bloque desde: " + sender);
                                continue; // esperar al bloque
                            }

                             // Mensajes STRING normales
                            System.out.println("[LOCAL RECV] " + message);

                            String response = processMessage(message);
                            if (response != null) {
                                oos.writeObject(response);
                                oos.flush();
                                System.out.println("[LOCAL SEND] " + response);
                            }
                        }
                         else if (obj instanceof Block block){
                              System.out.println("📦 [LOCAL RECV BLOCK] index=" + block.getIndex()
                                    + " de " + sender);

                            blockchain.addBlock(block); // AGREGAR BLOQUE

                            String ack = "OK|BLOCK_RECEIVED|" + sender;
                            oos.writeObject(ack);
                            oos.flush();
                            System.out.println("[LOCAL SEND] " + ack);
                         }
                    }
                }catch(Exception ex){
                    System.out.println("Error LocalServer "+ ex.getMessage());
                }

                   /*if (obj instanceof String message) {
                        System.out.println("[LOCAL RECV] " + message);
                        String response = processMessage(message);
                        if (response != null) {
                            oos.writeObject(response);
                            oos.flush();
                        //    System.out.println("[LOCAL SEND] " + response);
                        }
                    }
                    else if (obj instanceof Block block){
                        System.out.println("LOCAL RECV BLOCK" +  block.toString());
                        blockchain.addBlock(block);
                        
                        oos.writeObject("OK| BLOCK_RECIVED");
                        oos.flush();
                    }

                } catch (Exception ex) {
                    System.out.println("Error LocalServer: " + ex.getMessage());
                }*/
            }

        } catch (Exception ex) {
            System.out.println("ERROR iniciando LocalServer: " + ex.getMessage());
        }
    }

    /**
     * Procesa mensaje y genera respuesta para enviarla por oos
     */
    private String processMessage(String msg) {

        try {
            String[] parts = msg.split("\\|");
            String action = parts[0].trim().toUpperCase();

            switch (action) {

                case "REGISTER":
                    return handleRegister(parts);

                case "REQUEST_INVENTORY":
                    return handleRequestInventory(parts);

                case "OK":
                    System.out.println("ACK recibido: " + msg);
                    return null;

                case "NOTIFY":
                    System.out.println("Notificación: " + msg);
                    return null;

                case "BLOCK":
                    System.out.println("Bloque recibido: " + msg);
                    
                    System.out.println("BLOQUE RECIBIDO POR TEXTO.");
                    return "OK| BLOCK";
                default:
                    System.out.println("Acción desconocida LocalServer: " + action);
                    return "ERROR|UNKNOWN_COMMAND|" + action;
            }

        } catch (Exception e) {
            System.out.println("Error procesando LocalServer msg: " + e.getMessage());
            return "ERROR|PROCESSING";
        }
    }

    // ---------------------------------------------------------
    // HANDLERS
    // ---------------------------------------------------------

    private String handleRegister(String[] parts) {
        try {
            String nombre = parts[1];
            String ip = parts[2];
            String port = parts[3];

            String log = "REGISTRO LOCAL → " + nombre + " desde " + ip + ":" + port;
           JOptionPane.showInputDialog(log);
            System.out.println(log);

            return "OK|REGISTER";
        } catch (Exception e) {
            return "ERROR|REGISTER";
        }
    }

    private String handleRequestInventory(String[] parts) {
        try {
            String nombre = parts[1];

            //String jsonInventario = blockchain.getFullInventoryJSON();

            System.out.println("Enviando inventario a " + nombre);
            JOptionPane.showInputDialog("Inventario solicitado → " + nombre);

           // return "INVENTORY|" + jsonInventario;
        } catch (Exception e) {
            return "ERROR|INVENTORY";
        }
        return null;
    }

}
