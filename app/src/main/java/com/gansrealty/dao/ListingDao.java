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

    // Selects every Listing ordered by ListingID; returns the matching records.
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

    // Inserts the five listing fields; returns the generated ListingID.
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

    // Updates the five listing fields by ListingID; returns the affected row count.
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

    // Deletes the Listing matching ListingID; returns the affected row count.
    public int delete(int listingId) throws SQLException {
        String sql = "DELETE FROM Listing WHERE ListingID=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, listingId);
            return ps.executeUpdate();
        }
    }
}
