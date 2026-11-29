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
}