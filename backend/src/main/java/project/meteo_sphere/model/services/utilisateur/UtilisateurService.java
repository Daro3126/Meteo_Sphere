package project.meteo_sphere.model.services.utilisateur;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import project.meteo_sphere.model.entities.Utilisateur;
import project.meteo_sphere.repositories.UtilisateurRepository;

/**
 * Service for Utilisateur entity.
 */
@Service
@RequiredArgsConstructor
public class UtilisateurService implements IUtilisateurService {

    private final UtilisateurRepository utilisateurRepository;

    private final PasswordEncoder passwordEncoder;

    public Utilisateur addUtilisateur(Utilisateur utilisateur) {
        if (utilisateurRepository.existsByMail(utilisateur.getMail())) {
            throw new IllegalArgumentException("Ce mail est déjà utilisé !");
        }
        utilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));
        return utilisateurRepository.save(utilisateur);
    }

    
    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    public Utilisateur getUtilisateurById(Integer id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé avec ID : " + id));
    }

    public Utilisateur getUtilisateurByMail(String mail) {
        return utilisateurRepository.findByMail(mail)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé avec le mail : " + mail));
    }

    public Utilisateur updateUtilisateur(Integer id, Utilisateur utilisateur) {
        Utilisateur existing = utilisateurRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));

        existing.setNom(utilisateur.getNom());
        existing.setPrenom(utilisateur.getPrenom());
        if (utilisateur.getMotDePasse() != null && !utilisateur.getMotDePasse().isEmpty()) {
            existing.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));
        }

        return utilisateurRepository.save(existing);
    }

    public void deleteUtilisateur(Integer id) {
        if (!utilisateurRepository.existsById(id)) {
            throw new IllegalArgumentException("Utilisateur non trouvé avec ID : " + id);
        }
        utilisateurRepository.deleteById(id);
    }
}
