package tn.esprit.tpfoyer17.services;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpfoyer17.dto.FoyerDTO;
import tn.esprit.tpfoyer17.entities.Foyer;
import tn.esprit.tpfoyer17.entities.Universite;
import tn.esprit.tpfoyer17.exceptions.ResourceNotFoundException;
import tn.esprit.tpfoyer17.mappers.FoyerMapper;
import tn.esprit.tpfoyer17.repositories.FoyerRepository;
import tn.esprit.tpfoyer17.repositories.UniversiteRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FoyerService implements IFoyerService {

    FoyerRepository foyerRepository;
    UniversiteRepository universiteRepository;

    @Override
    public FoyerDTO addFoyer(FoyerDTO foyerDTO) {
        log.info("Adding foyer '{}'", foyerDTO.nomFoyer());
        log.debug("Foyer payload: {}", foyerDTO);
        Foyer saved = foyerRepository.save(FoyerMapper.toEntity(foyerDTO));
        log.info("Foyer created with id {}", saved.getIdFoyer());
        return FoyerMapper.toDto(saved);
    }

    @Override
    public List<FoyerDTO> getAllFoyers() {
        log.info("Fetching all foyers");
        List<FoyerDTO> result = new ArrayList<>();
        foyerRepository.findAll().forEach(f -> result.add(FoyerMapper.toDto(f)));
        log.debug("{} foyer(s) found", result.size());
        return result;
    }

    @Override
    public FoyerDTO getFoyerById(long idFoyer) {
        log.info("Fetching foyer with id {}", idFoyer);
        return FoyerMapper.toDto(findOrThrow(idFoyer));
    }

    @Override
    public void deleteFoyer(long idFoyer) {
        log.info("Deleting foyer with id {}", idFoyer);
        if (!foyerRepository.existsById(idFoyer)) {
            log.error("Cannot delete: foyer {} does not exist", idFoyer);
            throw new ResourceNotFoundException("Foyer not found with id " + idFoyer);
        }
        foyerRepository.deleteById(idFoyer);
        log.debug("Foyer {} deleted", idFoyer);
    }

    @Override
    public FoyerDTO updateFoyer(FoyerDTO foyerDTO) {
        Long id = foyerDTO.idFoyer();
        log.info("Updating foyer with id {}", id);
        if (id == null) {
            log.error("Cannot update a foyer without id");
            throw new ResourceNotFoundException("Foyer id is required for update");
        }
        Foyer existing = findOrThrow(id);
        existing.setNomFoyer(foyerDTO.nomFoyer());
        existing.setCapaciteFoyer(foyerDTO.capaciteFoyer());
        Foyer saved = foyerRepository.save(existing);
        log.debug("Foyer {} updated: {}", id, foyerDTO);
        return FoyerMapper.toDto(saved);
    }

    @Override
    @Transactional
    public FoyerDTO ajouterFoyerEtAffecterAUniversite(FoyerDTO foyerDTO, long idUniversite) {
        log.info("Adding foyer '{}' and assigning it to universite {}", foyerDTO.nomFoyer(), idUniversite);
        Universite universite = universiteRepository.findById(idUniversite).orElseThrow(() -> {
            log.error("Universite not found with id {}", idUniversite);
            return new ResourceNotFoundException("Universite not found with id " + idUniversite);
        });
        Foyer saved = foyerRepository.save(FoyerMapper.toEntity(foyerDTO));
        universite.setFoyer(saved);
        universiteRepository.save(universite);
        log.debug("Foyer {} assigned to universite {}", saved.getIdFoyer(), idUniversite);
        return FoyerMapper.toDto(saved);
    }

    private Foyer findOrThrow(long idFoyer) {
        return foyerRepository.findById(idFoyer).orElseThrow(() -> {
            log.error("Foyer not found with id {}", idFoyer);
            return new ResourceNotFoundException("Foyer not found with id " + idFoyer);
        });
    }
}
