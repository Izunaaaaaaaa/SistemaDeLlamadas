package com.example.sistemadellamadas;

public class CargoModel {

    private int cargoID;
    private String nombreCargo;

    public CargoModel(int cargoID, String nombreCargo) {
        this.cargoID = cargoID;
        this.nombreCargo = nombreCargo;
    }

    // Getters
    public int getCargoID() {
        return cargoID;
    }

    public String getNombreCargo() {
        return nombreCargo;
    }

    // Este método es crucial: el ComboBox lo usa para mostrar el nombre
    @Override
    public String toString() {
        return nombreCargo;
    }
}