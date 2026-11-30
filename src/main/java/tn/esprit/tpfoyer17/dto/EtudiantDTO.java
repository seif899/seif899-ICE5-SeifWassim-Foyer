package tn.esprit.tpfoyer17.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;

import java.util.Date;

public record EtudiantDTO(
        Long idEtudiant,
        @NotBlank(message = "nomEtudiant is required") String nomEtudiant,
        @NotBlank(message = "prenomEtudiant is required") String prenomEtudiant,
        @Min(value = 10000000, message = "cinEtudiant must have 8 digits")
        @Max(value = 99999999, message = "cinEtudiant must have 8 digits") long cinEtudiant,
        @Past(message = "dateNaissance must be in the past") Date dateNaissance) {
}
