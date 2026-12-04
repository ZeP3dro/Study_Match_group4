package pt.studymatch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class GroupingContextRequestDTO {

    @NotNull(message = "Escolhe a unidade curricular.")
    private Long courseUnitId;

    @NotBlank(message = "O nome da atividade é obrigatório.")
    @Size(max = 120, message = "O nome da atividade pode ter no máximo 120 caracteres.")
    private String activityName;

    public Long getCourseUnitId() {
        return courseUnitId;
    }

    public void setCourseUnitId(Long courseUnitId) {
        this.courseUnitId = courseUnitId;
    }

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }
}
