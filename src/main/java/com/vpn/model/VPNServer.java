package com.vpn.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a VPN server
 */
public class VPNServer implements Serializable, Comparable<VPNServer> {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String country;
    private String countryCode;
    private String city;
    private String address;
    private int port;
    private String protocol;
    private double latitude;
    private double longitude;
    private int load;
    private long ping;
    private boolean favorite;

    public VPNServer() {
    }

    public VPNServer(String name, String country, String address, int port, String protocol) {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.country = country;
        this.address = address;
        this.port = port;
        this.protocol = protocol;
        this.ping = -1;
        this.favorite = false;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public int getLoad() {
        return load;
    }

    public void setLoad(int load) {
        this.load = load;
    }

    public long getPing() {
        return ping;
    }

    public void setPing(long ping) {
        this.ping = ping;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    @Override
    public int compareTo(VPNServer other) {
        if (this.ping == -1)
            return 1;
        if (other.ping == -1)
            return -1;
        return Long.compare(this.ping, other.ping);
    }

    @Override
    public String toString() {
        return name + " (" + country + ") - " + address + ":" + port;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        VPNServer that = (VPNServer) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
