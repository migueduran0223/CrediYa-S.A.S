package com.crediya.repository;

import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Prestamo;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Lee y escribe préstamos en data/prestamos.txt. */
public class PrestamoRepository {
    private final Path archivo = Paths.get("data", "prestamos.txt");

    public List<Prestamo> cargarTodos(List<Cliente> clientes, List<Empleado> empleados) throws IOException {
        List<Prestamo> resultado = new ArrayList<>();
        if (!Files.exists(archivo)) return resultado;
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        for (int i = 0; i < lineas.size(); i++) {
            if (lineas.get(i).trim().isEmpty()) continue;
            int numeroLinea = i + 1;
            String[] d = lineas.get(i).split("\\|", -1);
            if (d.length != 11) throw new IOException("Formato inválido en prestamos.txt, línea " + numeroLinea);
            try {
                int idCliente = Integer.parseInt(d[1]);
                int idEmpleado = Integer.parseInt(d[2]);
                Cliente cliente = clientes.stream().filter(c -> c.getId() == idCliente).findFirst()
                        .orElseThrow(() -> new IOException("No existe el cliente " + idCliente + " del préstamo, línea " + numeroLinea));
                Empleado empleado = empleados.stream().filter(e -> e.getId() == idEmpleado).findFirst()
                        .orElseThrow(() -> new IOException("No existe el empleado " + idEmpleado + " del préstamo, línea " + numeroLinea));
                resultado.add(new Prestamo(Integer.parseInt(d[0]), cliente, empleado,
                        new BigDecimal(d[3]), new BigDecimal(d[4]), Integer.parseInt(d[5]),
                        LocalDate.parse(d[8]), new BigDecimal(d[6]), new BigDecimal(d[7]),
                        EstadoPrestamo.valueOf(d[10])));
            } catch (RuntimeException e) {
                throw new IOException("Datos inválidos en prestamos.txt, línea " + numeroLinea, e);
            }
        }
        return resultado;
    }

    public void guardarTodos(List<Prestamo> prestamos) throws IOException {
        Files.createDirectories(archivo.getParent());
        List<String> lineas = new ArrayList<>();
        for (Prestamo p : prestamos) {
            lineas.add(p.getId() + "|" + p.getCliente().getId() + "|" + p.getEmpleado().getId()
                    + "|" + p.getMonto().toPlainString() + "|" + p.getInteres().toPlainString()
                    + "|" + p.getCuotas() + "|" + p.getMontoTotal().toPlainString()
                    + "|" + p.getSaldoPendiente().toPlainString() + "|" + p.getFechaInicio()
                    + "|" + p.getFechaVencimiento() + "|" + p.getEstado());
        }
        Files.write(archivo, lineas, StandardCharsets.UTF_8);
    }
}

