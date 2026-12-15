package com.eventgo.dao;

import com.eventgo.model.Evento;
import com.eventgo.model.Reserva;
import com.eventgo.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Las operaciones que tocan varias tablas usan transacciones: se guarda todo (commit) o nada (rollback)
public class ReservaDAOMySQL implements ReservaDAO {

    @FunctionalInterface
    private interface OperacionSQL {
        void ejecutar(Connection cn) throws SQLException;
    }

    @Override
    public List<Reserva> obtenerTodas() throws PersistenciaException {
        String sql = "SELECT r.id_reserva, r.cantidad_entradas, r.total, r.fecha_reserva, r.estado, " +
                     "u.id_usuario, u.nombre AS nombre_usuario, u.correo, u.telefono, " +
                     "e.id_evento, e.nombre, e.artista, c.id_categoria, c.nombre AS categoria, e.fecha, " +
                     "e.lugar, e.precio, e.capacidad, e.cupos_disponibles " +
                     "FROM reserva r " +
                     "INNER JOIN usuario u ON r.id_usuario = u.id_usuario " +
                     "INNER JOIN evento e ON r.id_evento = e.id_evento " +
                     "INNER JOIN categoria c ON e.id_categoria = c.id_categoria " +
                     "ORDER BY r.id_reserva";

        List<Reserva> reservas = new ArrayList<>();

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getString("nombre_usuario"),
                        rs.getString("correo"),
                        rs.getString("telefono"));
                usuario.setIdUsuario(rs.getInt("id_usuario"));

                Evento evento = EventoDAOMySQL.crearEvento(rs);

                Reserva reserva = new Reserva(usuario, evento, rs.getInt("cantidad_entradas"));
                reserva.setIdReserva(rs.getInt("id_reserva"));
                reserva.setTotal(rs.getInt("total"));
                reserva.setFechaReserva(rs.getTimestamp("fecha_reserva").toLocalDateTime());
                reserva.setEstado(rs.getString("estado"));

                reservas.add(reserva);
            }
            return reservas;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar las reservas: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Reserva reserva) throws PersistenciaException {
        String sql = "INSERT INTO reserva " +
                     "(id_usuario, id_evento, cantidad_entradas, total, estado) " +
                     "VALUES (?,?,?,?,?)";

        ejecutarTransaccion("No fue posible registrar la reserva: ", cn -> {
            int idUsuario = guardarUsuario(cn, reserva.getUsuario());
            descontarCupos(cn, reserva.getEvento().getIdEvento(), reserva.getCantidadEntradas());

            try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, idUsuario);
                ps.setInt(2, reserva.getEvento().getIdEvento());
                ps.setInt(3, reserva.getCantidadEntradas());
                ps.setInt(4, reserva.getTotal());
                ps.setString(5, reserva.getEstado());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("La reserva no se pudo insertar.");
                }
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        reserva.setIdReserva(claves.getInt(1));
                    }
                }
            }
        });
    }

    @Override
    public void actualizar(Reserva reserva, int cantidadAnterior) throws PersistenciaException {
        if (reserva.getIdReserva() <= 0) {
            throw new PersistenciaException("Identificador inválido para actualizar.");
        }
        String sql = "UPDATE reserva SET id_usuario=?, cantidad_entradas=?, total=? " +
                     "WHERE id_reserva=? AND estado='Confirmada'";

        ejecutarTransaccion("No fue posible modificar la reserva: ", cn -> {
            int idUsuario = guardarUsuario(cn, reserva.getUsuario());

            int diferencia = reserva.getCantidadEntradas() - cantidadAnterior;
            if (diferencia > 0) {
                descontarCupos(cn, reserva.getEvento().getIdEvento(), diferencia);
            } else if (diferencia < 0) {
                devolverCupos(cn, reserva.getEvento().getIdEvento(), -diferencia);
            }

            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, idUsuario);
                ps.setInt(2, reserva.getCantidadEntradas());
                ps.setInt(3, reserva.getTotal());
                ps.setInt(4, reserva.getIdReserva());
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("La reserva no existe o ya está cancelada.");
                }
            }
        });
    }

    @Override
    public void cancelar(Reserva reserva) throws PersistenciaException {
        String sql = "UPDATE reserva SET estado='Cancelada' " +
                     "WHERE id_reserva=? AND estado='Confirmada'";

        ejecutarTransaccion("No fue posible cancelar la reserva: ", cn -> {
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setInt(1, reserva.getIdReserva());
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("La reserva no existe o ya estaba cancelada.");
                }
            }
            devolverCupos(cn, reserva.getEvento().getIdEvento(), reserva.getCantidadEntradas());
        });
    }

    @Override
    public void eliminar(int idReserva) throws PersistenciaException {
        if (idReserva <= 0) {
            throw new PersistenciaException("Identificador inválido para eliminar.");
        }
        String sql = "DELETE FROM reserva WHERE id_reserva=? AND estado='Cancelada'";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idReserva);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("Solo se pueden eliminar reservas canceladas.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la reserva: " + e.getMessage(), e);
        }
    }

    // Abre la conexión, ejecuta la operación y confirma; si algo falla, revierte y siempre cierra
    private void ejecutarTransaccion(String mensajeError, OperacionSQL operacion) throws PersistenciaException {
        Connection cn = null;
        try {
            cn = ConexionBD.getConnection();
            cn.setAutoCommit(false);
            operacion.ejecutar(cn);
            cn.commit();
        } catch (SQLException e) {
            ConexionBD.revertir(cn);
            throw new PersistenciaException(mensajeError + e.getMessage(), e);
        } finally {
            ConexionBD.cerrar(cn);
        }
    }

    private int guardarUsuario(Connection cn, Usuario usuario) throws SQLException {
        String buscar = "SELECT id_usuario FROM usuario WHERE correo=?";
        try (PreparedStatement ps = cn.prepareStatement(buscar)) {
            ps.setString(1, usuario.getCorreo());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id_usuario");
                    String actualizar = "UPDATE usuario SET nombre=?, telefono=? WHERE id_usuario=?";
                    try (PreparedStatement ps2 = cn.prepareStatement(actualizar)) {
                        ps2.setString(1, usuario.getNombre());
                        ps2.setString(2, usuario.getTelefono());
                        ps2.setInt(3, id);
                        ps2.executeUpdate();
                    }
                    usuario.setIdUsuario(id);
                    return id;
                }
            }
        }

        String insertar = "INSERT INTO usuario (nombre, correo, telefono) VALUES (?,?,?)";
        try (PreparedStatement ps = cn.prepareStatement(insertar, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getCorreo());
            ps.setString(3, usuario.getTelefono());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("El cliente no se pudo registrar.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                usuario.setIdUsuario(claves.getInt(1));
                return usuario.getIdUsuario();
            }
        }
    }

    // Si los cupos no alcanzan, el UPDATE no modifica filas y se lanza un error
    private void descontarCupos(Connection cn, int idEvento, int cantidad) throws SQLException {
        String sql = "UPDATE evento SET cupos_disponibles = cupos_disponibles - ? " +
                     "WHERE id_evento=? AND cupos_disponibles >= ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idEvento);
            ps.setInt(3, cantidad);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No hay cupos suficientes para este evento.");
            }
        }
    }

    private void devolverCupos(Connection cn, int idEvento, int cantidad) throws SQLException {
        String sql = "UPDATE evento SET cupos_disponibles = cupos_disponibles + ? WHERE id_evento=?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idEvento);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("El evento no existe.");
            }
        }
    }
}
