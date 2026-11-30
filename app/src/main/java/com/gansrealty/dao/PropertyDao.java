package com.gansrealty.dao;

import com.gansrealty.db.Database;
import com.gansrealty.model.Property;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PropertyDao {

    // Load properties in ID order.
    public List<Property> findAll() throws SQLException {
        String sql = "SELECT PropertyID, OwnerID, Street, Unit, City, State, Zip, "
            + "PropertyType, Characteristics FROM Property ORDER BY PropertyID";
        List<Property> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Property(
                    rs.getInt("PropertyID"),
                    rs.getInt("OwnerID"),
                    rs.getString("Street"),
                    rs.getString("Unit"),
                    rs.getString("City"),
                    rs.getString("State"),
                    rs.getString("Zip"),
                    rs.getString("PropertyType"),
                    rs.getString("Characteristics")));
            }
        }
        return list;
    }

    // For a property without a unit, callers must pass an empty string rather than null.
    public int insert(Property property) throws SQLException {
        String sql = "INSERT INTO Property "
            + "(OwnerID, Street, Unit, City, State, Zip, PropertyType, Characteristics) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, property.ownerId());
            ps.setString(2, property.street());
            ps.setString(3, property.unit());
            ps.setString(4, property.city());
            ps.setString(5, property.state());
            ps.setString(6, property.zip());
            ps.setString(7, property.propertyType());
            ps.setString(8, property.characteristics());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Inserting Property did not return a PropertyID.");
            }
        }
    }

    // Update by PropertyID and return the number of rows changed.
    public int update(Property property) throws SQLException {
        String sql = "UPDATE Property SET OwnerID=?, Street=?, Unit=?, City=?, State=?, "
            + "Zip=?, PropertyType=?, Characteristics=? WHERE PropertyID=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, property.ownerId());
            ps.setString(2, property.street());
            ps.setString(3, property.unit());
            ps.setString(4, property.city());
            ps.setString(5, property.state());
            ps.setString(6, property.zip());
            ps.setString(7, property.propertyType());
            ps.setString(8, property.characteristics());
            ps.setInt(9, property.propertyId());
            return ps.executeUpdate();
        }
    }

    // Delete by primary key; a listing may prevent this through its foreign key.
    public int delete(int propertyId) throws SQLException {
        String sql = "DELETE FROM Property WHERE PropertyID=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, propertyId);
            return ps.executeUpdate();
        }
    }
}
