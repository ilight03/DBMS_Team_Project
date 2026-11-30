package com.gansrealty.app;

import com.gansrealty.dao.AgentDao;
import com.gansrealty.dao.AppointmentDao;
import com.gansrealty.dao.ClientDao;
import com.gansrealty.dao.ListingDao;
import com.gansrealty.dao.PropertyDao;
import com.gansrealty.dao.SaleDao;
import java.sql.SQLException;

public class DaoCountDemo {
    public static void main(String[] args) throws SQLException {
        System.out.println("Client: " + new ClientDao().findAll().size());
        System.out.println("Agent: " + new AgentDao().findAll().size());
        System.out.println("Property: " + new PropertyDao().findAll().size());
        System.out.println("Listing: " + new ListingDao().findAll().size());
        System.out.println("Appointment: " + new AppointmentDao().findAll().size());
        System.out.println("Sale: " + new SaleDao().findAll().size());
    }
}
