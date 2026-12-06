package pt.studymatch.dto;

/**
 * A review as seen by the student who wrote it (UC22). It is never sent to anyone else.
 */
public class PeerReviewDTO {

    private final Long studentId;
    private final int commitment;
    private final int knowledge;
    private final int communication;
    private final int reliability;
    private final String comment;

    public PeerReviewDTO(Long studentId, int commitment, int knowledge, int communication, int reliability,
            String comment) {
        this.studentId = studentId;
        this.commitment = commitment;
        this.knowledge = knowledge;
        this.communication = communication;
        this.reliability = reliability;
        this.comment = comment;
    }

    /** The colleague that was reviewed. */
    public Long getStudentId() {
        return studentId;
    }

    public int getCommitment() {
        return commitment;
    }

    public int getKnowledge() {
        return knowledge;
    }

    public int getCommunication() {
        return communication;
    }

    public int getReliability() {
        return reliability;
    }

    public String getComment() {
        return comment;
    }
}
