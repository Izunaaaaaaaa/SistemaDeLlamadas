package com.example.sistemadellamadas;

// Ficha de datos del Cliente
public class ClientModel {

    private int clienteID;
    private String nombreCompleto;
    private String direccion;
    private String telefono;
    private String email;
    private String dui;

    // Constructor para la creación (INSERT)
    public ClientModel(String nombreCompleto, String direccion, String telefono, String email, String dui) {
        this.nombreCompleto = nombreCompleto;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.dui = dui;
    }

    // Constructor para la lectura (SELECT)
    public ClientModel(int clienteID, String nombreCompleto, String direccion, String telefono, String email, String dui) {
        this.clienteID = clienteID;
        this.nombreCompleto = nombreCompleto;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.dui = dui;
    }

    // --- GETTERS ---
    public int getClienteID() { return clienteID; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getDireccion() { return direccion; }
    public String getTelefono() { return telefono; }
    public String getEmail() { return email; }
    public String getDui() { return dui; }

    // --- SETTERS (CRUCIALES PARA EL MODO EDICIÓN) ---
    public void setClienteID(int clienteID) { this.clienteID = clienteID; } // <-- El método que faltaba antes
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public void setEmail(String email) { this.email = email; }
    public void setDui(String dui) { this.dui = dui; }
}