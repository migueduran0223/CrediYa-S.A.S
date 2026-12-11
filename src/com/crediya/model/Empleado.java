package com.crediya.model;

import java.math.BigDecimal;

public class Empleado extends Persona {
    private String rol;
    private BigDecimal salario;

    public Empleado(int id, String nombre, String documento, String correo,
                    String rol, BigDecimal salario) {
        super(id, nombre, documento, correo);
        this.rol = rol;
        this.salario = salario;
    }

    public String getRol() { return rol; }
    public BigDecimal getSalario() { return salario; }

    @Override
    public String toString() {
        return "Empleado | " + super.toString() + " | Rol: " + rol
                + " | Salario: $" + salario;
    }
}
