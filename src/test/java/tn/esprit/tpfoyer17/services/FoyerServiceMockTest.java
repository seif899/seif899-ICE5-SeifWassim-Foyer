package tn.esprit.tpfoyer17.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.tpfoyer17.dto.FoyerDTO;
import tn.esprit.tpfoyer17.entities.Foyer;
import tn.esprit.tpfoyer17.exceptions.ResourceNotFoundException;
import tn.esprit.tpfoyer17.repositories.FoyerRepository;
import tn.esprit.tpfoyer17.repositories.UniversiteRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FoyerServiceMockTest {

    @Mock
    FoyerRepository foyerRepository;

    @Mock
    UniversiteRepository universiteRepository;

    @InjectMocks
    FoyerService foyerService;

    private Foyer entity(long id, String nom) {
        return Foyer.builder().idFoyer(id).nomFoyer(nom).capaciteFoyer(100L).build();
    }

    @Test
    void createFoyer_savesAndReturnsDto() {
        when(foyerRepository.save(any(Foyer.class))).thenReturn(entity(1L, "Foyer Central"));

        FoyerDTO result = foyerService.addFoyer(new FoyerDTO(null, "Foyer Central", 100L));

        assertEquals(1L, result.idFoyer());
        assertEquals("Foyer Central", result.nomFoyer());
        verify(foyerRepository, times(1)).save(any(Foyer.class));
    }

    @Test
    void readFoyer_returnsDto_andThrowsWhenMissing() {
        when(foyerRepository.findById(1L)).thenReturn(Optional.of(entity(1L, "Foyer Central")));
        when(foyerRepository.findById(99L)).thenReturn(Optional.empty());

        FoyerDTO result = foyerService.getFoyerById(1L);

        assertEquals("Foyer Central", result.nomFoyer());
        assertEquals(100L, result.capaciteFoyer());
        assertThrows(ResourceNotFoundException.class, () -> foyerService.getFoyerById(99L));
    }

    @Test
    void updateFoyer_modifiesFields() {
        when(foyerRepository.findById(1L)).thenReturn(Optional.of(entity(1L, "Foyer Central")));
        when(foyerRepository.save(any(Foyer.class))).thenAnswer(inv -> inv.getArgument(0));

        FoyerDTO result = foyerService.updateFoyer(new FoyerDTO(1L, "Foyer Nord", 150L));

        assertEquals("Foyer Nord", result.nomFoyer());
        assertEquals(150L, result.capaciteFoyer());
        verify(foyerRepository).save(any(Foyer.class));
    }

    @Test
    void deleteFoyer_deletesById_andThrowsWhenMissing() {
        when(foyerRepository.existsById(1L)).thenReturn(true);
        when(foyerRepository.existsById(99L)).thenReturn(false);

        foyerService.deleteFoyer(1L);

        verify(foyerRepository).deleteById(1L);
        assertThrows(ResourceNotFoundException.class, () -> foyerService.deleteFoyer(99L));
        verify(foyerRepository, never()).deleteById(99L);
    }
}
