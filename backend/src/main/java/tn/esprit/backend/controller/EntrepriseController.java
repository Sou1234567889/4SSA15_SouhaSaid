package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.EntrepriseRequest;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

@RestController
@RequestMapping("/entreprise")
@AllArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origin:http://localhost:4200}")
public class EntrepriseController {

    IEntrepriseService entrepriseService;

    @PostMapping("/add")
    public Entreprise addEntreprise(@RequestBody EntrepriseRequest request) {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom(request.nom());
        entreprise.setAdresse(request.adresse());
        return entrepriseService.addEntreprise(entreprise);
    }

    @PutMapping("/update")
    public Entreprise updateEntreprise(@RequestBody EntrepriseRequest request) {
        if (request.id() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifiant obligatoire");
        }
        Entreprise entreprise = entrepriseService.getEntrepriseById(request.id());
        if (entreprise == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        entreprise.setNom(request.nom());
        entreprise.setAdresse(request.adresse());
        return entrepriseService.updateEntreprise(entreprise);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEntreprise(@PathVariable Long id) {
        entrepriseService.deleteEntreprise(id);
    }

    @GetMapping("/get/{id}")
    public Entreprise getEntrepriseById(@PathVariable Long id) {
        return entrepriseService.getEntrepriseById(id);
    }

    @GetMapping("/all")
    public List<Entreprise> getAllEntreprises() {
        return entrepriseService.getAllEntreprises();
    }
}
