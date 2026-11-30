package com.gansrealty.dao;

import com.gansrealty.db.Database;
import com.gansrealty.model.Agent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AgentDao {

    // Load agents in ID order so the table stays in a predictable order.
    public List<Agent> findAll() throws SQLException {
        String sql = "SELECT AgentID, Name, PhoneNo, Email FROM Agent ORDER BY AgentID";
        List<Agent> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Agent(
                    rs.getInt("AgentID"),
                    rs.getString("Name"),
                    rs.getString("PhoneNo"),
                    rs.getString("Email")));
            }
        }
        return list;
    }

    // MySQL creates the AgentID; return it so the screen can identify the new row.
    public int insert(Agent agent) throws SQLException {
        String sql = "INSERT INTO Agent (Name, PhoneNo, Email) VALUES (?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, agent.name());
            ps.setString(2, agent.phoneNo());
            ps.setString(3, agent.email());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Inserting Agent did not return an AgentID.");
            }
        }
    }

    // Return the number of changed rows so the screen can detect a missing AgentID.
    public int update(Agent agent) throws SQLException {
        String sql = "UPDATE Agent SET Name=?, PhoneNo=?, Email=? WHERE AgentID=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, agent.name());
            ps.setString(2, agent.phoneNo());
            ps.setString(3, agent.email());
            ps.setInt(4, agent.agentId());
            return ps.executeUpdate();
        }
    }

    // Return 0 if no Agent had this ID; foreign keys can reject deleting a referenced agent.
    public int delete(int agentId) throws SQLException {
        String sql = "DELETE FROM Agent WHERE AgentID=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, agentId);
            return ps.executeUpdate();
        }
    }
}
