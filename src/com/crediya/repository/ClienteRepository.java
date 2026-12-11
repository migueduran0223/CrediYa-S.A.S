package com.crediya.repository;

import com.crediya.model.Cliente;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** Lee y escribe clientes en data/clientes.txt. */
public class ClienteRepository {
    private final Path archivo = Paths.get("data", "clientes.txt");

    public List<Cliente> cargarTodos() throws IOException {
        List<Cliente> resultado = new ArrayList<>();
        if (!Files.exists(archivo)) return resultado;
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        for (int i = 0; i < lineas.size(); i++) {
            if (lineas.get(i).trim().isEmpty()) continue;
            String[] d = lineas.get(i).split("\\|", -1);
            if (d.length != 5) throw new IOException("Formato inválido en clientes.txt, línea " + (i + 1));
            try {
                resultado.add(new Cliente(Integer.parseInt(d[0]), d[1], d[2], d[3], d[4]));
            } catch (NumberFormatException e) {
                throw new IOException("ID inválido en clientes.txt, línea " + (i + 1), e);
            }
        }
        return resultado;
    }

    public void guardarTodos(List<Cliente> clientes) throws IOException {
        Files.createDirectories(archivo.getParent());
        List<String> lineas = new ArrayList<>();
        for (Cliente c : clientes) lineas.add(c.getId() + "|" + c.getNombre() + "|" + c.getDocumento()
                + "|" + c.getCorreo() + "|" + c.getTelefono());
        Files.write(archivo, lineas, StandardCharsets.UTF_8);
    }
}
