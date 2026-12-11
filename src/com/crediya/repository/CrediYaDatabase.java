package com.crediya.repository;

import com.crediya.config.ConfiguracionBD;
import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Operaciones JDBC de CrediYa para MySQL. */
public class CrediYaDatabase {
    private final ConfiguracionBD configuracion;

    public CrediYaDatabase(ConfiguracionBD configuracion) { this.configuracion = configuracion; }

    public List<Empleado> cargarEmpleados() throws SQLException {
        List<Empleado> lista = new ArrayList<>();
        String sql = "SELECT id,nombre,documento,correo,rol,salario FROM empleados ORDER BY id";
        try (Connection c = configuracion.abrirConexion(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Empleado(rs.getInt("id"), rs.getString("nombre"),
                    rs.getString("documento"), rs.getString("correo"), rs.getString("rol"), rs.getBigDecimal("salario")));
        }
        return lista;
    }

    public List<Cliente> cargarClientes() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id,nombre,documento,correo,telefono FROM clientes ORDER BY id";
        try (Connection c = configuracion.abrirConexion(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Cliente(rs.getInt("id"), rs.getString("nombre"),
                    rs.getString("documento"), rs.getString("correo"), rs.getString("telefono")));
        }
        return lista;
    }

    public List<Prestamo> cargarPrestamos(List<Cliente> clientes, List<Empleado> empleados) throws SQLException {
        List<Prestamo> lista = new ArrayList<>();
        String sql = "SELECT * FROM prestamos ORDER BY id";
        try (Connection c = configuracion.abrirConexion(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = clientes.stream().filter(x -> x.getId() == rsIdCliente(rs)).findFirst().orElse(null);
                Empleado empleado = empleados.stream().filter(x -> x.getId() == rsIdEmpleado(rs)).findFirst().orElse(null);
                if (cliente == null || empleado == null) throw new SQLException("Hay un préstamo con cliente o empleado inexistente.");
                lista.add(new Prestamo(rs.getInt("id"), cliente, empleado, rs.getBigDecimal("monto"),
                        rs.getBigDecimal("interes"), rs.getInt("cuotas"), rs.getDate("fecha_inicio").toLocalDate(),
                        rs.getBigDecimal("monto_total"), rs.getBigDecimal("saldo_pendiente"),
                        EstadoPrestamo.valueOf(rs.getString("estado").toUpperCase())));
            }
        }
        return lista;
    }

    private int rsIdCliente(ResultSet rs) {
        try { return rs.getInt("cliente_id"); } catch (SQLException e) { throw new IllegalStateException(e); }
    }
    private int rsIdEmpleado(ResultSet rs) {
        try { return rs.getInt("empleado_id"); } catch (SQLException e) { throw new IllegalStateException(e); }
    }

    public List<Pago> cargarPagos(List<Prestamo> prestamos) throws SQLException {
        List<Pago> lista = new ArrayList<>();
        String sql = "SELECT id,prestamo_id,fecha_pago,monto FROM pagos ORDER BY id";
        try (Connection c = configuracion.abrirConexion(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int idPrestamo = rs.getInt("prestamo_id");
                Prestamo prestamo = prestamos.stream().filter(x -> x.getId() == idPrestamo).findFirst().orElse(null);
                if (prestamo == null) throw new SQLException("Hay un pago que apunta a un préstamo inexistente.");
                lista.add(new Pago(rs.getInt("id"), prestamo, rs.getDate("fecha_pago").toLocalDate(), rs.getBigDecimal("monto")));
            }
        }
        return lista;
    }

    /** Guarda el estado completo de las colecciones en una sola transacción. */
    public void guardarTodo(List<Empleado> empleados, List<Cliente> clientes,
                            List<Prestamo> prestamos, List<Pago> pagos) throws SQLException {
        try (Connection c = configuracion.abrirConexion()) {
            c.setAutoCommit(false);
            try {
                guardarEmpleados(c, empleados);
                guardarClientes(c, clientes);
                guardarPrestamos(c, prestamos);
                guardarPagos(c, pagos);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private void guardarEmpleados(Connection c, List<Empleado> lista) throws SQLException {
        String sql = "INSERT INTO empleados(id,nombre,documento,rol,correo,salario) VALUES(?,?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE nombre=VALUES(nombre),documento=VALUES(documento),rol=VALUES(rol),correo=VALUES(correo),salario=VALUES(salario)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (Empleado e : lista) {
                ps.setInt(1,e.getId()); ps.setString(2,e.getNombre()); ps.setString(3,e.getDocumento());
                ps.setString(4,e.getRol()); ps.setString(5,e.getCorreo()); ps.setBigDecimal(6,e.getSalario()); ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void guardarClientes(Connection c, List<Cliente> lista) throws SQLException {
        String sql = "INSERT INTO clientes(id,nombre,documento,correo,telefono) VALUES(?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE nombre=VALUES(nombre),documento=VALUES(documento),correo=VALUES(correo),telefono=VALUES(telefono)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (Cliente x : lista) {
                ps.setInt(1,x.getId()); ps.setString(2,x.getNombre()); ps.setString(3,x.getDocumento());
                ps.setString(4,x.getCorreo()); ps.setString(5,x.getTelefono()); ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void guardarPrestamos(Connection c, List<Prestamo> lista) throws SQLException {
        String sql = "INSERT INTO prestamos(id,cliente_id,empleado_id,monto,interes,cuotas,monto_total,saldo_pendiente,fecha_inicio,fecha_vencimiento,estado) VALUES(?,?,?,?,?,?,?,?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE cliente_id=VALUES(cliente_id),empleado_id=VALUES(empleado_id),monto=VALUES(monto),interes=VALUES(interes),cuotas=VALUES(cuotas),monto_total=VALUES(monto_total),saldo_pendiente=VALUES(saldo_pendiente),fecha_inicio=VALUES(fecha_inicio),fecha_vencimiento=VALUES(fecha_vencimiento),estado=VALUES(estado)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (Prestamo p : lista) {
                ps.setInt(1,p.getId()); ps.setInt(2,p.getCliente().getId()); ps.setInt(3,p.getEmpleado().getId());
                ps.setBigDecimal(4,p.getMonto()); ps.setBigDecimal(5,p.getInteres()); ps.setInt(6,p.getCuotas());
                ps.setBigDecimal(7,p.getMontoTotal()); ps.setBigDecimal(8,p.getSaldoPendiente());
                ps.setDate(9,Date.valueOf(p.getFechaInicio())); ps.setDate(10,Date.valueOf(p.getFechaVencimiento()));
                ps.setString(11,p.getEstado().name()); ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void guardarPagos(Connection c, List<Pago> lista) throws SQLException {
        String sql = "INSERT INTO pagos(id,prestamo_id,fecha_pago,monto) VALUES(?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE prestamo_id=VALUES(prestamo_id),fecha_pago=VALUES(fecha_pago),monto=VALUES(monto)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (Pago p : lista) {
                ps.setInt(1,p.getId()); ps.setInt(2,p.getPrestamo().getId());
                ps.setDate(3,Date.valueOf(p.getFechaPago())); ps.setBigDecimal(4,p.getMonto()); ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
