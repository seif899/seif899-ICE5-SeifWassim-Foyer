package tn.esprit.tpfoyer17.controllers;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tpfoyer17.dto.EtudiantDTO;
import tn.esprit.tpfoyer17.services.IEtudiantService;

import java.util.List;

@RestController
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("api/etudiants")
public class EtudiantController {

    IEtudiantService etudiantService;

    @PostMapping("add")
    public EtudiantDTO addEtudiant(@Valid @RequestBody EtudiantDTO etudiant) {
        return etudiantService.addEtudiant(etudiant);
    }

    @GetMapping("getAll")
    public List<EtudiantDTO> gettingAllEtudiant() {
        return etudiantService.getAllEtudiants();
    }

    @GetMapping("get")
    public EtudiantDTO gettingEtudiant(@RequestParam("idEtudiant") long idEtudiant) {
        return etudiantService.getEtudiantById(idEtudiant);
    }

    @DeleteMapping("delete/{idEtudiant}")
    public void deletingEtudiant(@PathVariable("idEtudiant") long idEtudiant) {
        etudiantService.deleteEtudiant(idEtudiant);
    }

    @PutMapping("update")
    public EtudiantDTO updatingEtudiant(@Valid @RequestBody EtudiantDTO etudiant) {
        return etudiantService.updateEtudiant(etudiant);
    }
}
