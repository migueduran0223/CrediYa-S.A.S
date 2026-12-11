package com.crediya.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Lee la conexión desde variables de entorno; no guarda contraseñas en el código. */
public class ConfiguracionBD {
    private final String url = System.getenv("CREDIYA_DB_URL");
    private final String usuario = System.getenv("CREDIYA_DB_USER");
    private final String contrasena = System.getenv("CREDIYA_DB_PASSWORD");

    public boolean estaConfigurada() {
        return url != null && !url.trim().isEmpty();
    }

    public Connection abrirConexion() throws SQLException {
        if (!estaConfigurada()) throw new SQLException("Falta configurar CREDIYA_DB_URL.");
        return DriverManager.getConnection(url, usuario == null ? "" : usuario,
                contrasena == null ? "" : contrasena);
    }
}
