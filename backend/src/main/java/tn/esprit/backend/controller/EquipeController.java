package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.EquipeRequest;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

@RestController
@RequestMapping("/equipe")
@AllArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origin:http://localhost:4200}")
public class EquipeController {

    IEquipeService equipeService;
    IEntrepriseService entrepriseService;

    @PostMapping("/add")
    public Equipe addEquipe(@RequestBody EquipeRequest request) {
        Equipe equipe = new Equipe();
        equipe.setNom(request.nom());
        equipe.setSpecialite(request.specialite());
        equipe.setEntreprise(resolveEntreprise(request.entreprise()));
        return equipeService.addEquipe(equipe);
    }

    @PutMapping("/update")
    public Equipe updateEquipe(@RequestBody EquipeRequest request) {
        if (request.id() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifiant obligatoire");
        }
        Equipe equipe = equipeService.getEquipeById(request.id());
        if (equipe == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        equipe.setNom(request.nom());
        equipe.setSpecialite(request.specialite());
        equipe.setEntreprise(resolveEntreprise(request.entreprise()));
        return equipeService.updateEquipe(equipe);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
    }

    @GetMapping("/get/{id}")
    public Equipe getEquipeById(@PathVariable Long id) {
        return equipeService.getEquipeById(id);
    }

    @GetMapping("/all")
    public List<Equipe> getAllEquipes() {
        return equipeService.getAllEquipes();
    }

    @GetMapping("/by-entreprise/{entrepriseId}")
    public List<Equipe> getEquipesByEntreprise(@PathVariable Long entrepriseId) {
        return equipeService.getEquipesByEntreprise(entrepriseId);
    }

    @PutMapping("/assign-entreprise/{equipeId}/{entrepriseId}")
    public Equipe assignEquipeToEntreprise(@PathVariable Long equipeId, @PathVariable Long entrepriseId) {
        return equipeService.assignEquipeToEntreprise(equipeId, entrepriseId);
    }

    @PutMapping("/assign-projet/{equipeId}/{projetId}")
    public Equipe assignEquipeToProjet(@PathVariable Long equipeId, @PathVariable Long projetId) {
        return equipeService.assignEquipeToProjet(equipeId, projetId);
    }
    private Entreprise resolveEntreprise(EquipeRequest.EntrepriseReference reference) {
        if (reference == null) {
            return null;
        }
        if (reference.id() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifiant entreprise obligatoire");
        }
        Entreprise entreprise = entrepriseService.getEntrepriseById(reference.id());
        if (entreprise == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Entreprise introuvable");
        }
        return entreprise;
    }
}
