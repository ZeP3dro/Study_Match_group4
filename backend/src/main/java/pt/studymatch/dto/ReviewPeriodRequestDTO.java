package pt.studymatch.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * UC22: the dates that define the peer-review period of an activity.
 */
public class ReviewPeriodRequestDTO {

    @NotNull(message = "Indica a data de fim da atividade.")
    private LocalDate activityEndDate;

    @NotNull(message = "Indica a data de fim do período de avaliação.")
    private LocalDate reviewPeriodEnd;

    public LocalDate getActivityEndDate() {
        return activityEndDate;
    }

    public void setActivityEndDate(LocalDate activityEndDate) {
        this.activityEndDate = activityEndDate;
    }

    public LocalDate getReviewPeriodEnd() {
        return reviewPeriodEnd;
    }

    public void setReviewPeriodEnd(LocalDate reviewPeriodEnd) {
        this.reviewPeriodEnd = reviewPeriodEnd;
    }
}
