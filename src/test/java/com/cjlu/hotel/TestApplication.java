package com.cjlu.hotel;

import com.cjlu.hotel.app.ApplicationContext;
import com.cjlu.hotel.database.DatabaseManager;

import java.util.UUID;

final class TestApplication {

    private TestApplication() {
    }

    static Fixture create() {
        String databaseName = "hotelTest" + UUID.randomUUID().toString().replace("-", "");
        DatabaseManager database = DatabaseManager.createForUrl(
                "jdbc:derby:memory:" + databaseName + ";create=true");
        ApplicationContext context = new ApplicationContext(database);
        return new Fixture(databaseName, database, context);
    }

    record Fixture(String databaseName, DatabaseManager database, ApplicationContext context) {
    }
}
