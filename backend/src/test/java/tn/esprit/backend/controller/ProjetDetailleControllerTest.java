package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.dto.ProjetDetailleRequest;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProjetDetailleControllerTest {
    private final IProjetDetailleService service = mock(IProjetDetailleService.class);
    private final ProjetDetailleController controller = new ProjetDetailleController(service);

    @Test
    void createsFromAllowedFields() {
        when(service.addProjetDetaille(any(ProjetDetaille.class))).thenAnswer(call -> call.getArgument(0));

        ProjetDetaille result = controller.addProjetDetaille(new ProjetDetailleRequest(99L, "Application", "Spring Boot", 100.0, LocalDate.of(2026, 12, 7)));

        assertNull(result.getId());
        assertEquals("Application", result.getDescription());
        assertEquals("Spring Boot", result.getTechnologie());
        assertEquals(100.0, result.getCoutProvisoire());
        assertEquals(LocalDate.of(2026, 12, 7), result.getDateDebut());
    }

    @Test
    void updatesExistingEntity() {
        ProjetDetaille existing = new ProjetDetaille();
        existing.setId(1L);
        when(service.getProjetDetailleById(1L)).thenReturn(existing);
        when(service.updateProjetDetaille(existing)).thenReturn(existing);

        ProjetDetaille result = controller.updateProjetDetaille(new ProjetDetailleRequest(1L, "Application", "Spring Boot", 100.0, LocalDate.of(2026, 12, 7)));

        assertSame(existing, result);
        assertEquals("Application", result.getDescription());
        assertEquals("Spring Boot", result.getTechnologie());
        assertEquals(100.0, result.getCoutProvisoire());
        assertEquals(LocalDate.of(2026, 12, 7), result.getDateDebut());
        verify(service).updateProjetDetaille(existing);
    }

    @Test
    void rejectsMissingOrUnknownUpdateId() {
        ResponseStatusException missing = assertThrows(ResponseStatusException.class, () ->
                controller.updateProjetDetaille(new ProjetDetailleRequest(null, "Application", "Spring Boot", 100.0, LocalDate.of(2026, 12, 7))));
        ResponseStatusException unknown = assertThrows(ResponseStatusException.class, () ->
                controller.updateProjetDetaille(new ProjetDetailleRequest(99L, "Application", "Spring Boot", 100.0, LocalDate.of(2026, 12, 7))));
        assertEquals(400, missing.getStatusCode().value());
        assertEquals(404, unknown.getStatusCode().value());
        verify(service, never()).updateProjetDetaille(any(ProjetDetaille.class));
    }
}
