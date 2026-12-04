package pt.studymatch.dto;

/**
 * A course unit and the teacher assigned to it in one academic year.
 */
public class TeachingAssignmentDTO {

    private final Long courseUnitId;
    private final String courseUnitCode;
    private final String courseUnitName;
    private final int curricularYear;
    private final int semester;
    private final String knowledgeAreaName;
    private final Long teacherId;
    private final String teacherNumber;
    private final String teacherName;
    private final String academicYear;

    public TeachingAssignmentDTO(Long courseUnitId, String courseUnitCode, String courseUnitName,
            int curricularYear, int semester, String knowledgeAreaName, Long teacherId, String teacherNumber,
            String teacherName, String academicYear) {
        this.courseUnitId = courseUnitId;
        this.courseUnitCode = courseUnitCode;
        this.courseUnitName = courseUnitName;
        this.curricularYear = curricularYear;
        this.semester = semester;
        this.knowledgeAreaName = knowledgeAreaName;
        this.teacherId = teacherId;
        this.teacherNumber = teacherNumber;
        this.teacherName = teacherName;
        this.academicYear = academicYear;
    }

    public Long getCourseUnitId() {
        return courseUnitId;
    }

    public String getCourseUnitCode() {
        return courseUnitCode;
    }

    public String getCourseUnitName() {
        return courseUnitName;
    }

    public int getCurricularYear() {
        return curricularYear;
    }

    public int getSemester() {
        return semester;
    }

    public String getKnowledgeAreaName() {
        return knowledgeAreaName;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public String getTeacherNumber() {
        return teacherNumber;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getAcademicYear() {
        return academicYear;
    }
}
