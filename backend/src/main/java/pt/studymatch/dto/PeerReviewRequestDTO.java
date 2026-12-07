package pt.studymatch.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * UC22: the review of one colleague. Every criterion needs a rating from 1 to 5.
 */
public class PeerReviewRequestDTO {

    private static final String RANGE = "A classificação vai de 1 a 5.";
    private static final String REQUIRED = "Classifica todos os critérios.";

    @NotNull(message = REQUIRED)
    @Min(value = 1, message = RANGE)
    @Max(value = 5, message = RANGE)
    private Integer commitment;

    @NotNull(message = REQUIRED)
    @Min(value = 1, message = RANGE)
    @Max(value = 5, message = RANGE)
    private Integer knowledge;

    @NotNull(message = REQUIRED)
    @Min(value = 1, message = RANGE)
    @Max(value = 5, message = RANGE)
    private Integer communication;

    @NotNull(message = REQUIRED)
    @Min(value = 1, message = RANGE)
    @Max(value = 5, message = RANGE)
    private Integer reliability;

    @Size(max = 500, message = "O comentário pode ter no máximo 500 caracteres.")
    private String comment;

    public Integer getCommitment() {
        return commitment;
    }

    public void setCommitment(Integer commitment) {
        this.commitment = commitment;
    }

    public Integer getKnowledge() {
        return knowledge;
    }

    public void setKnowledge(Integer knowledge) {
        this.knowledge = knowledge;
    }

    public Integer getCommunication() {
        return communication;
    }

    public void setCommunication(Integer communication) {
        this.communication = communication;
    }

    public Integer getReliability() {
        return reliability;
    }

    public void setReliability(Integer reliability) {
        this.reliability = reliability;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
