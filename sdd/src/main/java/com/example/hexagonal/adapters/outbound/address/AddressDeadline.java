package com.example.hexagonal.adapters.outbound.address;

import feign.Client;
import feign.Request;
import feign.Response;

import java.io.IOException;
import java.net.URI;
import java.net.SocketTimeoutException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class AddressDeadline implements Client {
    private static final Duration TIMEOUT = Duration.ofSeconds(2);
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final Semaphore permits = new Semaphore(32);

    @Override
    public Response execute(Request request, Request.Options options) throws IOException {
        if (!permits.tryAcquire()) {
            throw new IOException("Address client capacity exceeded");
        }
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(request.url())).timeout(TIMEOUT).GET();
            request.headers().forEach((name, values) -> values.forEach(value -> builder.header(name, value)));
            var future = client.sendAsync(builder.build(), HttpResponse.BodyHandlers.ofByteArray());
            try {
                var response = future.get(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);
                Map<String, Collection<String>> headers = new LinkedHashMap<>();
                response.headers().map().forEach(headers::put);
                return Response.builder().request(request).status(response.statusCode()).headers(headers)
                        .body(response.body()).build();
            } catch (TimeoutException exception) {
                future.cancel(true);
                SocketTimeoutException timeout = new SocketTimeoutException("Address request timed out");
                timeout.initCause(exception);
                throw timeout;
            } catch (InterruptedException exception) {
                future.cancel(true);
                Thread.currentThread().interrupt();
                throw new IOException("Address request interrupted", exception);
            } catch (ExecutionException exception) {
                if (exception.getCause() instanceof java.net.http.HttpTimeoutException) {
                    SocketTimeoutException timeout = new SocketTimeoutException("Address request timed out");
                    timeout.initCause(exception.getCause());
                    throw timeout;
                }
                throw new IOException("Address request failed", exception.getCause());
            }
        } finally {
            permits.release();
        }
    }
}
