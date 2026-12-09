package fr.petitemaison.annonces.security;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {
    @Bean SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        var roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("lpe_roles"); roles.setAuthorityPrefix("ROLE_");
        var converter = new JwtAuthenticationConverter(); converter.setJwtGrantedAuthoritiesConverter(roles);
        return http.csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(r -> r
                .requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/prometheus").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/annonces").hasAnyRole("MEMBRE", "MODERATEUR")
                .requestMatchers(HttpMethod.POST, "/api/annonces").hasAnyRole("MEMBRE", "MODERATEUR")
                .requestMatchers(HttpMethod.DELETE, "/api/annonces/*").hasRole("MODERATEUR")
                .anyRequest().denyAll())
            .oauth2ResourceServer(r -> r.jwt(j -> j.jwtAuthenticationConverter(converter))).build();
    }
}
