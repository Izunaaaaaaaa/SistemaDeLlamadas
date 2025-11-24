package com.example.sistemadellamadas;

public class EmployeeModel {

    // --- CAMPOS DE EMPLEADO (PERSONA) ---
    private int empleadoID;
    private String nombres;
    private String apellidos;
    private String dui;
    private String telefono;
    private String direccion;

    // --- CAMPOS DE CARGO / USUARIO ---
    private int cargoID;
    private String cargoNombre;
    private int usuarioID;
    private String username;
    private String contrasena;

    // Constructor (11 argumentos)
    public EmployeeModel(int empleadoID, String nombres, String apellidos, String dui, String telefono,
                         String direccion, int cargoID, String cargoNombre, int usuarioID,
                         String username, String contrasena) {
        this.empleadoID = empleadoID;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.dui = dui;
        this.telefono = telefono;
        this.direccion = direccion;
        this.cargoID = cargoID;
        this.cargoNombre = cargoNombre;
        this.usuarioID = usuarioID;
        this.username = username;
        this.contrasena = contrasena;
    }

    // --- Getters (Sincronizados) ---
    public int getEmpleadoID() { return empleadoID; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getDui() { return dui; } // FIX: Getter correcto para el controlador
    public String getTelefono() { return telefono; }
    public String getDireccion() { return direccion; }
    public String getNombreCompleto() { return nombres + " " + apellidos; }
    public int getCargoID() { return cargoID; }
    public String getCargoNombre() { return cargoNombre; }
    public int getUsuarioID() { return usuarioID; }
    public String getUsername() { return username; }
    public String getContrasena() { return contrasena; }

    // --- Setters ---
    public void setNombres(String nombres) { this.nombres = nombres; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public void setDui(String dui) { this.dui = dui; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public void setCargoID(int cargoID) { this.cargoID = cargoID; }
    public void setCargoNombre(String cargoNombre) { this.cargoNombre = cargoNombre; }
    public void setUsername(String username) { this.username = username; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
    public void setEmpleadoID(int empleadoID) { this.empleadoID = empleadoID; }
    public void setUsuarioID(int usuarioID) { this.usuarioID = usuarioID; }
}