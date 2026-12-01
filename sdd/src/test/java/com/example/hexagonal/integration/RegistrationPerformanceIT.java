package com.example.hexagonal.integration;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

class RegistrationPerformanceIT extends IntegrationTestBase {
    private record Sample(String cpf, String zipCode, int expectedStatus) {
    }

    @Test
    void meetsResponseTargetForMixedWorkload() throws Exception {
        WIREMOCK.stubFor(get(urlEqualTo("/addresses/01310100")).willReturn(okJson(
                "{\"street\":\"Rua\",\"city\":\"Cidade\",\"state\":\"Estado\"}")));
        WIREMOCK.stubFor(get(urlEqualTo("/addresses/99999000")).willReturn(notFound()));
        WIREMOCK.stubFor(get(urlEqualTo("/addresses/99999001")).willReturn(serverError()));
        assertEquals(201, post(request("12345678909", "01310100")).statusCode());
        List<Sample> samples = new ArrayList<>();
        for (int i = 0; i < 800; i++) {
            samples.add(new Sample(cpf(100000000 + i), "01310100", 201));
        }
        for (int i = 0; i < 50; i++) {
            samples.add(new Sample("11111111111", "01310100", 400));
            samples.add(new Sample(cpf(200000000 + i), "99999000", 404));
            samples.add(new Sample("12345678909", "01310100", 409));
            samples.add(new Sample(cpf(300000000 + i), "99999001", 503));
        }
        Collections.shuffle(samples, new Random(42));
        List<Callable<Boolean>> calls = samples.stream().<Callable<Boolean>>map(sample -> () -> {
            long start = System.nanoTime();
            var response = post(request(sample.cpf(), sample.zipCode()));
            long elapsed = System.nanoTime() - start;
            assertEquals(sample.expectedStatus(), response.statusCode());
            return elapsed <= TimeUnit.SECONDS.toNanos(5);
        }).toList();
        int withinTarget = 0;
        try (var executor = Executors.newFixedThreadPool(10)) {
            for (var result : executor.invokeAll(calls)) {
                if (result.get()) {
                    withinTarget++;
                }
            }
        }
        System.out.printf("Performance: OS=%s Java=%s requests=%d success=800 errors=200 concurrency=10 within5s=%d%n",
                System.getProperty("os.name"), System.getProperty("java.version"), samples.size(), withinTarget);
        assertEquals(801, count());
        assertTrue(withinTarget >= 950, "Fewer than 95% of responses completed within 5 seconds");
    }

    private String request(String cpf, String zipCode) {
        return "{\"name\":\"Maria\",\"cpf\":\"" + cpf + "\",\"zipCode\":\"" + zipCode + "\"}";
    }

    private String cpf(int base) {
        String digits = String.format(Locale.ROOT, "%09d", base);
        digits += checkDigit(digits);
        return digits + checkDigit(digits);
    }

    private int checkDigit(String digits) {
        int sum = 0;
        for (int i = 0; i < digits.length(); i++) {
            sum += (digits.charAt(i) - '0') * (digits.length() + 1 - i);
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}
