package com.gansrealty.app;

import com.gansrealty.model.Client;
import com.gansrealty.dao.ClientDao;

public class ClientDemo {
    public static void main(String[] args) throws Exception {
        new ClientDao().findAll().forEach(System.out::println);

    }
}
