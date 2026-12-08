package vn.bully.server.support;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class ConfigTest {
    @TempDir Path directory;
    @Test void unicodePropertiesAreLoadedAndCommandLineWins() throws Exception {
        Path file = directory.resolve("client.properties");
        Files.writeString(file, "id=client-1\nusername=Nguyễn Văn An\nworker=192.168.1.10:9100\n");
        var config = new Config(new String[]{"--id", "client-2", "--config", file.toString(), "--headless"});
        assertEquals("Nguyễn Văn An", config.get("username", ""));
        assertEquals("client-2", config.get("id", ""));
        assertEquals("192.168.1.10", config.worker().host()); assertTrue(config.headless());
    }
    @Test void invalidNodeConfigurationIsRejected() throws Exception {
        assertTrue(new Config(new String[]{}).nodes().isEmpty());
        var config = new Config(new String[]{"--servers", "1@127.0.0.1:9001,1@127.0.0.1:9002"});
        assertThrows(IllegalArgumentException.class, config::nodes);
        assertEquals(0, new Config(new String[]{"--servers", "0@127.0.0.1:9001"}).nodes().get(0).id());
        assertThrows(IllegalArgumentException.class,
            () -> new Config(new String[]{"--servers", "-1@127.0.0.1:9001"}).nodes());
        assertThrows(IllegalArgumentException.class, () -> NodeAddress.parse("1@127.0.0.1:70000"));
        assertThrows(IllegalArgumentException.class, () -> new Config(new String[]{"--id"}));
        assertThrows(IllegalArgumentException.class,
            () -> new Config(new String[]{"--discovery-group", "127.0.0.1"}).discoveryGroup());
        assertThrows(IllegalArgumentException.class,
            () -> new Config(new String[]{"--discovery-enabled", "yes"}).flag("discovery-enabled", true));
    }
    @Test void networkBindingAndPortRangesAreValidated() throws Exception {
        var loopback = new Config(new String[]{"--bind-address", "127.0.0.1", "--port", "9100", "--local-port", "0"});
        assertTrue(loopback.bindAddress().isLoopbackAddress());
        assertEquals(9100, loopback.port("port", 9001, false));
        assertEquals(0, loopback.port("local-port", 0, true));
        assertTrue(new Config(new String[]{}).bindAddress().isAnyLocalAddress());
        assertThrows(IllegalArgumentException.class, () -> new Config(new String[]{"--bind-address", "203.0.113.123"}).bindAddress());
        assertThrows(IllegalArgumentException.class, () -> new Config(new String[]{"--port", "0"}).port("port", 9100, false));
        assertThrows(IllegalArgumentException.class, () -> new Config(new String[]{"--port", "65536"}).port("port", 9100, false));
    }
}
