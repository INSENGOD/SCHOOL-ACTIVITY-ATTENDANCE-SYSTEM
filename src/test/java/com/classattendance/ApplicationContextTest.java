package com.classattendance;

import com.classattendance.model.AttendanceMethod;
import com.classattendance.service.AttendanceService;
import com.classattendance.service.AuthService;
import com.classattendance.service.EventService;
import com.classattendance.service.StudentService;
import com.classattendance.service.stub.AuthServiceStub;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/** Step 0 smoke test: the application starts and the four services are wired to their stubs. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class ApplicationContextTest {

    @Autowired AuthService authService;
    @Autowired EventService eventService;
    @Autowired StudentService studentService;
    @Autowired AttendanceService attendanceService;

    @Test
    void the_application_starts_with_the_stub_services() {
        assertThat(authService.authenticate(AuthServiceStub.PLACEHOLDER_USERNAME,
                AuthServiceStub.PLACEHOLDER_PASSWORD)).isPresent();
        assertThat(eventService.listEvents()).isNotEmpty();
        assertThat(studentService.listStudents()).isNotEmpty();
        var event = eventService.listEvents().get(0);
        var student = studentService.listStudents().get(0);
        assertThat(attendanceService.record(event.getId(), student.getId(), AttendanceMethod.MANUAL)).isNotNull();
    }
}
