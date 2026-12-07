package ma.enset.ebank.gateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * The gateway is the single entry point: it authenticates every request with the JWT issued
 * by Keycloak (OAuth2 resource server) and applies the coarse-grained access rules by role.
 * The token is forwarded unchanged to the micro-services (Authorization header).
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
    private static final String CLIENT = "CLIENT";
    private static final String ADMIN = "ADMIN";

    @Bean
    @Profile("secure")
    SecurityWebFilterChain securedChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)          // stateless API, bearer tokens only
                .authorizeExchange(auth -> auth
                        .pathMatchers(HttpMethod.OPTIONS).permitAll()   // CORS preflight
                        .pathMatchers("/actuator/health/**", "/actuator/health").permitAll()
                        // Back-office decisions on a transfer: bank agents only
                        .pathMatchers(HttpMethod.PUT, "/commands/transfers/*/execute",
                                "/commands/transfers/*/reject", "/commands/transfers/*/status").hasRole(ADMIN)
                        // Customer operations
                        .pathMatchers("/commands/beneficiaries/**").hasAnyRole(CLIENT, ADMIN)
                        .pathMatchers(HttpMethod.POST, "/commands/transfers").hasAnyRole(CLIENT, ADMIN)
                        .pathMatchers(HttpMethod.PUT, "/commands/transfers/*/cancel").hasAnyRole(CLIENT, ADMIN)
                        .pathMatchers(HttpMethod.GET, "/query/**", "/commands/*/*/events").hasAnyRole(CLIENT, ADMIN)
                        .pathMatchers("/chat/**").hasAnyRole(CLIENT, ADMIN)
                        // Technical endpoints and dynamic discovery routes are not exposed to users
                        .anyExchange().denyAll())
                .oauth2ResourceServer(rs -> rs.jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakRoles())))
                .build();
    }

    /** Default profile (local demo, frontend without login): security disabled. */
    @Bean
    @Profile("!secure")
    SecurityWebFilterChain openChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(auth -> auth.anyExchange().permitAll())
                .build();
    }

    /** Keycloak puts realm roles in realm_access.roles: map them to ROLE_xxx authorities. */
    private Converter<Jwt, Mono<AbstractAuthenticationToken>> keycloakRoles() {
        return jwt -> {
            Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
            @SuppressWarnings("unchecked")
            Collection<String> roles = realmAccess == null ? List.of()
                    : (Collection<String>) realmAccess.getOrDefault("roles", List.of());
            List<GrantedAuthority> authorities = roles.stream()
                    .map(r -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + r))
                    .toList();
            return Mono.just(new JwtAuthenticationToken(jwt, authorities, jwt.getClaimAsString("preferred_username")));
        };
    }
}
