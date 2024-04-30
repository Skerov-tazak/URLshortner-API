package io.urls.config;

import lombok.*;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@Getter
@ToString
@Setter(AccessLevel.PACKAGE)
@ConfigurationProperties(prefix = "urls", ignoreUnknownFields = false)
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class UrlsProperties {

    private Cors cors = new Cors();

    private Swagger swagger = new Swagger();

    private Oauth2 oauth2 = new Oauth2();

    @Getter
    @ToString
    @Setter(AccessLevel.PACKAGE)
    @RequiredArgsConstructor(access = AccessLevel.PACKAGE)
    public static class Cors {

        private List<String> allowedOrigins = List.of("http://localhost:4200");

    }

    @Getter
    @ToString
    @Setter(AccessLevel.PACKAGE)
    @RequiredArgsConstructor(access = AccessLevel.PACKAGE)
    public static class Swagger {

        private String host = "http://localhost:8080";

    }

    @Getter
    @ToString
    @Setter(AccessLevel.PACKAGE)
    @RequiredArgsConstructor(access = AccessLevel.PACKAGE)
    public static class Oauth2 {

        private List<String> issuers = List.of("https://cas.test.uw.edu.pl/cas/oidc");

    }

}


