package com.gansrealty.dao;

import com.gansrealty.db.Database;
import com.gansrealty.model.Sale;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SaleDao {

    // Selects every Sale ordered by SaleID; returns the matching records.
    public List<Sale> findAll() throws SQLException {
        String sql = "SELECT SaleID, ListingID, BuyerID, SellerID, AgentID, "
            + "FinalSalePrice, SaleDate FROM Sale ORDER BY SaleID";
        List<Sale> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Sale(
                    rs.getInt("SaleID"),
                    rs.getInt("ListingID"),
                    rs.getInt("BuyerID"),
                    rs.getInt("SellerID"),
                    rs.getInt("AgentID"),
                    rs.getBigDecimal("FinalSalePrice"),
                    rs.getDate("SaleDate").toLocalDate()));
            }
        }
        return list;
    }

    // Inserts ListingID, BuyerID, SellerID, AgentID, FinalSalePrice, and SaleDate;
    // returns the generated SaleID. The database triggers update the listing and property.
    public int insert(Sale sale) throws SQLException {
        String sql = "INSERT INTO Sale "
            + "(ListingID, BuyerID, SellerID, AgentID, FinalSalePrice, SaleDate) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, sale.listingId());
            ps.setInt(2, sale.buyerId());
            ps.setInt(3, sale.sellerId());
            ps.setInt(4, sale.agentId());
            ps.setBigDecimal(5, sale.finalSalePrice());
            ps.setDate(6, java.sql.Date.valueOf(sale.saleDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Inserting Sale did not return a SaleID.");
            }
        }
    }
}
