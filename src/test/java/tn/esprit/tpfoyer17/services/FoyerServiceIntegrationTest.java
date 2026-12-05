package tn.esprit.tpfoyer17.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpfoyer17.dto.FoyerDTO;
import tn.esprit.tpfoyer17.exceptions.ResourceNotFoundException;
import tn.esprit.tpfoyer17.repositories.FoyerRepository;

import static org.junit.jupiter.api.Assertions.*;

/** Real service + real repository on the dedicated test database (rolled back after each test). */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FoyerServiceIntegrationTest {

    @Autowired
    IFoyerService foyerService;

    @Autowired
    FoyerRepository foyerRepository;

    private FoyerDTO newDto(String nom) {
        return new FoyerDTO(null, nom, 100L);
    }

    @Test
    void createFoyer_persistsInDatabase() {
        FoyerDTO created = foyerService.addFoyer(newDto("Foyer Central"));

        assertNotNull(created.idFoyer());
        assertTrue(foyerRepository.findById(created.idFoyer()).isPresent());
        assertEquals("Foyer Central", created.nomFoyer());
    }

    @Test
    void readFoyer_returnsStoredValues() {
        FoyerDTO created = foyerService.addFoyer(newDto("Foyer Central"));

        FoyerDTO found = foyerService.getFoyerById(created.idFoyer());

        assertEquals("Foyer Central", found.nomFoyer());
        assertEquals(100L, found.capaciteFoyer());
        assertTrue(foyerService.getAllFoyers().stream()
                .anyMatch(f -> f.idFoyer().equals(created.idFoyer())));
    }

    @Test
    void updateFoyer_persistsChange() {
        FoyerDTO created = foyerService.addFoyer(newDto("Foyer Central"));

        foyerService.updateFoyer(new FoyerDTO(created.idFoyer(), "Foyer Nord", 150L));

        FoyerDTO found = foyerService.getFoyerById(created.idFoyer());
        assertEquals("Foyer Nord", found.nomFoyer());
        assertEquals(150L, found.capaciteFoyer());
    }

    @Test
    void deleteFoyer_removesFromDatabase() {
        FoyerDTO created = foyerService.addFoyer(newDto("Foyer Central"));
        long id = created.idFoyer();

        foyerService.deleteFoyer(id);

        assertFalse(foyerRepository.existsById(id));
        assertThrows(ResourceNotFoundException.class, () -> foyerService.getFoyerById(id));
    }
}
