package ua.foxminded.chyzhov.universitycms.entity;

import java.util.List;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "subjects", schema = "university")
@Data
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subject_id")
    private int subjectId;

    @Column(name = "subject_name", nullable = false)
    private String subjectName;

    @Column(name = "credits", nullable = false)
    private int credits;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "groups_subjects", schema = "university", joinColumns = @JoinColumn(name = "subject_id"), inverseJoinColumns = @JoinColumn(name = "group_id"))
    private List<Group> groups;

    @ManyToMany(mappedBy = "subjects", fetch = FetchType.EAGER)
    private List<Teacher> teachers;

    @ManyToMany(mappedBy = "subjects", fetch = FetchType.EAGER)
    private List<Student> students;

    @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<ClassSession> classSessions;

    @PreRemove
    private void clearRelationships() {
        if (groups != null) groups.clear();
        if (teachers != null) {
            teachers.forEach(teacher -> teacher.getSubjects().remove(this));
            teachers.clear();
        }
        if (students != null) {
            students.forEach(student -> student.getSubjects().remove(this));
            students.clear();
        }
    }
}
