package tn.esprit.tpfoyer17.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record FoyerDTO(
        Long idFoyer,
        @NotBlank(message = "nomFoyer is required") String nomFoyer,
        @Min(value = 1, message = "capaciteFoyer must be positive") long capaciteFoyer) {
}
