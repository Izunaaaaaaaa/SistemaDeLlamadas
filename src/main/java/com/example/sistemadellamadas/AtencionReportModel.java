package com.example.sistemadellamadas;

// Modelo que une todas las tablas para el reporte histórico
public class AtencionReportModel {

    private int atencionID;
    private String clienteNombre;
    private String servicioNombre;
    private String estado;
    private String fechaHora;
    private String empleadoNombre;
    private String descripcionProblema;
    private String solucionBrindada;

    // Constructor que el controlador usa para llenar la tabla
    public AtencionReportModel(int atencionID, String clienteNombre, String servicioNombre, String estado, String fechaHora, String empleadoNombre, String descripcionProblema, String solucionBrindada) {
        this.atencionID = atencionID;
        this.clienteNombre = clienteNombre;
        this.servicioNombre = servicioNombre;
        this.estado = estado;
        this.fechaHora = fechaHora;
        this.empleadoNombre = empleadoNombre;
        this.descripcionProblema = descripcionProblema;
        this.solucionBrindada = solucionBrindada;
    }

    // --- GETTERS (Necesarios para la TableView) ---
    public int getAtencionID() { return atencionID; }
    public String getClienteNombre() { return clienteNombre; }
    public String getServicioNombre() { return servicioNombre; }
    public String getEstado() { return estado; }
    public String getFechaHora() { return fechaHora; }
    public String getEmpleadoNombre() { return empleadoNombre; }
    public String getDescripcionProblema() { return descripcionProblema; }
    public String getSolucionBrindada() { return solucionBrindada; }
}