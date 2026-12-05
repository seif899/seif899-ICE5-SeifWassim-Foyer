package tn.esprit.tpfoyer17.services;

import tn.esprit.tpfoyer17.dto.FoyerDTO;

import java.util.List;

public interface IFoyerService {
    FoyerDTO addFoyer(FoyerDTO foyer);
    List<FoyerDTO> getAllFoyers();
    FoyerDTO getFoyerById(long idFoyer);
    void deleteFoyer(long idFoyer);
    FoyerDTO updateFoyer(FoyerDTO foyer);
    FoyerDTO ajouterFoyerEtAffecterAUniversite(FoyerDTO foyer, long idUniversite);
}
