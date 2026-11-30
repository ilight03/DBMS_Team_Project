package com.gansrealty.dao;

import com.gansrealty.db.Database;
import com.gansrealty.model.Client;
import java.sql.*;
import java.util.*;

public class ClientDao {

    public List<Client> findAll() throws SQLException {
        String sql = "SELECT ClientID, Name, HomeNo, CellNo, Email FROM Client ORDER BY ClientID";
        List<Client> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Client(rs.getInt("ClientID"), rs.getString("Name"),
                    rs.getString("HomeNo"), rs.getString("CellNo"), rs.getString("Email")));
            }
        }
        return list;
    }

    public int insert(Client cl) throws SQLException {
        String sql = "INSERT INTO Client (Name, HomeNo, CellNo, Email) VALUES (?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cl.name());
            ps.setString(2, cl.homeNo());
            ps.setString(3, cl.cellNo());
            ps.setString(4, cl.email());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public int update(Client cl) throws SQLException {
        String sql = "UPDATE Client SET Name=?, HomeNo=?, CellNo=?, Email=? WHERE ClientID=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cl.name());
            ps.setString(2, cl.homeNo());
            ps.setString(3, cl.cellNo());
            ps.setString(4, cl.email());
            ps.setInt(5, cl.clientId());
            return ps.executeUpdate();
        }
    }

    public int delete(int clientId) throws SQLException {
        String sql = "DELETE FROM Client WHERE ClientID=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            return ps.executeUpdate();
        }
    }
}