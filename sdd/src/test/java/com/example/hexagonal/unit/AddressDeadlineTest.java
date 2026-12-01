package com.example.hexagonal.unit;

import com.example.hexagonal.adapters.outbound.address.AddressDeadline;
import com.sun.net.httpserver.HttpServer;
import feign.Request;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class AddressDeadlineTest {
    @Test
    void reportsConnectionFailure() throws Exception {
        int port;
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        assertThrows(IOException.class, () -> new AddressDeadline().execute(request(port), new Request.Options()));
    }

    @Test
    void cancelsRequestWhenInterrupted() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        server.createContext("/", exchange -> {
            started.countDown();
            try {
                release.await();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            } finally {
                exchange.close();
            }
        });
        server.start();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread worker = new Thread(() -> {
            try {
                new AddressDeadline().execute(request(server.getAddress().getPort()), new Request.Options());
            } catch (IOException exception) {
                failure.set(exception);
            }
        });
        try {
            worker.start();
            assertTrue(started.await(5, TimeUnit.SECONDS));
            worker.interrupt();
            worker.join(3000);
            assertFalse(worker.isAlive());
            assertInstanceOf(IOException.class, failure.get());
            assertTrue(worker.isInterrupted());
        } finally {
            release.countDown();
            server.stop(0);
        }
    }

    private Request request(int port) {
        return Request.create(Request.HttpMethod.GET, "http://127.0.0.1:" + port + "/", Map.of(), null,
                StandardCharsets.UTF_8, null);
    }
}
