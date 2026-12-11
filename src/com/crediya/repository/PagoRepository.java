package com.crediya.repository;

import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Lee y escribe el histórico en data/pagos.txt. */
public class PagoRepository {
    private final Path archivo = Paths.get("data", "pagos.txt");

    public List<Pago> cargarTodos(List<Prestamo> prestamos) throws IOException {
        List<Pago> resultado = new ArrayList<>();
        if (!Files.exists(archivo)) return resultado;
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        for (int i = 0; i < lineas.size(); i++) {
            if (lineas.get(i).trim().isEmpty()) continue;
            int numeroLinea = i + 1;
            String[] d = lineas.get(i).split("\\|", -1);
            if (d.length != 4) throw new IOException("Formato inválido en pagos.txt, línea " + numeroLinea);
            try {
                int idPrestamo = Integer.parseInt(d[1]);
                Prestamo prestamo = prestamos.stream().filter(p -> p.getId() == idPrestamo).findFirst()
                        .orElseThrow(() -> new IOException("No existe el préstamo " + idPrestamo + " del pago, línea " + numeroLinea));
                resultado.add(new Pago(Integer.parseInt(d[0]), prestamo, LocalDate.parse(d[2]), new BigDecimal(d[3])));
            } catch (RuntimeException e) {
                throw new IOException("Datos inválidos en pagos.txt, línea " + numeroLinea, e);
            }
        }
        return resultado;
    }

    public void guardarTodos(List<Pago> pagos) throws IOException {
        Files.createDirectories(archivo.getParent());
        List<String> lineas = new ArrayList<>();
        for (Pago p : pagos) lineas.add(p.getId() + "|" + p.getPrestamo().getId()
                + "|" + p.getFechaPago() + "|" + p.getMonto().toPlainString());
        Files.write(archivo, lineas, StandardCharsets.UTF_8);
    }
}
