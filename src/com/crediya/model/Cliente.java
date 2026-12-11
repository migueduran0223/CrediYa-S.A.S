package com.crediya.model;

public class Cliente extends Persona {
    private String telefono;

    public Cliente(int id, String nombre, String documento, String correo, String telefono) {
        super(id, nombre, documento, correo);
        this.telefono = telefono;
    }

    public String getTelefono() { return telefono; }

    @Override
    public String toString() {
        return "Cliente | " + super.toString() + " | Teléfono: " + telefono;
    }
}
