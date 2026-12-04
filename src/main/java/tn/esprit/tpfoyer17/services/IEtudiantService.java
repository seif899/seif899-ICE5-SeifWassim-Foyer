package tn.esprit.tpfoyer17.services;

import tn.esprit.tpfoyer17.dto.EtudiantDTO;

import java.util.List;

public interface IEtudiantService {
    EtudiantDTO addEtudiant(EtudiantDTO etudiant);
    List<EtudiantDTO> getAllEtudiants();
    EtudiantDTO getEtudiantById(long idEtudiant);
    void deleteEtudiant(long idEtudiant);
    EtudiantDTO updateEtudiant(EtudiantDTO etudiant);
}
