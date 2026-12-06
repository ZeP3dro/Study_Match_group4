package pt.studymatch.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * UC22: the overall rating a member gives to their group.
 */
public class GroupRatingRequestDTO {

    @NotNull(message = "Classifica o grupo.")
    @Min(value = 1, message = "A classificação vai de 1 a 5.")
    @Max(value = 5, message = "A classificação vai de 1 a 5.")
    private Integer rating;

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }
}
