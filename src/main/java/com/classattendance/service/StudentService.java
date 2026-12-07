package com.classattendance.service;

import com.classattendance.model.StudentRecord;

import java.util.List;
import java.util.Optional;

/**
 * Students (read side only in Step 0).
 *
 * <p>Not here yet, on purpose: add/edit/remove a student (OD-5, OD-14) and lookup by tag (OD-14).
 * Limb 5 and Limb 4 propose those once their decisions land.
 */
public interface StudentService {

    /** All students, in id order. */
    List<StudentRecord> listStudents();

    Optional<StudentRecord> findStudent(Long studentId);
}
