package tn.esprit.tpfoyer17.services;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tn.esprit.tpfoyer17.dto.EtudiantDTO;
import tn.esprit.tpfoyer17.entities.Etudiant;
import tn.esprit.tpfoyer17.exceptions.ResourceNotFoundException;
import tn.esprit.tpfoyer17.mappers.EtudiantMapper;
import tn.esprit.tpfoyer17.repositories.EtudiantRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EtudiantService implements IEtudiantService {

    EtudiantRepository etudiantRepository;

    @Override
    public EtudiantDTO addEtudiant(EtudiantDTO etudiantDTO) {
        log.info("Adding etudiant with CIN {}", etudiantDTO.cinEtudiant());
        log.debug("Etudiant payload: {}", etudiantDTO);
        Etudiant saved = etudiantRepository.save(EtudiantMapper.toEntity(etudiantDTO));
        log.info("Etudiant created with id {}", saved.getIdEtudiant());
        return EtudiantMapper.toDto(saved);
    }

    @Override
    public List<EtudiantDTO> getAllEtudiants() {
        log.info("Fetching all etudiants");
        List<EtudiantDTO> result = new ArrayList<>();
        etudiantRepository.findAll().forEach(e -> result.add(EtudiantMapper.toDto(e)));
        log.debug("{} etudiant(s) found", result.size());
        return result;
    }

    @Override
    public EtudiantDTO getEtudiantById(long idEtudiant) {
        log.info("Fetching etudiant with id {}", idEtudiant);
        return EtudiantMapper.toDto(findOrThrow(idEtudiant));
    }

    @Override
    public void deleteEtudiant(long idEtudiant) {
        log.info("Deleting etudiant with id {}", idEtudiant);
        if (!etudiantRepository.existsById(idEtudiant)) {
            log.error("Cannot delete: etudiant {} does not exist", idEtudiant);
            throw new ResourceNotFoundException("Etudiant not found with id " + idEtudiant);
        }
        etudiantRepository.deleteById(idEtudiant);
        log.debug("Etudiant {} deleted", idEtudiant);
    }

    @Override
    public EtudiantDTO updateEtudiant(EtudiantDTO etudiantDTO) {
        Long id = etudiantDTO.idEtudiant();
        log.info("Updating etudiant with id {}", id);
        if (id == null) {
            log.error("Cannot update an etudiant without id");
            throw new ResourceNotFoundException("Etudiant id is required for update");
        }
        Etudiant existing = findOrThrow(id);
        existing.setNomEtudiant(etudiantDTO.nomEtudiant());
        existing.setPrenomEtudiant(etudiantDTO.prenomEtudiant());
        existing.setCinEtudiant(etudiantDTO.cinEtudiant());
        existing.setDateNaissance(etudiantDTO.dateNaissance());
        Etudiant saved = etudiantRepository.save(existing);
        log.debug("Etudiant {} updated: {}", id, etudiantDTO);
        return EtudiantMapper.toDto(saved);
    }

    private Etudiant findOrThrow(long idEtudiant) {
        return etudiantRepository.findById(idEtudiant).orElseThrow(() -> {
            log.error("Etudiant not found with id {}", idEtudiant);
            return new ResourceNotFoundException("Etudiant not found with id " + idEtudiant);
        });
    }
}
