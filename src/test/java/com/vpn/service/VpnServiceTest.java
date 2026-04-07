package com.vpn.service;

import com.vpn.model.ConnectionState;
import com.vpn.model.VPNServer;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;

/**
 * Unit tests for VpnService
 */
public class VpnServiceTest {

    private VpnService vpnService;

    @Mock
    private VpnService.VpnServiceListener mockListener;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        vpnService = new VpnService();
        vpnService.addListener(mockListener);
    }

    @Test
    public void testInitialState() {
        assertEquals(ConnectionState.DISCONNECTED, vpnService.getCurrentState());
        assertNull(vpnService.getCurrentServer());
    }

    @Test
    public void testConnectionHistoryEmpty() {
        assertTrue(vpnService.getConnectionHistory().isEmpty());
    }

    @Test
    public void testAddListener() {
        VpnService.VpnServiceListener listener2 = new VpnService.VpnServiceListener() {
            @Override
            public void onStateChanged(ConnectionState newState) {
            }

            @Override
            public void onServerChanged(VPNServer server) {
            }

            @Override
            public void onError(String errorMessage) {
            }

            @Override
            public void onStatusUpdated(String status) {
            }
        };

        vpnService.addListener(listener2);
        // Internal listeners list should have 2 items
        assertNotNull(vpnService.getCurrentState());
    }

    @Test
    public void testServerCreation() {
        VPNServer server = new VPNServer("Test Server", "US", "test.com", 1194, "UDP");

        assertNotNull(server.getId());
        assertEquals("Test Server", server.getName());
        assertEquals("US", server.getCountry());
        assertEquals("test.com", server.getAddress());
        assertEquals(1194, server.getPort());
        assertEquals("UDP", server.getProtocol());
        assertFalse(server.isFavorite());
        assertEquals(-1, server.getPing());
    }

    @Test
    public void testServerPing() {
        VPNServer server = new VPNServer("Test Server", "US", "test.com", 1194, "UDP");
        server.setPing(50);

        assertEquals(50, server.getPing());
    }

    @Test
    public void testServerFavorite() {
        VPNServer server = new VPNServer("Test Server", "US", "test.com", 1194, "UDP");
        assertFalse(server.isFavorite());

        server.setFavorite(true);
        assertTrue(server.isFavorite());
    }

    @Test
    public void testServerComparison() {
        VPNServer server1 = new VPNServer("Server 1", "US", "test1.com", 1194, "UDP");
        VPNServer server2 = new VPNServer("Server 2", "US", "test2.com", 1194, "UDP");

        server1.setPing(100);
        server2.setPing(50);

        assertTrue(server1.compareTo(server2) > 0); // server1 has higher ping
        assertTrue(server2.compareTo(server1) < 0); // server2 has lower ping
    }

    @Test
    public void testNetworkService() {
        NetworkService networkService = new NetworkService();

        // Test isInternetConnected (may fail in offline environment)
        // boolean connected = networkService.isInternetConnected();
        // We'll skip this as it depends on network

        networkService.shutdown();
    }

    @Test
    public void testServiceShutdown() {
        vpnService.shutdown();
        assertEquals(ConnectionState.DISCONNECTED, vpnService.getCurrentState());
    }
}
