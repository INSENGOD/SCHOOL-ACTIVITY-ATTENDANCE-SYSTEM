package com.classattendance.service.stub;

import com.classattendance.model.StudentRecord;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StudentServiceStubTest {

    private final StudentServiceStub service = new StudentServiceStub();

    @Test
    void starts_with_a_few_fake_students_in_id_order() {
        assertThat(service.listStudents()).hasSizeGreaterThanOrEqualTo(3);
        assertThat(service.listStudents()).extracting(StudentRecord::getId).isSorted();
    }

    @Test
    void finds_an_existing_student() {
        var first = service.listStudents().get(0);

        assertThat(service.findStudent(first.getId())).contains(first);
    }

    @Test
    void an_unknown_or_null_id_finds_nothing() {
        assertThat(service.findStudent(9999L)).isEmpty();
        assertThat(service.findStudent(null)).isEmpty();
    }
}
