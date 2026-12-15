# TLS certificates

Everything in this folder except this README and `.gitkeep` is git-ignored. Never commit
keystores or passwords.

## Trust model

| Link                     | TLS mode                        | Who presents a certificate     |
|--------------------------|---------------------------------|--------------------------------|
| hrm-client → hrm-server  | One-way TLS                     | hrm-server                     |
| hrm-server ↔ prs-mock    | Mutual TLS (client auth needed) | both hrm-server and prs-mock   |

Files produced (all PKCS#12):

| File                          | Contains                                 | Used by    |
|-------------------------------|------------------------------------------|------------|
| `hrm-server.p12`              | hrm-server private key + certificate     | hrm-server |
| `hrm-server-truststore.p12`   | prs-mock certificate                     | hrm-server |
| `prs-mock.p12`                | prs-mock private key + certificate       | prs-mock   |
| `prs-mock-truststore.p12`     | hrm-server certificate                   | prs-mock   |
| `hrm-client-truststore.p12`   | hrm-server certificate                   | hrm-client |

hrm-server uses the same key pair both as a TLS server (for hrm-client) and as a TLS client
(towards prs-mock), so it needs only one keystore.

## Generate

Run these from the `certs/` folder. `keytool` ships with the JDK. Each command is on one
line so it works in bash, PowerShell and cmd. Replace every `CHANGE_ME_*` password, and use
the same values in `server.properties` and `prs.properties`.

### 1. Key pairs (self-signed, valid for localhost)

```sh
keytool -genkeypair -alias hrm-server -keyalg RSA -keysize 3072 -validity 825 -dname "CN=hrm-server, OU=Genesis HRM, O=Genesis, C=MY" -ext "SAN=dns:localhost,ip:127.0.0.1" -storetype PKCS12 -keystore hrm-server.p12 -storepass CHANGE_ME_SERVER_KS

keytool -genkeypair -alias prs-mock -keyalg RSA -keysize 3072 -validity 825 -dname "CN=prs-mock, OU=Genesis PRS, O=Genesis, C=MY" -ext "SAN=dns:localhost,ip:127.0.0.1" -storetype PKCS12 -keystore prs-mock.p12 -storepass CHANGE_ME_PRS_KS
```

### 2. Export the public certificates

```sh
keytool -exportcert -alias hrm-server -keystore hrm-server.p12 -storepass CHANGE_ME_SERVER_KS -rfc -file hrm-server.crt

keytool -exportcert -alias prs-mock -keystore prs-mock.p12 -storepass CHANGE_ME_PRS_KS -rfc -file prs-mock.crt
```

### 3. Truststores

```sh
# hrm-server trusts prs-mock (it is the TLS client of prs-mock)
keytool -importcert -noprompt -alias prs-mock -file prs-mock.crt -storetype PKCS12 -keystore hrm-server-truststore.p12 -storepass CHANGE_ME_SERVER_TS

# prs-mock trusts hrm-server (mutual TLS: prs-mock verifies hrm-server's client certificate)
keytool -importcert -noprompt -alias hrm-server -file hrm-server.crt -storetype PKCS12 -keystore prs-mock-truststore.p12 -storepass CHANGE_ME_PRS_TS

# hrm-client trusts hrm-server
keytool -importcert -noprompt -alias hrm-server -file hrm-server.crt -storetype PKCS12 -keystore hrm-client-truststore.p12 -storepass CHANGE_ME_CLIENT_TS
```

### 4. Check

```sh
keytool -list -keystore hrm-server.p12 -storepass CHANGE_ME_SERVER_KS
keytool -list -keystore prs-mock-truststore.p12 -storepass CHANGE_ME_PRS_TS
```

You can delete the `.crt` files afterwards, or keep them to re-import later.

## Mutual TLS on the prs-mock side

Mutual TLS needs prs-mock to *require* a client certificate. With RMI over TLS, export the
PRS remote object with `new SslRMIServerSocketFactory(null, null, true)`: the third argument,
`needClientAuth`, makes the handshake fail unless the caller presents a certificate that
`prs-mock-truststore.p12` trusts. hrm-server presents its certificate from `hrm-server.p12`
automatically when it connects through `SslRMIClientSocketFactory`.

The JSSE defaults come from these system properties (or set them from the `ssl.*` keys in the
properties files at start-up):

```
javax.net.ssl.keyStore / javax.net.ssl.keyStorePassword / javax.net.ssl.keyStoreType=PKCS12
javax.net.ssl.trustStore / javax.net.ssl.trustStorePassword / javax.net.ssl.trustStoreType=PKCS12
```

hrm-client needs only the `trustStore` properties, pointing at `hrm-client-truststore.p12`.
