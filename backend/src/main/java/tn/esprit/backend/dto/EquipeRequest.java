package tn.esprit.backend.dto;

public record EquipeRequest(Long id, String nom, String specialite, EntrepriseReference entreprise) {
    public record EntrepriseReference(Long id) {}
}
