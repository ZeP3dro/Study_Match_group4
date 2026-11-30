package pt.studymatch.dto;

import jakarta.validation.constraints.NotNull;

public class TeachingAssignmentRequestDTO {

    @NotNull(message = "Escolhe um docente.")
    private Long teacherId;

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }
}
