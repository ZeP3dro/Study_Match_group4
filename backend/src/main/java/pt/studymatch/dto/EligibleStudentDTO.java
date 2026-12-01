package pt.studymatch.dto;

/**
 * A student that takes part in the group formation of a context. It has no grades.
 */
public class EligibleStudentDTO {

    private final Long id;
    private final String number;
    private final String name;

    public EligibleStudentDTO(Long id, String number, String name) {
        this.id = id;
        this.number = number;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }
}
