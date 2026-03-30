package org.coupon.api.geolocation;


import com.maxmind.geoip2.model.CountryResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.net.InetAddress;

@ApplicationScoped
public class GeolocationService {

    @Inject
    private GeolocationDatabaseReader reader;

    public String getCountryCode(String ip) {
        try {
            InetAddress ipAddress = InetAddress.getByName(ip);
            CountryResponse response = reader.getReader().country(ipAddress);
            if (response != null) {
                return response.getCountry().getIsoCode();
            } else  {
                return null;
            }
        } catch (Exception e) {
            throw new RuntimeException("Could not get country code for ip " + ip, e);
        }
    }
}