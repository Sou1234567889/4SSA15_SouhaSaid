package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.EntrepriseRequest;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EntrepriseControllerTest {
    private final IEntrepriseService service = mock(IEntrepriseService.class);
    private final EntrepriseController controller = new EntrepriseController(service);

    @Test
    void createsFromAllowedFields() {
        when(service.addEntreprise(any(Entreprise.class))).thenAnswer(call -> call.getArgument(0));

        Entreprise result = controller.addEntreprise(new EntrepriseRequest(99L, "ESPRIT", "Tunis"));

        assertNull(result.getId());
        assertEquals("ESPRIT", result.getNom());
        assertEquals("Tunis", result.getAdresse());
    }

    @Test
    void updatesExistingEntity() {
        Entreprise existing = new Entreprise();
        existing.setId(1L);
        when(service.getEntrepriseById(1L)).thenReturn(existing);
        when(service.updateEntreprise(existing)).thenReturn(existing);

        Entreprise result = controller.updateEntreprise(new EntrepriseRequest(1L, "ESPRIT", "Tunis"));

        assertSame(existing, result);
        assertEquals("ESPRIT", result.getNom());
        assertEquals("Tunis", result.getAdresse());
        verify(service).updateEntreprise(existing);
    }

    @Test
    void rejectsMissingOrUnknownUpdateId() {
        ResponseStatusException missing = assertThrows(ResponseStatusException.class, () ->
                controller.updateEntreprise(new EntrepriseRequest(null, "ESPRIT", "Tunis")));
        ResponseStatusException unknown = assertThrows(ResponseStatusException.class, () ->
                controller.updateEntreprise(new EntrepriseRequest(99L, "ESPRIT", "Tunis")));
        assertEquals(400, missing.getStatusCode().value());
        assertEquals(404, unknown.getStatusCode().value());
        verify(service, never()).updateEntreprise(any(Entreprise.class));
    }
}
