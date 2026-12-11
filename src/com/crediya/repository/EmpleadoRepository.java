package com.crediya.repository;

import com.crediya.model.Empleado;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** Lee y escribe empleados en data/empleados.txt. */
public class EmpleadoRepository {
    private final Path archivo = Paths.get("data", "empleados.txt");

    public List<Empleado> cargarTodos() throws IOException {
        List<Empleado> resultado = new ArrayList<>();
        if (!Files.exists(archivo)) return resultado;
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        for (int i = 0; i < lineas.size(); i++) {
            if (lineas.get(i).trim().isEmpty()) continue;
            String[] d = lineas.get(i).split("\\|", -1);
            if (d.length != 6) throw new IOException("Formato inválido en empleados.txt, línea " + (i + 1));
            try {
                resultado.add(new Empleado(Integer.parseInt(d[0]), d[1], d[2], d[3], d[4], new BigDecimal(d[5])));
            } catch (NumberFormatException e) {
                throw new IOException("Dato numérico inválido en empleados.txt, línea " + (i + 1), e);
            }
        }
        return resultado;
    }

    public void guardarTodos(List<Empleado> empleados) throws IOException {
        Files.createDirectories(archivo.getParent());
        List<String> lineas = new ArrayList<>();
        for (Empleado e : empleados) lineas.add(e.getId() + "|" + e.getNombre() + "|" + e.getDocumento()
                + "|" + e.getCorreo() + "|" + e.getRol() + "|" + e.getSalario().toPlainString());
        Files.write(archivo, lineas, StandardCharsets.UTF_8);
    }
}
