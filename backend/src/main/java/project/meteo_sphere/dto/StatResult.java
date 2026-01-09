package project.meteo_sphere.dto;

public class StatResult {
    private final Integer id;
    private final String nom;
    private final Double valeur;
    public StatResult(Integer id, String nom, Double valeur) {
        this.id = id; this.nom = nom; this.valeur = valeur;
    }
    public Integer getId() { return id; }
    public String getNom() { return nom; }
    public Double getValeur() { return valeur; }
}
