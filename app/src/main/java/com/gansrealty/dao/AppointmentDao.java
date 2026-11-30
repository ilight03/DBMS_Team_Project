package com.gansrealty.dao;

import com.gansrealty.db.Database;
import com.gansrealty.model.Appointment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDao {

    // Load appointments in ID order and convert the SQL date/time values to Java time types.
    public List<Appointment> findAll() throws SQLException {
        String sql = "SELECT AppointmentID, ClientID, ListingID, ApptDate, StartTime, EndTime "
            + "FROM Appointment ORDER BY AppointmentID";
        List<Appointment> list = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Appointment(
                    rs.getInt("AppointmentID"),
                    rs.getInt("ClientID"),
                    rs.getInt("ListingID"),
                    rs.getDate("ApptDate").toLocalDate(),
                    rs.getTime("StartTime").toLocalTime(),
                    rs.getTime("EndTime").toLocalTime()));
            }
        }
        return list;
    }

    // Appointment stores ListingID, not AgentID; the database trigger checks the listing's agent.
    public int insert(Appointment appointment) throws SQLException {
        String sql = "INSERT INTO Appointment "
            + "(ClientID, ListingID, ApptDate, StartTime, EndTime) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, appointment.clientId());
            ps.setInt(2, appointment.listingId());
            ps.setDate(3, java.sql.Date.valueOf(appointment.apptDate()));
            ps.setTime(4, java.sql.Time.valueOf(appointment.startTime()));
            ps.setTime(5, java.sql.Time.valueOf(appointment.endTime()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Inserting Appointment did not return an AppointmentID.");
            }
        }
    }

    // Return the number of changed rows; the database trigger also checks for booking conflicts.
    public int update(Appointment appointment) throws SQLException {
        String sql = "UPDATE Appointment SET ClientID=?, ListingID=?, ApptDate=?, "
            + "StartTime=?, EndTime=? WHERE AppointmentID=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, appointment.clientId());
            ps.setInt(2, appointment.listingId());
            ps.setDate(3, java.sql.Date.valueOf(appointment.apptDate()));
            ps.setTime(4, java.sql.Time.valueOf(appointment.startTime()));
            ps.setTime(5, java.sql.Time.valueOf(appointment.endTime()));
            ps.setInt(6, appointment.appointmentId());
            return ps.executeUpdate();
        }
    }

    // Delete by primary key and return the number of rows removed.
    public int delete(int appointmentId) throws SQLException {
        String sql = "DELETE FROM Appointment WHERE AppointmentID=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            return ps.executeUpdate();
        }
    }
}
