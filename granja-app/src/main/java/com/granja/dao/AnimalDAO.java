package com.granja.dao;

import com.granja.database.Database;
import com.granja.model.Animal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnimalDAO {

    public List<Animal> findAll() throws SQLException {
        List<Animal> list = new ArrayList<>();
        String sql = "SELECT id, nombre, especie, edad FROM animales ORDER BY id";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Animal(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("especie"),
                        rs.getInt("edad")
                ));
            }
        }
        return list;
    }

    public Animal insert(Animal a) throws SQLException {
        String sql = "INSERT INTO animales (nombre, especie, edad) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getEspecie());
            ps.setInt(3, a.getEdad());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    a.setId(keys.getInt(1));
                }
            }
        }
        return a;
    }

    public boolean update(Animal a) throws SQLException {
        String sql = "UPDATE animales SET nombre=?, especie=?, edad=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getEspecie());
            ps.setInt(3, a.getEdad());
            ps.setInt(4, a.getId());
            int rows = ps.executeUpdate();
            return rows > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM animales WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows > 0;
        }
    }
}
