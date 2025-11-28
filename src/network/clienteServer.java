/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package network;

import java.io.Serializable;

/**
 *
 * @author carlos
 */
public class clienteServer implements Serializable {
    
    private String nombre;
    private String sIP;
    private int iPuerto;
    
    // Constructor básico
    public clienteServer(String nombre) {
        this.nombre = nombre;
        this.sIP = "";
        this.iPuerto = 0;
    }

    // Constructor completo (opcional)
    public clienteServer(String nombre, String sIP, int iPuerto) {
        this.nombre = nombre;
        this.sIP = sIP;
        this.iPuerto = iPuerto;
    }

    // Getters y setters
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getsIP() {
        return sIP;
    }

    public void setsIP(String sIP) {
        this.sIP = sIP;
    }

    public int getiPuerto() {
        return iPuerto;
    }

    public void setiPuerto(int iPuerto) {
        this.iPuerto = iPuerto;
    }

    @Override
    public String toString() {
        return "ClienteServer{" +
                "nombre='" + nombre + '\'' +
                ", sIP='" + sIP + '\'' +
                ", iPuerto=" + iPuerto +
                '}';
    }
}