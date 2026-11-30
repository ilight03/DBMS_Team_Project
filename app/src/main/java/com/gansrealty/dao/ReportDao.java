package com.gansrealty.dao;

import com.gansrealty.db.Database;
import com.gansrealty.model.AgentListingCount;
import com.gansrealty.model.ListingReport;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportDao {

    // Joins Listing, Property, and Agent; returns listing address, agent, price, and status.
    public List<ListingReport> findListingReports() throws SQLException {
        String sql = "SELECT l.ListingID, "
            + "CONCAT(p.Street, IF(p.Unit = '', '', CONCAT(' Unit ', p.Unit)), "
            + "', ', p.City, ', ', p.State, ' ', p.Zip) AS PropertyAddress, "
            + "a.Name AS AgentName, l.AskingPrice, l.ListingStatus "
            + "FROM Listing l "
            + "JOIN Property p ON l.PropertyID = p.PropertyID "
            + "JOIN Agent a ON l.AgentID = a.AgentID "
            + "ORDER BY l.ListingID";
        List<ListingReport> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ListingReport(
                    rs.getInt("ListingID"),
                    rs.getString("PropertyAddress"),
                    rs.getString("AgentName"),
                    rs.getBigDecimal("AskingPrice"),
                    rs.getString("ListingStatus")));
            }
        }
        return list;
    }

    // Left-joins Listing and groups by Agent; returns each agent's listing count, including zero.
    public List<AgentListingCount> findAgentListingCounts() throws SQLException {
        String sql = "SELECT a.AgentID, a.Name AS AgentName, COUNT(l.ListingID) AS ListingCount "
            + "FROM Agent a "
            + "LEFT JOIN Listing l ON a.AgentID = l.AgentID "
            + "GROUP BY a.AgentID, a.Name "
            + "ORDER BY a.AgentID";
        List<AgentListingCount> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new AgentListingCount(
                    rs.getInt("AgentID"),
                    rs.getString("AgentName"),
                    rs.getLong("ListingCount")));
            }
        }
        return list;
    }
}
