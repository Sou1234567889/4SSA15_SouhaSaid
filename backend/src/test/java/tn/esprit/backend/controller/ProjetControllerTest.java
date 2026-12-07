package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.ProjetRequest;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProjetControllerTest {
    private final IProjetService service = mock(IProjetService.class);
    private final ProjetController controller = new ProjetController(service);

    @Test
    void createsFromAllowedFields() {
        when(service.addProjet(any(Projet.class))).thenAnswer(call -> call.getArgument(0));

        Projet result = controller.addProjet(new ProjetRequest(99L, "Gestion des projets"));

        assertNull(result.getId());
        assertEquals("Gestion des projets", result.getSujet());
    }

    @Test
    void updatesExistingEntity() {
        Projet existing = new Projet();
        existing.setId(1L);
        when(service.getProjetById(1L)).thenReturn(existing);
        when(service.updateProjet(existing)).thenReturn(existing);

        Projet result = controller.updateProjet(new ProjetRequest(1L, "Gestion des projets"));

        assertSame(existing, result);
        assertEquals("Gestion des projets", result.getSujet());
        verify(service).updateProjet(existing);
    }

    @Test
    void rejectsMissingOrUnknownUpdateId() {
        ResponseStatusException missing = assertThrows(ResponseStatusException.class, () ->
                controller.updateProjet(new ProjetRequest(null, "Gestion des projets")));
        ResponseStatusException unknown = assertThrows(ResponseStatusException.class, () ->
                controller.updateProjet(new ProjetRequest(99L, "Gestion des projets")));
        assertEquals(400, missing.getStatusCode().value());
        assertEquals(404, unknown.getStatusCode().value());
        verify(service, never()).updateProjet(any(Projet.class));
    }
}
