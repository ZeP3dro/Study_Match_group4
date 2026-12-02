package pt.studymatch.dto;

import java.math.BigDecimal;

/**
 * Why the students were grouped this way, as seen by the teacher (UC21, team feature).
 */
public class GroupExplanationDTO {

    private final String knowledgeAreaName;
    private final BigDecimal largestDifference;
    private final boolean balanced;
    private final int studentsWithAreaAverage;
    private final int studentsWithUniversityAverage;
    private final int studentsWithEntryGrade;

    public GroupExplanationDTO(String knowledgeAreaName, BigDecimal largestDifference, boolean balanced,
            int studentsWithAreaAverage, int studentsWithUniversityAverage, int studentsWithEntryGrade) {
        this.knowledgeAreaName = knowledgeAreaName;
        this.largestDifference = largestDifference;
        this.balanced = balanced;
        this.studentsWithAreaAverage = studentsWithAreaAverage;
        this.studentsWithUniversityAverage = studentsWithUniversityAverage;
        this.studentsWithEntryGrade = studentsWithEntryGrade;
    }

    public String getKnowledgeAreaName() {
        return knowledgeAreaName;
    }

    public BigDecimal getLargestDifference() {
        return largestDifference;
    }

    public boolean getBalanced() {
        return balanced;
    }

    public int getStudentsWithAreaAverage() {
        return studentsWithAreaAverage;
    }

    public int getStudentsWithUniversityAverage() {
        return studentsWithUniversityAverage;
    }

    public int getStudentsWithEntryGrade() {
        return studentsWithEntryGrade;
    }
}
