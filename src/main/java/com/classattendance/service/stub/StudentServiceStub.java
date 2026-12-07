package com.classattendance.service.stub;

import com.classattendance.model.StudentRecord;
import com.classattendance.service.StudentService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * In-memory {@link StudentService} with a few FAKE students. Active unless the {@code db} profile is on.
 *
 * <p>The stats fields are 0 on purpose: PLACEHOLDER until OD-6 decides whether they are stored or computed.
 * The last two students have no tag serial, to represent students whose tag is not enrolled yet.
 */
@Service
@Profile("!db")
public class StudentServiceStub implements StudentService {

    private final List<StudentRecord> students = List.of(
            new StudentRecord(1L, "S-0001", "Sample Student A", "FAKE-SERIAL-0001", 0, 0, 0.0),
            new StudentRecord(2L, "S-0002", "Sample Student B", "FAKE-SERIAL-0002", 0, 0, 0.0),
            new StudentRecord(3L, "S-0003", "Sample Student C", "FAKE-SERIAL-0003", 0, 0, 0.0),
            new StudentRecord(4L, "S-0004", "Sample Student D", null, 0, 0, 0.0),
            new StudentRecord(5L, "S-0005", "Sample Student E", null, 0, 0, 0.0));

    @Override
    public List<StudentRecord> listStudents() {
        return students;
    }

    @Override
    public Optional<StudentRecord> findStudent(Long studentId) {
        if (studentId == null) {
            return Optional.empty();
        }
        return students.stream().filter(s -> studentId.equals(s.getId())).findFirst();
    }
}
