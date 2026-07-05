package com.example.ssltruststoredemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

@SpringBootApplication
public class SslTruststoreDemoApplication {

    public static void main(String[] args) throws IOException {
        importTruststore();
        SpringApplication.run(SslTruststoreDemoApplication.class, args);
    }

    private static void importTruststore() throws IOException {
        File trustStoreFile = File.createTempFile("truststore", ".p12");
        trustStoreFile.deleteOnExit();
        try (InputStream in = SslTruststoreDemoApplication.class.getClassLoader().getResourceAsStream("truststore.p12");
             FileOutputStream out = new FileOutputStream(trustStoreFile)) {
            in.transferTo(out);
        }
        System.setProperty("javax.net.ssl.trustStore", trustStoreFile.getAbsolutePath());
        System.setProperty("javax.net.ssl.trustStorePassword", "changeit");
    }
}
