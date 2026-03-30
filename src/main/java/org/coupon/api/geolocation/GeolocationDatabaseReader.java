package org.coupon.api.geolocation;

import com.maxmind.geoip2.DatabaseReader;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Produces;

import java.io.File;
import java.io.IOException;

@ApplicationScoped
public class GeolocationDatabaseReader {

    private DatabaseReader reader;

    @PostConstruct
    public void init() {
        try {
            File database = new File("src/main/resources/GeoLite2-Country.mmdb");
            this.reader = new DatabaseReader.Builder(database).build();
        } catch (IOException e) {
            throw new RuntimeException("Unable to start GeolocationService", e);
        }
    }

    @Produces
    @ApplicationScoped
    public DatabaseReader getReader() {
        return this.reader;
    }
}
