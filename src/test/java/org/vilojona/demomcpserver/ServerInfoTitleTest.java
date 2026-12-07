package org.vilojona.demomcpserver;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import io.quarkiverse.mcp.server.test.McpAssured;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class ServerInfoTitleTest {

    @Test
    void serverTitleIsAdvertisedDuringInitialize() {
        McpAssured.McpStreamableTestClient client = McpAssured.newConnectedStreamableClient();
        try {
            assertEquals("Demostracion del servidor MCP", client.initResult().serverTitle());
        } finally {
            client.disconnect();
        }
    }
}
