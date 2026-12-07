package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.EquipeRequest;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EquipeControllerTest {
    private final IEquipeService service = mock(IEquipeService.class);
    private final IEntrepriseService entreprises = mock(IEntrepriseService.class);
    private final EquipeController controller = new EquipeController(service, entreprises);

    @Test
    void createsFromAllowedFields() {
        when(service.addEquipe(any(Equipe.class))).thenAnswer(call -> call.getArgument(0));

        Equipe result = controller.addEquipe(new EquipeRequest(99L, "Equipe A", "Java", null));

        assertNull(result.getId());
        assertEquals("Equipe A", result.getNom());
        assertEquals("Java", result.getSpecialite());
        assertNull(result.getEntreprise());
    }

    @Test
    void updatesExistingEntity() {
        Equipe existing = new Equipe();
        existing.setId(1L);
        when(service.getEquipeById(1L)).thenReturn(existing);
        when(service.updateEquipe(existing)).thenReturn(existing);
        Entreprise entreprise = new Entreprise();
        entreprise.setId(2L);
        when(entreprises.getEntrepriseById(2L)).thenReturn(entreprise);

        Equipe result = controller.updateEquipe(new EquipeRequest(1L, "Equipe A", "Java", new EquipeRequest.EntrepriseReference(2L)));

        assertSame(existing, result);
        assertEquals("Equipe A", result.getNom());
        assertEquals("Java", result.getSpecialite());
        assertSame(entreprise, result.getEntreprise());
        verify(service).updateEquipe(existing);
    }

    @Test
    void rejectsMissingOrUnknownUpdateId() {
        ResponseStatusException missing = assertThrows(ResponseStatusException.class, () ->
                controller.updateEquipe(new EquipeRequest(null, "Equipe A", "Java", new EquipeRequest.EntrepriseReference(2L))));
        ResponseStatusException unknown = assertThrows(ResponseStatusException.class, () ->
                controller.updateEquipe(new EquipeRequest(99L, "Equipe A", "Java", new EquipeRequest.EntrepriseReference(2L))));
        assertEquals(400, missing.getStatusCode().value());
        assertEquals(404, unknown.getStatusCode().value());
        verify(service, never()).updateEquipe(any(Equipe.class));
    }

    @Test
    void rejectsInvalidEntrepriseReferences() {
        assertThrows(ResponseStatusException.class, () -> controller.addEquipe(
                new EquipeRequest(null, "Equipe A", "Java", new EquipeRequest.EntrepriseReference(null))));
        assertThrows(ResponseStatusException.class, () -> controller.addEquipe(
                new EquipeRequest(null, "Equipe A", "Java", new EquipeRequest.EntrepriseReference(99L))));
        verifyNoInteractions(service);
    }
}
