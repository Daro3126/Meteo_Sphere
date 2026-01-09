package project.meteo_sphere.model.services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import project.meteo_sphere.model.entities.Utilisateur;
import project.meteo_sphere.model.entities.Token;
import project.meteo_sphere.repositories.TokenRepository;
import project.meteo_sphere.repositories.UtilisateurRepository;
import project.meteo_sphere.Security.JwtService;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final TokenRepository tokenRepository;

    // Register a new utilisateur, generate a JWT, and save the token
    public String register(Utilisateur utilisateur) {
        utilisateur.setRoleUtilisateur("USER");
        utilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));
        utilisateurRepository.save(utilisateur);
        String token = jwtService.generateToken(utilisateur.getMail());
        tokenRepository.save(Token.builder().token(token).revoked(false).build());
        return token;
    }

    // Login a utilisateur, generate a JWT, and save the token
    public String login(String mail, String motDePasse) {
        Utilisateur utilisateur = utilisateurRepository.findByMail(mail)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        if (!passwordEncoder.matches(motDePasse, utilisateur.getMotDePasse())) {
            throw new RuntimeException("Mot de passe incorrect");
        }
        String token = jwtService.generateToken(mail);
        tokenRepository.save(Token.builder().token(token).revoked(false).build());
        return token;
    }
}
