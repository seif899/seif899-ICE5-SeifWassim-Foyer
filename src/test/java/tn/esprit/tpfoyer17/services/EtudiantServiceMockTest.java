package tn.esprit.tpfoyer17.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.tpfoyer17.dto.EtudiantDTO;
import tn.esprit.tpfoyer17.entities.Etudiant;
import tn.esprit.tpfoyer17.exceptions.ResourceNotFoundException;
import tn.esprit.tpfoyer17.repositories.EtudiantRepository;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EtudiantServiceMockTest {

    @Mock
    EtudiantRepository etudiantRepository;

    @InjectMocks
    EtudiantService etudiantService;

    private Etudiant entity(long id, String nom) {
        return Etudiant.builder().idEtudiant(id).nomEtudiant(nom).prenomEtudiant("Ahmed")
                .cinEtudiant(12345678L).dateNaissance(new Date(946684800000L)).build();
    }

    @Test
    void createEtudiant_savesAndReturnsDto() {
        when(etudiantRepository.save(any(Etudiant.class))).thenReturn(entity(1L, "Ben Ali"));

        EtudiantDTO result = etudiantService.addEtudiant(
                new EtudiantDTO(null, "Ben Ali", "Ahmed", 12345678L, new Date(946684800000L)));

        assertEquals(1L, result.idEtudiant());
        assertEquals("Ben Ali", result.nomEtudiant());
        verify(etudiantRepository, times(1)).save(any(Etudiant.class));
    }

    @Test
    void readEtudiant_returnsDto_andThrowsWhenMissing() {
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(entity(1L, "Ben Ali")));
        when(etudiantRepository.findById(99L)).thenReturn(Optional.empty());

        EtudiantDTO result = etudiantService.getEtudiantById(1L);

        assertEquals("Ben Ali", result.nomEtudiant());
        assertEquals(12345678L, result.cinEtudiant());
        assertThrows(ResourceNotFoundException.class, () -> etudiantService.getEtudiantById(99L));
    }

    @Test
    void updateEtudiant_modifiesFields() {
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(entity(1L, "Ben Ali")));
        when(etudiantRepository.save(any(Etudiant.class))).thenAnswer(inv -> inv.getArgument(0));

        EtudiantDTO result = etudiantService.updateEtudiant(
                new EtudiantDTO(1L, "Trabelsi", "Ahmed", 12345678L, new Date(946684800000L)));

        assertEquals("Trabelsi", result.nomEtudiant());
        verify(etudiantRepository).save(any(Etudiant.class));
    }

    @Test
    void deleteEtudiant_deletesById_andThrowsWhenMissing() {
        when(etudiantRepository.existsById(1L)).thenReturn(true);
        when(etudiantRepository.existsById(99L)).thenReturn(false);

        etudiantService.deleteEtudiant(1L);

        verify(etudiantRepository).deleteById(1L);
        assertThrows(ResourceNotFoundException.class, () -> etudiantService.deleteEtudiant(99L));
        verify(etudiantRepository, never()).deleteById(99L);
    }
}
