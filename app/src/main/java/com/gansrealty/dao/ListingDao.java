package com.gansrealty.dao;

import com.gansrealty.db.Database;
import com.gansrealty.model.Listing;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ListingDao {

    // Load listings in ID order for the report and appointment/sale choices.
    public List<Listing> findAll() throws SQLException {
        String sql = "SELECT ListingID, PropertyID, AgentID, AskingPrice, ListingDate, "
            + "ListingStatus FROM Listing ORDER BY ListingID";
        List<Listing> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Listing(
                    rs.getInt("ListingID"),
                    rs.getInt("PropertyID"),
                    rs.getInt("AgentID"),
                    rs.getBigDecimal("AskingPrice"),
                    rs.getDate("ListingDate").toLocalDate(),
                    rs.getString("ListingStatus")));
            }
        }
        return list;
    }

    // MySQL calculates ActiveProperty, so only the five stored listing fields are inserted.
    public int insert(Listing listing) throws SQLException {
        String sql = "INSERT INTO Listing "
            + "(PropertyID, AgentID, AskingPrice, ListingDate, ListingStatus) "
            + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, listing.propertyId());
            ps.setInt(2, listing.agentId());
            ps.setBigDecimal(3, listing.askingPrice());
            ps.setDate(4, java.sql.Date.valueOf(listing.listingDate()));
            ps.setString(5, listing.listingStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Inserting Listing did not return a ListingID.");
            }
        }
    }

    // Update by ListingID and return the number of rows changed.
    public int update(Listing listing) throws SQLException {
        String sql = "UPDATE Listing SET PropertyID=?, AgentID=?, AskingPrice=?, "
            + "ListingDate=?, ListingStatus=? WHERE ListingID=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, listing.propertyId());
            ps.setInt(2, listing.agentId());
            ps.setBigDecimal(3, listing.askingPrice());
            ps.setDate(4, java.sql.Date.valueOf(listing.listingDate()));
            ps.setString(5, listing.listingStatus());
            ps.setInt(6, listing.listingId());
            return ps.executeUpdate();
        }
    }

    // Delete by primary key; appointments or sales may prevent this through foreign keys.
    public int delete(int listingId) throws SQLException {
        String sql = "DELETE FROM Listing WHERE ListingID=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, listingId);
            return ps.executeUpdate();
        }
    }
}
