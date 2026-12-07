package pt.studymatch.controller;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.studymatch.domain.GroupBalance;
import pt.studymatch.domain.Student;
import pt.studymatch.domain.StudentGroup;
import pt.studymatch.dto.GroupRatingRequestDTO;
import pt.studymatch.dto.MyGroupDTO;
import pt.studymatch.dto.MyReviewsDTO;
import pt.studymatch.dto.PeerFeedbackDTO;
import pt.studymatch.dto.PeerReviewDTO;
import pt.studymatch.dto.PeerReviewRequestDTO;
import pt.studymatch.enums.ReviewState;
import pt.studymatch.mapper.GroupingMapper;
import pt.studymatch.mapper.PeerReviewMapper;
import pt.studymatch.service.AcademicYearService;
import pt.studymatch.service.CurrentUserService;
import pt.studymatch.service.GroupService;
import pt.studymatch.service.PeerReviewService;

/**
 * UC20: a student sees their published groups and the names of the other members.
 * UC21: the student also sees the area used and whether the groups are balanced.
 * UC22: the student reviews the other members and rates the group.
 */
@RestController
@RequestMapping("/my-groups")
@PreAuthorize(AccessRules.STUDENT_ONLY)
public class MyGroupController {

    private final GroupService groups;
    private final PeerReviewService peerReviews;
    private final AcademicYearService years;
    private final CurrentUserService currentUser;
    private final GroupingMapper mapper;
    private final PeerReviewMapper reviewMapper;

    public MyGroupController(GroupService groups, PeerReviewService peerReviews, AcademicYearService years,
            CurrentUserService currentUser, GroupingMapper mapper, PeerReviewMapper reviewMapper) {
        this.groups = groups;
        this.peerReviews = peerReviews;
        this.years = years;
        this.currentUser = currentUser;
        this.mapper = mapper;
        this.reviewMapper = reviewMapper;
    }

    @GetMapping
    public List<MyGroupDTO> myGroups() {
        Student student = currentUser.currentStudent();
        return groups.publishedGroupsOf(student).stream()
                .map(group -> toDTO(group, student))
                .toList();
    }

    @GetMapping("/{contextId}")
    public MyGroupDTO myGroup(@PathVariable Long contextId) {
        Student student = currentUser.currentStudent();
        return toDTO(groups.publishedGroupOf(student, contextId), student);
    }

    /**
     * UC22: what the student already submitted in this group.
     */
    @GetMapping("/{contextId}/reviews")
    public MyReviewsDTO myReviews(@PathVariable Long contextId) {
        Student student = currentUser.currentStudent();
        StudentGroup group = groups.publishedGroupOf(student, contextId);
        List<PeerReviewDTO> written = peerReviews.writtenBy(student, group).stream()
                .map(reviewMapper::toDTO)
                .toList();
        return new MyReviewsDTO(peerReviews.groupRatingBy(student, group), written);
    }

    /**
     * UC22: reviews a colleague. Sending it again edits the review, while the period is open.
     */
    @PutMapping("/{contextId}/reviews/{studentId}")
    public PeerReviewDTO review(@PathVariable Long contextId, @PathVariable Long studentId,
            @Valid @RequestBody PeerReviewRequestDTO request) {
        return reviewMapper.toDTO(peerReviews.review(currentUser.currentStudent(), contextId, studentId,
                request.getCommitment(), request.getKnowledge(), request.getCommunication(),
                request.getReliability(), request.getComment()));
    }

    /**
     * UC22: gives or changes the overall rating of the group.
     */
    @PutMapping("/{contextId}/group-rating")
    public MyReviewsDTO rateGroup(@PathVariable Long contextId, @Valid @RequestBody GroupRatingRequestDTO request) {
        peerReviews.rateGroup(currentUser.currentStudent(), contextId, request.getRating());
        return myReviews(contextId);
    }

    private MyGroupDTO toDTO(StudentGroup group, Student student) {
        LocalDate today = years.today();
        GroupBalance balance = new GroupBalance(groups.groupsOf(group.getContext()));
        // The results only exist for the student after the review period closes.
        PeerFeedbackDTO feedback = null;
        if (group.getContext().reviewState(today) == ReviewState.CLOSED) {
            feedback = reviewMapper.toDTO(peerReviews.feedbackIn(student, group));
        }
        return mapper.toMyGroupDTO(group, student, balance, today, peerReviews.groupRatingOf(group), feedback);
    }
}
