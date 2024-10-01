package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.EmptyResultDataAccessException;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;

@SpringBootTest(classes = { StudentServiceImpl.class })
class StudentServiceImplTest {
    @MockBean
    StudentDbManager studentDbManager;

    @Autowired
    StudentServiceImpl studentService;

    Student student;

    @BeforeEach
    void setUp() {
        student = new Student();
        student.setFirstName("Mykyta");
        student.setLastName("Zemlianyi");
        student.setStudentId(1);
        student.setGroupId(10);
        student.setCourseIdList(Arrays.asList(1, 2, 3));
    }

    @Test
    void addMultipleStudents_shouldUpdateStudentTable_whenStudentListValid() {
        Student student1 = new Student();
        student1.setFirstName("Petr");
        student1.setLastName("Petrovich");
        student1.setGroupId(1);
        Student student2 = new Student();
        student2.setFirstName("Ivan");
        student2.setLastName("Ivanov");
        student2.setGroupId(2);

        List<Student> studentList = Arrays.asList(student1, student2);

        doReturn(student1).when(studentDbManager).addNewStudent(student1);
        doReturn(student2).when(studentDbManager).addNewStudent(student2);

        List<Student> result = studentService.addMultipleStudents(studentList);

        verify(studentDbManager, times(1)).addNewStudent(student1);
        verify(studentDbManager, times(1)).addNewStudent(student2);
        assertEquals(2, result.size());
        assertEquals(student1, result.get(0));
        assertEquals(student2, result.get(1));
    }

    @Test
    void addMultipleStudents_shouldNotThrowException_whenStudentInListIsInvalid() {
        Student invalidStudent = new Student();
        List<Student> studentList = new ArrayList<>(Arrays.asList(invalidStudent));

        assertDoesNotThrow(() -> {
            studentService.addMultipleStudents(studentList);
        });
    }

    @Test
    void addMultipleStudents_shouldReturnCorrectStudentList_whenStudentInListIsInvalid() {
        Student invalidStudent = new Student();
        doReturn(student).when(studentDbManager).addNewStudent(student);
        doReturn(invalidStudent).when(studentDbManager).addNewStudent(invalidStudent);

        List<Student> studentList = new ArrayList<>(Arrays.asList(student, invalidStudent));
        List<Student> expectedStudentList = new ArrayList<>(Arrays.asList(student));

        List<Student> actualStudentList = studentService.addMultipleStudents(studentList);

        assertArrayEquals(expectedStudentList.toArray(), actualStudentList.toArray());
    }

