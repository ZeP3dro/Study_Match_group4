package pt.studymatch.enums;

/**
 * State of the peer-review period of a grouping context (UC22).
 */
public enum ReviewState {
    /** The teacher did not define the dates of the activity and of the review period. */
    NOT_SCHEDULED,
    /** The activity has not ended yet. */
    NOT_STARTED,
    /** The activity ended and reviews can be submitted or edited. */
    OPEN,
    /** The review period ended: reviews are no longer accepted and the results can be shown. */
    CLOSED
}
