package cl.duoc.carreteras.dao;

import cl.duoc.carreteras.conexion.ConexionBD;
import cl.duoc.carreteras.model.Carretera;
import cl.duoc.carreteras.model.CarreteraConcesionada;
import cl.duoc.carreteras.model.CarreteraEstatal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarreteraDAOMySql implements CarreteraDAO {

    private static final int TIPO_CONCESIONADA = 1;
    private static final int TIPO_ESTATAL = 2;

    private static final String SQL_LISTAR =
            "SELECT id,id_tipo, codigo, numero_pistas,longitud_km,tarifa_peaje, iluminada, tag_habilitado, altitud_maxima FROM carretera ORDER BY id";
    private static final String SQL_INSERTAR=
            "INSERT INTO carretera (id_tipo, codigo, numero_pistas, longitud_km, tarifa_peaje, iluminada, tag_habilitado, altitud_maxima) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE carretera SET id_tipo = ?, codigo = ?, numero_pistas = ?, longitud_km = ?, tarifa_peaje = ?, iluminada = ?, tag_habilitado = ?, altitud_maxima = ? WHERE id = ?";

    private static final String SQL_ELIMINAR=
            "DELETE FROM carretera WHERE id = ? ";


    @Override
    public List<Carretera> obtenerTodos() throws PersistenciaException {
        List<Carretera> carreteras = new ArrayList<>();
        try(Connection con = ConexionBD.getConnection();
            // PreparedStatement ps = con.prepareStatement("SELECT * FROM carretera");
            PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
            ResultSet rs = ps.executeQuery()){
            while (rs.next()){
                // Tenemos 2 metodos uno agregar los datos dentro de obtenerTodos,
                // lo que nos limita solo 1 consulta diferenciada. Aca deberia ir los datos que ingresamos
                // en carreterasMapper todo lo que esta dentro del if va a aca
                // De lo contrario usamos el CarreteraMapper y continuamos con la linea 40 de aca.
                carreteras.add(CarreteraMapper.mapear(rs));
            }
            return carreteras;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener los participantes", e);
        }
    }

    @Override
    public void insertar(Carretera carretera) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            asignarParametros(ps, carretera);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la carretera.", e);
        }

    }



    @Override
    public void actualizar(Carretera carretera) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            asignarParametros(ps, carretera);
            ps.setInt(9, carretera.getId());
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la carretera.", e);
        }
    }

    private void asignarParametros(PreparedStatement ps, Carretera p) throws SQLException {

        ps.setString(2, p.getCodigo());
        ps.setInt(3, p.getNumeroPistas());
        ps.setDouble(4, p.getLongitudKm());

        if (p instanceof CarreteraConcesionada a) {
            ps.setInt(1, TIPO_CONCESIONADA);
            ps.setDouble(5, a.getTarifaPeaje());
            ps.setBoolean(6, a.isIluminada());
            ps.setBoolean(7, a.isTagHabilitado());
            ps.setNull(8, Types.DECIMAL);

        } else if (p instanceof CarreteraEstatal n) {
            ps.setInt(1, TIPO_ESTATAL);
            ps.setNull(5, Types.DECIMAL);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setDouble(8, n.getAltitudMaxima());
        } else {
            throw new SQLException("Tipo de carretera no soportado: ");
        }

    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();

             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el participante.", e);
        }
    }







}
