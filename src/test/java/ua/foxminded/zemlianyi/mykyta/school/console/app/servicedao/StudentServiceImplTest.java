package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.EmptyResultDataAccessException;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;

@SpringBootTest(classes = { StudentServiceImpl.class })
class StudentServiceImplTest {
    @MockBean
    StudentDbManager studentDbManager;
    @MockBean
    CourseDbManager courseDbManager;

    @Autowired
    StudentServiceImpl studentService;

    Student student;
    Group group1;
    Group group2;
    Course course1;
    Course course2;
    Course course3;

    @BeforeEach
    void setUp() {
        group1 = new Group();
        group1.setGroupId(10);
        group1.setGroupName("AA-11");

        group2 = new Group();
        group2.setGroupId(9);
        group2.setGroupName("BB-22");

        Set<Course> courses = new HashSet<>();
        course1 = new Course();
        course1.setCourseId(1);
        course1.setName("Computer Science");
        courses.add(course1);

        course2 = new Course();
        course2.setCourseId(1);
        course2.setName("Mathematics");
        courses.add(course2);

        course3 = new Course();
        course3.setCourseId(1);
        course3.setName("Biology");
        courses.add(course3);

        student = new Student();
        student.setFirstName("Mykyta");
        student.setLastName("Zemlianyi");
        student.setStudentId(1);
        student.setGroup(group1);
        student.setCourses(courses);

        when(studentDbManager.findById(1)).thenReturn(student);
        when(courseDbManager.findById(1)).thenReturn(course1);
        when(courseDbManager.findById(2)).thenReturn(course2);
        when(courseDbManager.findById(3)).thenReturn(course3);
    }

    @Test
    void addMultipleStudents_shouldUpdateStudentTable_whenStudentListValid() {
        Student student1 = new Student();
        student1.setFirstName("Petr");
        student1.setLastName("Petrovich");
        student1.setGroup(group1);
        Student student2 = new Student();
        student2.setFirstName("Ivan");
        student2.setLastName("Ivanov");
        student2.setGroup(group2);

        List<Student> studentList = Arrays.asList(student1, student2);

        doReturn(student1).when(studentDbManager).persistStudent(student1);
        doReturn(student2).when(studentDbManager).persistStudent(student2);

        List<Student> result = studentService.addMultipleStudents(studentList);

        verify(studentDbManager, times(1)).persistStudent(student1);
        verify(studentDbManager, times(1)).persistStudent(student2);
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
        doReturn(student).when(studentDbManager).persistStudent(student);
        doReturn(invalidStudent).when(studentDbManager).persistStudent(invalidStudent);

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
        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).persistStudent(student);

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addNewStudent(student);
        });
    }

    @Test
    void updateStudentGroupRelationsInDB_shouldAssingStudents_whenStudentValid() {
        Student student1 = new Student();
        student1.setStudentId(1);
        student1.setGroup(group1);
        Student student2 = new Student();
        student2.setStudentId(2);
        student2.setGroup(group2);

        List<Student> studentList = Arrays.asList(student1, student2);

        studentService.updateStudentGroups(studentList);

        verify(studentDbManager, times(1)).updateStudent(student1);
        verify(studentDbManager, times(1)).updateStudent(student2);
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
        Student studentWithNoId = new Student();

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignStudentToGroup(studentWithNoId);
        });
    }

    @Test
    void assignStudentToGroup_shouldThrowIllegalArgumentException_whenGroupIdIsNull() {
        student.setGroup(null);
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignStudentToGroup(student);
        });
    }

    @Test
    void assignStudentToGroup_shouldNotThrowException_whenStudentDbManagerThrowsException() {
        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).updateStudent(student);

        assertDoesNotThrow(() -> {
            studentService.assignStudentToGroup(student);
        });
    }

    @Test
    void assignStudentToCourse_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        Student newStudent = new Student();
        newStudent.setStudentId(1);
        doThrow(new EmptyResultDataAccessException(1)).when(courseDbManager).findById(null);
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignStudentToCourse(1, null);
        });
    }

    @Test
    void assignStudentToCourse_shouldThrowIllegalArgumentException_whenStudentIsNull() {
        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).findById(null);
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignStudentToCourse(null, 1);
        });
    }

    @Test
    void assignStudentToCourse_shouldNotThrowException_whenStudentDbManagerThrowsException() {
        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).updateStudent(student);
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignStudentToCourse(1, 1);
        });
    }

    @Test
    void assignStudentToCourse_shouldReturnNull_whenNoRowsAffected() {
        student.setCourses(new HashSet<>(Set.of(course1, course2)));
        doReturn(0).when(studentDbManager).updateStudent(student);

        int rowsAffected = studentService.assignStudentToCourse(1, 3);

        assertEquals(0, rowsAffected);
    }

    @Test
    void updateStudentCourseRelationsInDB_shouldUpdateStudent_whenStudentIsValid() {
        List<Student> studentList = new ArrayList<>(Arrays.asList(student));
        studentService.updateStudentCourses(studentList);
        verify(studentDbManager).updateStudent(student);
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
        Integer studentId = student.getStudentId();
        when(studentDbManager.deleteStudent(student)).thenReturn(1);
        studentService.deleteStudent(studentId);
        verify(studentDbManager).deleteStudent(student);
    }

    @Test
    void deleteStudent_shouldThrowIllegalArgumentException_whenStudentDbManagerThrowsException() {
        Integer studentId = student.getStudentId();

        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).deleteStudent(student);

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.deleteStudent(studentId);
        });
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
        int courseId = 1;
        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).findById(null);
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.removeStudentFromCourse(null, courseId);
        });
    }

    @Test
    void removeStudentFromCourse_shouldThrowIllegalArgumentException_whenCourseIdIsNull() {
        int studentId = 1;
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.removeStudentFromCourse(studentId, null);
        });
    }

    @Test
    void removeStudentFromCourse_shouldRemoveStudent_whenStudentIdAndCourseIdAreValid() {
        int studentId = 1;
        int courseId = 1;

        studentService.removeStudentFromCourse(studentId, courseId);
        verify(studentDbManager).updateStudent(student);
    }

    @Test
    void removeStudentFromCourse_shouldThrowIllegalArgumentException_whenStudentDbManagerThrowsException() {
        int studentId = 1;
        int courseId = 1;

        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).updateStudent(student);

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.removeStudentFromCourse(studentId, courseId);
        });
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
        doReturn(expectedStudent).when(studentDbManager).findById(studentId);
        Student actualStudent = studentService.findById(studentId);

        assertEquals(expectedStudent, actualStudent);
    }

    @Test
    void findById_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        doThrow(new EmptyResultDataAccessException(1)).when(studentDbManager).findById(null);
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
