package project.meteo_sphere.Security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import project.meteo_sphere.repositories.TokenRepository;
import project.meteo_sphere.repositories.UtilisateurRepository;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UtilisateurRepository utilisateurRepository;
    private final TokenRepository tokenRepository;

    /**
     * This filter intercepts every HTTP request to validate JWT tokens.
     * Steps:
     * 1. Check if the Authorization header exists and starts with "Bearer ".
     * 2. Extract the token from the header.
     * 3. Verify if the token exists in the database and is not revoked (logout support).
     * 4. Retrieve the user associated with the token.
     * 5. Validate the token (signature and expiration).
     * 6. If valid, create an authentication object with the user's role (USER or ADMIN)
     *    and store it in the SecurityContext for Spring Security to use.
     * 7. Continue the filter chain (request processing).
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Extract the Authorization header
        String authHeader = request.getHeader("Authorization");

        // If header is missing or doesn't start with "Bearer ", skip this filter
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Extract token from header
        String token = authHeader.substring(7);
        String mail = jwtService.extractMail(token);

        // 3. Check token in database (revoked tokens are not allowed)
        var storedToken = tokenRepository.findByToken(token).orElse(null);
        if (storedToken == null || storedToken.isRevoked()) {
            filterChain.doFilter(request, response);
            return;
        }

        // 4. Retrieve user by email
        var user = utilisateurRepository.findByMail(mail).orElse(null);

        // 5. Validate token signature and expiration
        if (user != null && jwtService.isTokenValid(token, mail)) {

            // 6. Create authorities (roles) for Spring Security
            List<SimpleGrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority(user.getRoleUtilisateur()) // USER or ADMIN
            );

            // 7. Build authentication object and store in SecurityContext
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(mail, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        // 8. Continue processing the request
        filterChain.doFilter(request, response);
    }
}
