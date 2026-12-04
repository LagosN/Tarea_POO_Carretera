package cl.duoc.carreteras.dao;

import cl.duoc.carreteras.model.Carretera;
import cl.duoc.carreteras.model.CarreteraConcesionada;
import cl.duoc.carreteras.model.CarreteraEstatal;

import java.sql.ResultSet;
import java.sql.SQLException;


public class CarreteraMapper {

    public static Carretera mapear(ResultSet rs) throws SQLException {
        // Las sentencias de nombre deben estar en pascal_case (todo minuscula)
        //Datos de clase padre
        // Creamos el la clase y para que integre los datos base (id, codigo,pistas,longitud)
        Carretera carretera;
        int id = rs.getInt("id");
        String codigo = rs.getString("codigo");
        int numeroPistas = rs.getInt("numero_pistas");
        double longitudKm = rs.getDouble("longitud_km");

        int tipo = rs.getInt("id_tipo");
        //Validacion de tipo 1 o 2 para agregar a los hijos
        if(tipo == 1){
            // Datos de hijo Concesionada
            double tarifaPeaje = rs.getDouble("tarifa_peaje");
            boolean iluminada = rs.getBoolean("iluminada");
            boolean tagHabilitado = rs.getBoolean("tag_habilitado");
            // Se crea el objeto ya teniendo los datos disponibles
            CarreteraConcesionada c = new CarreteraConcesionada(codigo, numeroPistas, longitudKm, tarifaPeaje, iluminada);
            //Esta es el "Requisito o regla de negocio" que necesitaremos cumplir,
            // este metodo (setTagHabilitado) es propio de Concesionada
            c.setTagHabilitado(tagHabilitado);
            carretera = c;
        // SI no es tipo 1 sera
            // 2 por lo que agregamos datos de Estatal y su atributo
        }else{
            double altitudMaxima = rs.getDouble("altitud_maxima");
            carretera = new CarreteraEstatal(codigo, numeroPistas, longitudKm, altitudMaxima);
        }
        carretera.setId(id);
        return carretera;
    }


}