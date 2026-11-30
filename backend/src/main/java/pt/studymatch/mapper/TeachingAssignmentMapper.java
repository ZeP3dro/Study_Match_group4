package pt.studymatch.mapper;

import org.springframework.stereotype.Component;
import pt.studymatch.domain.CourseUnit;
import pt.studymatch.domain.Teacher;
import pt.studymatch.domain.TeachingAssignment;
import pt.studymatch.dto.TeachingAssignmentDTO;

@Component
public class TeachingAssignmentMapper {

    public TeachingAssignmentDTO toDTO(TeachingAssignment assignment) {
        CourseUnit unit = assignment.getCourseUnit();
        Teacher teacher = assignment.getTeacher();
        String areaName = unit.hasKnowledgeArea() ? unit.getKnowledgeArea().getName() : null;
        return new TeachingAssignmentDTO(unit.getId(), unit.getCode(), unit.getName(), unit.getCurricularYear(),
                unit.getSemester(), areaName, teacher.getId(), teacher.getNumber(), teacher.getName(),
                assignment.getAcademicYear().label());
    }
}
