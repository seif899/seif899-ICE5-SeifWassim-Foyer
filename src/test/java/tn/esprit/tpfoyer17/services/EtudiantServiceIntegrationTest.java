package tn.esprit.tpfoyer17.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpfoyer17.dto.EtudiantDTO;
import tn.esprit.tpfoyer17.exceptions.ResourceNotFoundException;
import tn.esprit.tpfoyer17.repositories.EtudiantRepository;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

/** Real service + real repository on the dedicated test database (rolled back after each test). */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EtudiantServiceIntegrationTest {

    @Autowired
    IEtudiantService etudiantService;

    @Autowired
    EtudiantRepository etudiantRepository;

    private EtudiantDTO newDto(String nom) {
        return new EtudiantDTO(null, nom, "Ahmed", 12345678L, new Date(946684800000L));
    }

    @Test
    void createEtudiant_persistsInDatabase() {
        EtudiantDTO created = etudiantService.addEtudiant(newDto("Ben Ali"));

        assertNotNull(created.idEtudiant());
        assertTrue(etudiantRepository.findById(created.idEtudiant()).isPresent());
        assertEquals("Ben Ali", created.nomEtudiant());
    }

    @Test
    void readEtudiant_returnsStoredValues() {
        EtudiantDTO created = etudiantService.addEtudiant(newDto("Ben Ali"));

        EtudiantDTO found = etudiantService.getEtudiantById(created.idEtudiant());

        assertEquals("Ben Ali", found.nomEtudiant());
        assertEquals("Ahmed", found.prenomEtudiant());
        assertEquals(12345678L, found.cinEtudiant());
        assertTrue(etudiantService.getAllEtudiants().stream()
                .anyMatch(e -> e.idEtudiant().equals(created.idEtudiant())));
    }

    @Test
    void updateEtudiant_persistsChange() {
        EtudiantDTO created = etudiantService.addEtudiant(newDto("Ben Ali"));

        etudiantService.updateEtudiant(new EtudiantDTO(created.idEtudiant(), "Trabelsi", "Ahmed",
                12345678L, new Date(946684800000L)));

        assertEquals("Trabelsi", etudiantService.getEtudiantById(created.idEtudiant()).nomEtudiant());
    }

    @Test
    void deleteEtudiant_removesFromDatabase() {
        EtudiantDTO created = etudiantService.addEtudiant(newDto("Ben Ali"));

        etudiantService.deleteEtudiant(created.idEtudiant());

        assertFalse(etudiantRepository.existsById(created.idEtudiant()));
        assertThrows(ResourceNotFoundException.class,
                () -> etudiantService.getEtudiantById(created.idEtudiant()));
    }
}
