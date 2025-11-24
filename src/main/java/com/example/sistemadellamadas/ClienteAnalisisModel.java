package com.example.sistemadellamadas;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class ClienteAnalisisModel {

    private final SimpleStringProperty nombre;
    private final SimpleIntegerProperty totalAtenciones;
    private final SimpleIntegerProperty totalServicios;
    private final SimpleStringProperty primerRegistro; // Fecha del primer contacto

    public ClienteAnalisisModel(String nombre, int totalAtenciones, int totalServicios, String primerRegistro) {
        this.nombre = new SimpleStringProperty(nombre);
        this.totalAtenciones = new SimpleIntegerProperty(totalAtenciones);
        this.totalServicios = new SimpleIntegerProperty(totalServicios);
        this.primerRegistro = new SimpleStringProperty(primerRegistro);
    }

    // --- Getters para la TableView ---
    public String getNombre() { return nombre.get(); }
    public SimpleStringProperty nombreProperty() { return nombre; }
    public int getTotalAtenciones() { return totalAtenciones.get(); }
    public SimpleIntegerProperty totalAtencionesProperty() { return totalAtenciones; }
    public int getTotalServicios() { return totalServicios.get(); }
    public SimpleIntegerProperty totalServiciosProperty() { return totalServicios; }
    public String getPrimerRegistro() { return primerRegistro.get(); }
    public SimpleStringProperty primerRegistroProperty() { return primerRegistro; }
}