package pt.studymatch.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import pt.studymatch.enums.ScoreSource;

/**
 * A generated group of a grouping context, stored so it can be consulted later (UC18).
 */
@Entity
@Table(name = "student_groups",
        uniqueConstraints = @UniqueConstraint(columnNames = {"context_id", "number"}))
public class StudentGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "context_id", nullable = false)
    private GroupingContext context;

    @Column(name = "number", nullable = false)
    private int number;

    // A group has at most 5 members, so they are always loaded together with the group.
    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id")
    private List<GroupMembership> members = new ArrayList<>();

    protected StudentGroup() {
    }

    public StudentGroup(GroupingContext context, int number) {
        this.context = context;
        this.number = number;
    }

    /**
     * Adds a student with the score used in the generation. A student cannot be twice in the group.
     */
    public void addMember(Student student, BigDecimal score, ScoreSource source) {
        if (hasMember(student)) {
            throw new IllegalArgumentException("O estudante já pertence a este grupo.");
        }
        members.add(new GroupMembership(this, student, score, source));
    }

    public boolean hasMember(Student student) {
        return members.stream().anyMatch(member -> member.getStudent().getId().equals(student.getId()));
    }

    public BigDecimal average() {
        return GroupMembership.averageOf(members);
    }

    /**
     * Average of all the students of the class, i.e. of every member of the given groups.
     */
    public static BigDecimal classAverageOf(List<StudentGroup> groups) {
        List<GroupMembership> everyone = new ArrayList<>();
        for (StudentGroup group : groups) {
            everyone.addAll(group.members);
        }
        return GroupMembership.averageOf(everyone);
    }

    public Long getId() {
        return id;
    }

    public GroupingContext getContext() {
        return context;
    }

    public int getNumber() {
        return number;
    }

    public List<GroupMembership> getMembers() {
        return List.copyOf(members);
    }
}
