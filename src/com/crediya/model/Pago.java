package com.crediya.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Abono registrado a un préstamo. */
public class Pago {
    private final int id;
    private final Prestamo prestamo;
    private final LocalDate fechaPago;
    private final BigDecimal monto;

    public Pago(int id, Prestamo prestamo, LocalDate fechaPago, BigDecimal monto) {
        if (id <= 0) throw new IllegalArgumentException("El ID del pago debe ser positivo.");
        if (prestamo == null || fechaPago == null || monto == null || monto.signum() <= 0)
            throw new IllegalArgumentException("El préstamo, la fecha y un monto positivo son obligatorios.");
        this.id = id;
        this.prestamo = prestamo;
        this.fechaPago = fechaPago;
        this.monto = monto;
    }

    public int getId() { return id; }
    public Prestamo getPrestamo() { return prestamo; }
    public LocalDate getFechaPago() { return fechaPago; }
    public BigDecimal getMonto() { return monto; }

    @Override
    public String toString() {
        return "Pago #" + id + " | Préstamo #" + prestamo.getId()
                + " | Cliente: " + prestamo.getCliente().getNombre()
                + " | Fecha: " + fechaPago + " | Abono: $" + monto;
    }
}


