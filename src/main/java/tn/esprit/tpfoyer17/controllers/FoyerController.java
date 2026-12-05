package tn.esprit.tpfoyer17.controllers;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tpfoyer17.dto.FoyerDTO;
import tn.esprit.tpfoyer17.services.IFoyerService;

import java.util.List;

@RestController
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequestMapping("api/foyers")
public class FoyerController {

    IFoyerService foyerService;

    @PostMapping("add")
    public FoyerDTO addingFoyer(@Valid @RequestBody FoyerDTO foyer) {
        return foyerService.addFoyer(foyer);
    }

    @GetMapping("getAll")
    public List<FoyerDTO> gettingAllFoyer() {
        return foyerService.getAllFoyers();
    }

    @GetMapping("get")
    public FoyerDTO gettingFoyer(@RequestParam("idFoyer") long idFoyer) {
        return foyerService.getFoyerById(idFoyer);
    }

    @DeleteMapping("delete/{idFoyer}")
    public void deletingFoyer(@PathVariable("idFoyer") long idFoyer) {
        foyerService.deleteFoyer(idFoyer);
    }

    @PutMapping("update")
    public FoyerDTO updatingFoyer(@Valid @RequestBody FoyerDTO foyer) {
        return foyerService.updateFoyer(foyer);
    }

    @PostMapping("ajouter-affecter")
    public FoyerDTO ajouterFoyerEtAffecterAUniversite(@Valid @RequestBody FoyerDTO foyer,
                                                      @RequestParam("idUniversite") long idUniversite) {
        return foyerService.ajouterFoyerEtAffecterAUniversite(foyer, idUniversite);
    }
}