    @Test
    void addMultipleStudents_shouldThrowIllegalArgumentException_whenStudentListIsEmpty() {
        List<Student> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addMultipleStudents(emptyStudentList);
        });
    }

    @Test
    void addMultipleStudents_shouldThrowIllegalArgumentException_whenStudentListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addMultipleStudents(null);
        });
    }

    @Test
    void addNewStudent_shouldThrowIllegalArgumentException_whenStudentIsInvalid() {
        Student invalidStudent = new Student();
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addNewStudent(invalidStudent);
        });
    }

    @Test
    void addNewStudent_shouldThrowIllegalArgumentException_whenStudentObjectNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addNewStudent(null);
        });
    }

    @Test
    void addNewStudent_shouldThrowIllegalArgumentException_whenUnableToAddStudent() {
        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).addNewStudent(student);

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addNewStudent(student);
        });
    }

    @Test
    void updateStudentGroupRelationsInDB_shouldAssingStudents_whenStudentValid() {
        Student student1 = new Student();
        student1.setStudentId(1);
        student1.setGroupId(10);
        Student student2 = new Student();
        student2.setStudentId(2);
        student2.setGroupId(9);

        List<Student> studentList = Arrays.asList(student1, student2);

        studentService.updateStudentGroups(studentList);

        verify(studentDbManager, times(1)).assignStudentToGroup(student1);
        verify(studentDbManager, times(1)).assignStudentToGroup(student2);
    }

    @Test
    void updateStudentGroupRelationsInDB_shouldNotThrowException_whenStudentListContainsInvalidStudentObject() {
        Student invalidStudent = new Student();
        List<Student> studentList = new ArrayList<>(Arrays.asList(invalidStudent));

        assertDoesNotThrow(() -> {
            studentService.updateStudentGroups(studentList);
        });
    }

    @Test
    void assignStudentToGroup_shouldThrowIllegalArgumentException_whenStudentIsNull() {

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignStudentToGroup(null);
        });
    }

    @Test
    void assignStudentToGroup_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        Student mockStudent = mock();
        when(mockStudent.getStudentId()).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignStudentToGroup(mockStudent);
        });
    }

    @Test
    void assignStudentToGroup_shouldThrowIllegalArgumentException_whenGroupIdIsNull() {
        student.setGroupId(null);
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignStudentToGroup(student);
        });
    }

    @Test
    void assignStudentToGroup_shouldNotThrowException_whenStudentDbManagerThrowsException() {
        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).assignStudentToGroup(student);

        assertDoesNotThrow(() -> {
            studentService.assignStudentToGroup(student);
        });
    }

    @Test
    void assignStudentToCourse_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        Student mockStudent = mock();
        when(mockStudent.getStudentId()).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignStudentToCourses(mockStudent);
        });
    }

    @Test
    void assignStudentToCourse_shouldThrowIllegalArgumentException_whenStudentIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignStudentToCourses(null);
        });
    }

    @Test
    void assignStudentToCourse_shouldThrowIllegalArgumentException_whenStudentIdListIsNull() {
        student.setCourseIdList(null);

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignStudentToCourses(student);
        });
    }

    @Test
    void assignStudentToCourse_shouldThrowIllegalArgumentException_whenStudentIdListIsEmpty() {
        List<Integer> emptyCourseIdList = new ArrayList<>();
        student.setCourseIdList(emptyCourseIdList);

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignStudentToCourses(student);
        });
    }

    @Test
    void assignStudentToCourse_shouldNotThrowException_whenStudentDbManagerThrowsException() {
        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).assignStudentToCourses(student);
        assertDoesNotThrow(() -> {
            studentService.assignStudentToCourses(student);
        });
    }

    @Test
    void assignStudentToCourse_shouldReturn0_whenNoRowsAffected() {
        int[][] rowsAffectedArr = { { 0, 0 }, { 0, 0 }, { 0, 0 } };

        doReturn(rowsAffectedArr).when(studentDbManager).assignStudentToCourses(student);

        int rowsAffected = studentService.assignStudentToCourses(student);

        assertEquals(0, rowsAffected);
    }

    @Test
    void assignStudentToCourse_shouldReturn0_whenStudentDbManagerThrowsException() {

        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).assignStudentToCourses(student);

        int rowsAffected = studentService.assignStudentToCourses(student);

        assertEquals(0, rowsAffected);
    }

    @Test
    void updateStudentCourseRelationsInDB_shouldUpdateStudent_whenStudentIsValid() {
        List<Student> studentList = new ArrayList<>(Arrays.asList(student));
        studentService.updateStudentCourses(studentList);
        verify(studentDbManager).assignStudentToCourses(student);
    }

    @Test
    void updateStudentCourseRelationsInDB_shouldThrowIllegalArgumentException_whenStudentListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.updateStudentCourses(null);
        });
    }

    @Test
    void updateStudentCourseRelationsInDB_shouldThrowIllegalArgumentException_whenStudentListIsEmpty() {
        List<Student> invalidStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.updateStudentCourses(invalidStudentList);
        });
    }

    @Test
    void updateStudentCourseRelationsInDB_shouldNotThrowException_whenStudentIsInvalid() {
        Student invalidStudent = new Student();
        List<Student> studentList = new ArrayList<>(Arrays.asList(invalidStudent));

        assertDoesNotThrow(() -> {
            studentService.updateStudentCourses(studentList);
        });
    }

    @Test
    void deleteStudent_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.deleteStudent(null);
        });
    }

    @Test
    void deleteStudent_shouldDeleteStudent_whenInputCorrectStudentId() {
        Integer studentId = 10;

        studentService.deleteStudent(studentId);
        verify(studentDbManager).deleteStudent(studentId);
    }

    @Test
    void deleteStudent_shouldNotThrowException_whenStudentDbManagerThrowsException() {
        Integer studentId = 10;

        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).deleteStudent(studentId);
        assertDoesNotThrow(() -> {
            studentService.deleteStudent(studentId);
        });
    }

    @Test
    void deleteStudent_shouldReturn0_whenStudentDbManagerThrowsException() {
        Integer studentId = 10;

        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).deleteStudent(studentId);

        assertEquals(0, studentService.deleteStudent(studentId));
    }

    @Test
    void findStudentsThatAreNotOnCourse_shouldThrowIllegalArgumentException_whenCourseIdIsNull() {

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.findStudentsThatAreNotOnCourse(null);
        });
    }

    @Test
    void findStudentsThatAreNotOnCourse_shouldReturnExpectedStudentList_whenCourseIdIsCorrect() {
        Integer courseId = 2;
        List<Student> expectedStudentList = new ArrayList<>(Arrays.asList(student));
        doReturn(expectedStudentList).when(studentDbManager).findStudentsThatAreNotOnCourse(courseId);

        List<Student> actualStudentList = studentService.findStudentsThatAreNotOnCourse(courseId);

        assertArrayEquals(expectedStudentList.toArray(), actualStudentList.toArray());
    }

    @Test
    void findStudentsThatAreNotOnCourse_shouldNotThrowException_whenStudentDbManagerThrowsException() {
        Integer courseId = 2;
        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).findStudentsThatAreNotOnCourse(courseId);

        assertDoesNotThrow(() -> {
            studentService.findStudentsThatAreNotOnCourse(courseId);
        });
    }

    @Test
    void findStudentsThatAreNotOnCourse_shouldReturnEmptyList_whenStudentDbManagerThrowsException() {
        Integer courseId = 2;
        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).findStudentsThatAreNotOnCourse(courseId);

        List<Student> actualStudentList = studentService.findStudentsThatAreNotOnCourse(courseId);
        assertTrue(actualStudentList.isEmpty());
    }

    @Test
    void removeStudentFromCourse_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        int courseId = 10;
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.removeStudentFromCourse(null, courseId);
        });
    }

    @Test
    void removeStudentFromCourse_shouldThrowIllegalArgumentException_whenCourseIdIsNull() {
        int studentId = 10;
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.removeStudentFromCourse(studentId, null);
        });
    }

    @Test
    void removeStudentFromCourse_shouldRemoveStudent_whenStudentIdAndCourseIdAreValid() {
        int studentId = 10;
        int courseId = 5;

        studentService.removeStudentFromCourse(studentId, courseId);
        verify(studentDbManager).removeStudentFromCourse(studentId, courseId);
    }

    @Test
    void removeStudentFromCourse_shouldNotThrowException_whenStudentDbManagerThrowsException() {
        int studentId = 10;
        int courseId = 5;

        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).removeStudentFromCourse(studentId,
                courseId);
        assertDoesNotThrow(() -> {
            studentService.removeStudentFromCourse(studentId, courseId);
        });
    }

    @Test
    void removeStudentFromCourse_shouldReturn0_whenStudentDbManagerThrowsException() {
        int studentId = 10;
        int courseId = 5;

        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).removeStudentFromCourse(studentId,
                courseId);

        assertEquals(0, studentService.removeStudentFromCourse(studentId, courseId));
    }

    @Test
    void findStudentByCourseName_shouldReturnExpectedStudent_whenInputCorrectCourseName() {
        String courseName = "Biology";

        List<Student> expectedStudentList = new ArrayList<>(Arrays.asList(student));

        doReturn(expectedStudentList).when(studentDbManager).findStudentsByCourseName(courseName);
        List<Student> actualStudentList = studentService.findStudentsByCourseName(courseName);

        assertArrayEquals(expectedStudentList.toArray(), actualStudentList.toArray());
    }

    @Test
    void findStudentByCourseName_shouldNotThrowException_whenStudentDbManagerThrowsException() {
        String courseName = "Biology";
        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).findStudentsByCourseName(courseName);

        assertDoesNotThrow(() -> {
            studentService.findStudentsByCourseName(courseName);
        });
    }

    @Test
    void findStudentByCourseName_shouldThrowIllegalArgumentException_whenCourseNameIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.findStudentsByCourseName(null);
        });
    }

    @Test
    void findStudentByCourseName_shouldThrowIllegalArgumentException_whenCourseNameIsEmpty() {
        String courseName = "";

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.findStudentsByCourseName(courseName);
        });
    }

    @Test
    void findStudentByCourseName_shouldThrowIllegalArgumentException_whenCourseNameIsBlank() {
        String courseName = " ";

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.findStudentsByCourseName(courseName);
        });
    }

    @Test
    void findById_shouldReturnExpectedStudentList_whenStudentIdIsValid() {
        Integer studentId = 10;
        Student expectedStudent = student;
        doReturn(Arrays.asList(expectedStudent)).when(studentDbManager).findById(studentId);
        Student actualStudent = studentService.findById(studentId);

        assertEquals(expectedStudent, actualStudent);
    }

    @Test
    void findById_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.findById(null);
        });
    }

    @Test
    void findById_shouldThrowIllegalArgumentException_whenStudentDbManagerThrowsException() {
        Integer studentId = 10;
        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).findById(studentId);

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.findById(studentId);
        });
    }

}
