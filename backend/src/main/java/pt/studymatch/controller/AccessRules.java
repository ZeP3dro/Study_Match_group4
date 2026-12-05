package pt.studymatch.controller;

/**
 * Role expressions used with @PreAuthorize.
 */
final class AccessRules {

    static final String ADMINISTRATOR_ONLY = "hasRole('ACADEMIC_ADMINISTRATOR')";
    static final String TEACHER_ONLY = "hasRole('TEACHER')";
    static final String STUDENT_ONLY = "hasRole('STUDENT')";

    private AccessRules() {
    }
}
