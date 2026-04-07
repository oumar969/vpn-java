package com.vpn.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a connection log entry
 */
public class ConnectionLog implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String serverName;
    private LocalDateTime connectTime;
    private LocalDateTime disconnectTime;
    private long duration;
    private String status;
    private long dataUsed;

    public ConnectionLog() {
    }

    public ConnectionLog(String serverName, LocalDateTime connectTime) {
        this.id = java.util.UUID.randomUUID().toString();
        this.serverName = serverName;
        this.connectTime = connectTime;
        this.status = "ACTIVE";
        this.dataUsed = 0;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getServerName() {
        return serverName;
    }

    public void setServerName(String serverName) {
        this.serverName = serverName;
    }

    public LocalDateTime getConnectTime() {
        return connectTime;
    }

    public void setConnectTime(LocalDateTime connectTime) {
        this.connectTime = connectTime;
    }

    public LocalDateTime getDisconnectTime() {
        return disconnectTime;
    }

    public void setDisconnectTime(LocalDateTime disconnectTime) {
        this.disconnectTime = disconnectTime;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getDataUsed() {
        return dataUsed;
    }

    public void setDataUsed(long dataUsed) {
        this.dataUsed = dataUsed;
    }

    @Override
    public String toString() {
        return String.format("%s - %s (Duration: %d minutes)", serverName, connectTime, duration / 60);
    }
}
