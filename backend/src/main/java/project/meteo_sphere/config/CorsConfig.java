package project.meteo_sphere.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import java.util.List;

@Configuration
public class CorsConfig {
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOriginPatterns(List.of(
            "http://meteo-sphere.local:*",
            "http://localhost:*"
        ));

        config.setAllowCredentials(true);

        // 🔥 Autorise TOUT localhost : sans exception
        config.setAllowedOriginPatterns(List.of("http://localhost", "http://localhost:*", "http://127.0.0.1:*"));

        // 🔥 Autorise TOUS les headers y compris Authorization
        config.setAllowedHeaders(List.of("*"));

        // 🔥 OPTIONS obligatoire pour preflight !
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        config.setExposedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}