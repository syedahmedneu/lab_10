package com.mycompany.lab_10;

import com.mycompany.lab_10.dao.Repositories;
import com.mycompany.lab_10.dao.jdbc.Database;
import com.mycompany.lab_10.dao.jdbc.JdbcDaos;
import com.mycompany.lab_10.dao.jdbc.SchemaInstaller;
import com.mycompany.lab_10.dao.memory.MemoryDaos;
import com.mycompany.lab_10.dao.memory.SampleData;
import com.mycompany.lab_10.service.Services;
import java.nio.file.Files;
import java.time.Clock;

/**
 * Application-wide wiring: one set of services shared by all controllers. When
 * {@code config/db.properties} exists the services run on MySQL; otherwise they run on an
 * in-memory store pre-loaded with demo data.
 *
 * @author syedahmed
 * @version 1.0
 */
public final class AppContext {

    private static Services services;

    private AppContext() {
    }

    /**
     * @return the shared services, created on first use
     */
    public static synchronized Services services() {
        if (services == null) {
            Clock clock = Clock.systemDefaultZone();
            services = new Services(Files.isReadable(Database.CONFIG_FILE) ? mysql(clock) : memory(clock), clock);
        }
        return services;
    }

    private static Repositories memory(Clock clock) {
        MemoryDaos daos = new MemoryDaos();
        SampleData.load(daos.repositories(), clock);
        return daos.repositories();
    }

    private static Repositories mysql(Clock clock) {
        Database db = Database.fromConfigFile();
        SchemaInstaller.install(db);
        Repositories repos = new JdbcDaos(db).repositories();
        if (SchemaInstaller.isEmpty(db)) {
            SampleData.load(repos, clock);
        }
        return repos;
    }
}
