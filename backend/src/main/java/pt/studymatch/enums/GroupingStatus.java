package pt.studymatch.enums;

/**
 * State of the groups of a grouping context (UC17 to UC19).
 */
public enum GroupingStatus {
    /** The context exists but no groups were generated yet. */
    NOT_GENERATED,
    /** Groups were generated and only the teacher can see them. */
    PROPOSED,
    /** The teacher published the groups, so the students can see their group. */
    PUBLISHED
}
