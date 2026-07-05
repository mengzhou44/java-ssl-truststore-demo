# java-ssl-truststore-demo

## Objective

Demo of Java truststore handling against a real self-signed endpoint
(`https://self-signed.badssl.com/`). Without any changes, the JVM would refuse
the handshake with `PKIX path building failed` because the cert isn't signed
by any recognized CA. This app fixes that by importing the server's
self-signed cert into a truststore that's registered as the JVM's trust store
at startup, so a plain `HttpClient` call just works. Mirrors the cert-import
workflow used when onboarding a CyberArk-issued cert.

## Setup

One-time step: export the server's self-signed cert and import it into a
PKCS12 truststore bundled in `src/main/resources`.

```bash
# Export the server's certificate
openssl s_client -connect self-signed.badssl.com:443 -servername self-signed.badssl.com </dev/null 2>/dev/null | openssl x509 > badssl-selfsigned.pem

# Import it into a truststore, bundled in src/main/resources
keytool -importcert -alias badssl-selfsigned -file badssl-selfsigned.pem \
  -keystore src/main/resources/truststore.p12 -storetype PKCS12 -storepass changeit -noprompt
```

Then run the app normally:

```bash
mvn spring-boot:run
```

## Endpoint

```bash
curl http://localhost:8080/check   # shows 200 success
```

- `GET /check` — calls the target with a plain `HttpClient.newHttpClient()`
  (default `SSLContext`, no custom trust manager code, no code in
  `SslTruststoreDemoApplication` either). It succeeds because
  `.mvn/maven.config` passes `-Djavax.net.ssl.trustStore` /
  `-Djavax.net.ssl.trustStorePassword` as JVM args to the forked process that
  `mvn spring-boot:run` starts, so the JVM's default trust store already has
  the self-signed cert imported by the time the handler runs.

## Package layout

```
.mvn/maven.config — registers truststore.p12 as the JVM default trust store for the spring-boot:run process
com.example.ssltruststoredemo.SslTruststoreDemoApplication — plain Boot entry point, no cert-related code
com.example.ssltruststoredemo.controller.TrustDemoController — single handler, plain java.net.http.HttpClient
```

## Stack

- Java 21
- Spring Boot 3.3.x (`spring-boot-starter-web`)
- `java.net.http.HttpClient` using the JVM default `SSLContext` (no per-request custom trust manager code)
