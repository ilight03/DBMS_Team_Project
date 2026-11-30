package com.gansrealty.dao;

import com.gansrealty.db.Database;
import com.gansrealty.model.Client;
import java.sql.*;
import java.util.*;

public class ClientDao {

    // Load clients in ID order so table refreshes are predictable.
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

    // The % signs make this a contains search, so part of a name can match.
    public List<Client> searchByName(String name) throws SQLException {
        String sql = "SELECT ClientID, Name, HomeNo, CellNo, Email FROM Client "
            + "WHERE Name LIKE ? ORDER BY ClientID";
        List<Client> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Client(rs.getInt("ClientID"), rs.getString("Name"),
                        rs.getString("HomeNo"), rs.getString("CellNo"), rs.getString("Email")));
                }
            }
        }
        return list;
    }

    // MySQL creates the ClientID; return it so the screen can select the new row.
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

    // Return the number of changed rows so the screen can detect a missing ClientID.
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

    // Return 0 if no Client had this ID; foreign keys can reject deleting a referenced client.
    public int delete(int clientId) throws SQLException {
        String sql = "DELETE FROM Client WHERE ClientID=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            return ps.executeUpdate();
        }
    }
}