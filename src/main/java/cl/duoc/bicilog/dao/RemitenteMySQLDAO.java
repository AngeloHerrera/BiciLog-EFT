package cl.duoc.bicilog.dao;

import cl.duoc.bicilog.conexion.ConexionBD;
import cl.duoc.bicilog.exception.PersistenciaException;
import cl.duoc.bicilog.exception.ValidacionException;
import cl.duoc.bicilog.model.Remitente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RemitenteMySQLDAO implements RemitenteDAO {

    @Override
    public List<Remitente> obtenerTodos() throws PersistenciaException {
        List<Remitente> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre, correo FROM remitente ORDER BY codigo";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Remitente(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                ));
            }
            return lista;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("No se pudieron listar los remitentes: " + e.getMessage(), e);
        }
    }

    @Override
    public Remitente buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT codigo, nombre, correo FROM remitente WHERE codigo = ?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Remitente(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    );
                }
                return null;
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al consultar remitente: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Remitente remitente) throws PersistenciaException {
        String sql = "INSERT INTO remitente (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, remitente.getCodigo());
            ps.setString(2, remitente.getNombre());
            ps.setString(3, remitente.getCorreo());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo registrar el remitente en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar remitente (posible código o correo duplicado): " + e.getMessage(), e);
        }
    }
}
