package com.example.sistemadellamadas.db;

public class SessionManager {

    private static int empleadoId = -1;
    private static String empleadoNombreCompleto = "Invitado";
    private static String empleadoRol = "INVITADO";

    public static void login(int id, String nombreCompleto, String rol) {
        empleadoId = id;
        empleadoNombreCompleto = nombreCompleto;
        empleadoRol = rol;
        System.out.println("Sesión iniciada: " + nombreCompleto + " (" + rol + ")");
    }

    public static void logout() {
        empleadoId = -1;
        empleadoNombreCompleto = "Invitado";
        empleadoRol = "INVITADO";
    }

    public static int getCurrentEmpleadoId() {
        return empleadoId;
    }

    public static String getCurrentUserName() {
        return empleadoNombreCompleto;
    }

    public static String getCurrentUserRole() {
        return empleadoRol;
    }

    /** * FIX CLAVE: Compara el rol ignorando mayúsculas/minúsculas para evitar errores de BD.
     */
    public static boolean isAdmin() {
        return empleadoRol != null && empleadoRol.equals("Administrador de Sistema");
    }
}