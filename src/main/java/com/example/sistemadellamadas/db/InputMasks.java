package com.example.sistemadellamadas.db;

import javafx.scene.control.TextField;

public class InputMasks {

    /**
     * Aplica la máscara y límite para el DUI: ########-# (9 caracteres + 1 guion = 10)
     */
    public static void applyDuiMask(TextField field) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            String cleanValue = newValue.replaceAll("[^0-9-]", ""); // Solo números y guiones

            if (cleanValue.length() > 10) {
                cleanValue = cleanValue.substring(0, 10);
            }

            // Insertar guion: Si hay 8 números y el guion no está, lo añade.
            if (cleanValue.length() > 8 && !cleanValue.contains("-")) {
                cleanValue = cleanValue.substring(0, 8) + "-" + cleanValue.substring(8);
            }

            // Si el valor limpiado es diferente del valor original, actualiza el campo
            if (!newValue.equals(cleanValue)) {
                field.setText(cleanValue);
            }
        });
    }

    /**
     * Aplica la máscara y límite para el Teléfono: ####-#### (8 caracteres + 1 guion = 9)
     */
    public static void applyPhoneMask(TextField field) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            String cleanValue = newValue.replaceAll("[^0-9-]", ""); // Solo números y guiones

            if (cleanValue.length() > 9) {
                cleanValue = cleanValue.substring(0, 9);
            }

            // Insertar guion: Si hay 4 números y el guion no está, lo añade.
            if (cleanValue.length() > 4 && !cleanValue.contains("-")) {
                cleanValue = cleanValue.substring(0, 4) + "-" + cleanValue.substring(4);
            }

            // Si el valor limpiado es diferente del valor original, actualiza el campo
            if (!newValue.equals(cleanValue)) {
                field.setText(cleanValue);
            }
        });
    }
}