package tn.esprit.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @InjectMocks
    private EntrepriseServiceImpl entrepriseService;

    private Entreprise entreprise;

    @BeforeEach
    void setUp() {
        entreprise = new Entreprise();
        entreprise.setId(1L);
        // Adapte selon les attributs de ton entité, ex :
        // entreprise.setNom("Esprit");
    }

    // ---------- addEntreprise ----------

    @Test
    @DisplayName("addEntreprise : doit sauvegarder et retourner l'entreprise")
    void addEntreprise_shouldSaveAndReturnEntreprise() {
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        Entreprise result = entrepriseService.addEntreprise(entreprise);

        assertNotNull(result);
        assertEquals(entreprise.getId(), result.getId());
        verify(entrepriseRepository, times(1)).save(entreprise);
    }

    // ---------- updateEntreprise ----------

    @Test
    @DisplayName("updateEntreprise : doit sauvegarder et retourner l'entreprise modifiée")
    void updateEntreprise_shouldSaveAndReturnUpdatedEntreprise() {
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        Entreprise result = entrepriseService.updateEntreprise(entreprise);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(entrepriseRepository, times(1)).save(entreprise);
    }

    // ---------- deleteEntreprise ----------

    @Test
    @DisplayName("deleteEntreprise : doit appeler deleteById avec le bon id")
    void deleteEntreprise_shouldCallDeleteById() {
        doNothing().when(entrepriseRepository).deleteById(1L);

        entrepriseService.deleteEntreprise(1L);

        verify(entrepriseRepository, times(1)).deleteById(1L);
    }

    // ---------- getEntrepriseById ----------

    @Test
    @DisplayName("getEntrepriseById : doit retourner l'entreprise si elle existe")
    void getEntrepriseById_shouldReturnEntreprise_whenFound() {
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));

        Entreprise result = entrepriseService.getEntrepriseById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(entrepriseRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("getEntrepriseById : doit retourner null si l'entreprise n'existe pas")
    void getEntrepriseById_shouldReturnNull_whenNotFound() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        Entreprise result = entrepriseService.getEntrepriseById(99L);

        assertNull(result);
        verify(entrepriseRepository, times(1)).findById(99L);
    }

    // ---------- getAllEntreprises ----------

    @Test
    @DisplayName("getAllEntreprises : doit retourner la liste des entreprises")
    void getAllEntreprises_shouldReturnList() {
        Entreprise e2 = new Entreprise();
        e2.setId(2L);
        when(entrepriseRepository.findAll()).thenReturn(Arrays.asList(entreprise, e2));

        List<Entreprise> result = entrepriseService.getAllEntreprises();

        assertEquals(2, result.size());
        verify(entrepriseRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("getAllEntreprises : doit retourner une liste vide si aucune entreprise")
    void getAllEntreprises_shouldReturnEmptyList() {
        when(entrepriseRepository.findAll()).thenReturn(Collections.emptyList());

        List<Entreprise> result = entrepriseService.getAllEntreprises();

        assertTrue(result.isEmpty());
        verify(entrepriseRepository, times(1)).findAll();
    }
}