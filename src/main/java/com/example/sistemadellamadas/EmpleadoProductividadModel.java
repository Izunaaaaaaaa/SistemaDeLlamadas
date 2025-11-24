package com.example.sistemadellamadas;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

// Este modelo maneja los datos agregados (contadores) para el reporte
public class EmpleadoProductividadModel {

    private final SimpleIntegerProperty empleadoID;
    private final SimpleStringProperty nombreCompleto;
    private final SimpleIntegerProperty totalAtenciones;
    private final SimpleIntegerProperty atencionesCerradas;
    private final SimpleIntegerProperty atencionesAbiertas;
    private final SimpleStringProperty tasaResolucion; // Propiedad calculada

    public EmpleadoProductividadModel(int empleadoID, String nombreCompleto, int totalAtenciones, int atencionesCerradas, int atencionesAbiertas) {
        this.empleadoID = new SimpleIntegerProperty(empleadoID);
        this.nombreCompleto = new SimpleStringProperty(nombreCompleto);
        this.totalAtenciones = new SimpleIntegerProperty(totalAtenciones);
        this.atencionesCerradas = new SimpleIntegerProperty(atencionesCerradas);
        this.atencionesAbiertas = new SimpleIntegerProperty(atencionesAbiertas);

        // CÁLCULO DE LA TASA DE RESOLUCIÓN
        String tasa;
        if (totalAtenciones > 0) {
            double porcentaje = ((double) atencionesCerradas / totalAtenciones) * 100;
            // Formato a dos decimales
            tasa = String.format("%.2f%%", porcentaje);
        } else {
            tasa = "0.00%";
        }
        this.tasaResolucion = new SimpleStringProperty(tasa);
    }

    // --- GETTERS PARA LA TABLEVIEW ---
    public int getEmpleadoID() { return empleadoID.get(); }
    public SimpleIntegerProperty empleadoIDProperty() { return empleadoID; }
    public String getNombreCompleto() { return nombreCompleto.get(); }
    public SimpleStringProperty nombreCompletoProperty() { return nombreCompleto; }
    public int getTotalAtenciones() { return totalAtenciones.get(); }
    public SimpleIntegerProperty totalAtencionesProperty() { return totalAtenciones; }
    public int getAtencionesCerradas() { return atencionesCerradas.get(); }
    public SimpleIntegerProperty atencionesCerradasProperty() { return atencionesCerradas; }
    public int getAtencionesAbiertas() { return atencionesAbiertas.get(); }
    public SimpleIntegerProperty atencionesAbiertasProperty() { return atencionesAbiertas; }
    public String getTasaResolucion() { return tasaResolucion.get(); }
    public SimpleStringProperty tasaResolucionProperty() { return tasaResolucion; }
}