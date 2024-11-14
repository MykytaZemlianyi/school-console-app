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

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDao;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDao;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;

@SpringBootTest(classes = { StudentServiceImpl.class })
class StudentServiceImplTest {
    @MockBean
    StudentDao studentDao;
    @MockBean
    CourseDao courseDao;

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
        group1.setName("AA-11");

        group2 = new Group();
        group2.setGroupId(9);
        group2.setName("BB-22");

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

        when(studentDao.findById(1)).thenReturn(student);
        when(courseDao.findById(1)).thenReturn(course1);
        when(courseDao.findById(2)).thenReturn(course2);
        when(courseDao.findById(3)).thenReturn(course3);
    }

    @Test
    void addMultiple_shouldUpdateStudentTable_whenStudentListValid() {
        Student student1 = new Student();
        student1.setFirstName("Petr");
        student1.setLastName("Petrovich");
        student1.setGroup(group1);
        Student student2 = new Student();
        student2.setFirstName("Ivan");
        student2.setLastName("Ivanov");
        student2.setGroup(group2);

        List<Student> studentList = Arrays.asList(student1, student2);

        doReturn(student1).when(studentDao).persist(student1);
        doReturn(student2).when(studentDao).persist(student2);

        List<Student> result = studentService.addMultiple(studentList);

        verify(studentDao, times(1)).persist(student1);
        verify(studentDao, times(1)).persist(student2);
        assertEquals(2, result.size());
        assertEquals(student1, result.get(0));
        assertEquals(student2, result.get(1));
    }

    @Test
    void addMultiple_shouldNotThrowException_whenStudentInListIsInvalid() {
        Student invalidStudent = new Student();
        List<Student> studentList = new ArrayList<>(Arrays.asList(invalidStudent));

        assertDoesNotThrow(() -> {
            studentService.addMultiple(studentList);
        });
    }

    @Test
    void addMultiple_shouldReturnCorrectStudentList_whenStudentInListIsInvalid() {
        Student invalidStudent = new Student();
        doReturn(student).when(studentDao).persist(student);
        doReturn(invalidStudent).when(studentDao).persist(invalidStudent);

        List<Student> studentList = new ArrayList<>(Arrays.asList(student, invalidStudent));
        List<Student> expectedStudentList = new ArrayList<>(Arrays.asList(student));

        List<Student> actualStudentList = studentService.addMultiple(studentList);

        assertArrayEquals(expectedStudentList.toArray(), actualStudentList.toArray());
    }

    @Test
    void addMultiple_shouldThrowIllegalArgumentException_whenStudentListIsEmpty() {
        List<Student> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addMultiple(emptyStudentList);
        });
    }

    @Test
    void addMultiple_shouldThrowIllegalArgumentException_whenStudentListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addMultiple(null);
        });
    }

    @Test
    void addNew_shouldThrowIllegalArgumentException_whenStudentIsInvalid() {
        Student invalidStudent = new Student();
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addNew(invalidStudent);
        });
    }

    @Test
    void addNew_shouldThrowIllegalArgumentException_whenStudentObjectNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addNew(null);
        });
    }

    @Test
    void addNew_shouldThrowIllegalArgumentException_whenUnableToAddStudent() {
        doThrow(new EmptyResultDataAccessException(1)).when(studentDao).persist(student);

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.addNew(student);
        });
    }

    @Test
    void updateGroups_shouldAssignStudents_whenStudentValid() {
        Student originalStudent1 = new Student();
        originalStudent1.setStudentId(1);
        Student student1 = new Student();
        student1.setStudentId(1);
        student1.setGroup(group1);
        Student student2 = new Student();
        student2.setStudentId(2);
        student2.setGroup(group2);
        Student originalStudent2 = new Student();
        originalStudent1.setStudentId(1);

        List<Student> studentList = Arrays.asList(student1, student2);

        doReturn(originalStudent1).when(studentDao).findById(1);
        doReturn(originalStudent2).when(studentDao).findById(2);

        studentService.updateGroups(studentList);

        verify(studentDao, times(1)).update(student1);
        verify(studentDao, times(1)).update(student2);
    }

    @Test
    void updateGroups_shouldNotThrowException_whenStudentListContainsInvalidStudentObject() {
        Student invalidStudent = new Student();
        List<Student> studentList = new ArrayList<>(Arrays.asList(invalidStudent));

        assertDoesNotThrow(() -> {
            studentService.updateGroups(studentList);
        });
    }

    @Test
    void assignToGroup_shouldThrowIllegalArgumentException_whenStudentIsNull() {

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignToGroup(null);
        });
    }

    @Test
    void assignToGroup_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        Student studentWithNoId = new Student();

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignToGroup(studentWithNoId);
        });
    }

    @Test
    void assignToGroup_shouldThrowIllegalArgumentException_whenGroupIdIsNull() {
        student.setGroup(null);
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignToGroup(student);
        });
    }

    @Test
    void assignToGroup_shouldNotThrowException_whenStudentDbManagerThrowsException() {
        doThrow(new EmptyResultDataAccessException(1)).when(studentDao).update(student);

        assertDoesNotThrow(() -> {
            studentService.assignToGroup(student);
        });
    }

    @Test
    void assignToCourse_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        Student newStudent = new Student();
        newStudent.setStudentId(1);
        doThrow(new EmptyResultDataAccessException(1)).when(courseDao).findById(null);
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignToCourse(1, null);
        });
    }

    @Test
    void assignToCourse_shouldThrowIllegalArgumentException_whenStudentIsNull() {
        doThrow(new EmptyResultDataAccessException(1)).when(studentDao).findById(null);
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignToCourse(null, 1);
        });
    }

    @Test
    void assignToCourse_shouldNotThrowException_whenStudentDbManagerThrowsException() {
        doThrow(new EmptyResultDataAccessException(1)).when(studentDao).update(student);
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.assignToCourse(1, 1);
        });
    }

    @Test
    void assignToCourse_shouldReturnNull_whenNoRowsAffected() {
        student.setCourses(new HashSet<>(Set.of(course1, course2)));
        doReturn(0).when(studentDao).update(student);

        int rowsAffected = studentService.assignToCourse(1, 3);

        assertEquals(0, rowsAffected);
    }

    @Test
    void updateCourses_shouldUpdateStudent_whenStudentIsValid() {
        List<Student> studentList = new ArrayList<>(Arrays.asList(student));
        studentService.updateCourses(studentList);
        verify(studentDao).update(student);
    }

    @Test
    void updateCourses_shouldThrowIllegalArgumentException_whenStudentListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.updateCourses(null);
        });
    }

    @Test
    void updateCourses_shouldThrowIllegalArgumentException_whenStudentListIsEmpty() {
        List<Student> invalidStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.updateCourses(invalidStudentList);
        });
    }

    @Test
    void updateCourses_shouldNotThrowException_whenStudentIsInvalid() {
        Student invalidStudent = new Student();
        List<Student> studentList = new ArrayList<>(Arrays.asList(invalidStudent));

        assertDoesNotThrow(() -> {
            studentService.updateCourses(studentList);
        });
    }

    @Test
    void delete_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.delete(null);
        });
    }

    @Test
    void delete_shoulddelete_whenInputCorrectStudentId() {
        Integer studentId = student.getStudentId();
        when(studentDao.delete(student)).thenReturn(1);
        studentService.delete(studentId);
        verify(studentDao).delete(student);
    }

    @Test
    void delete_shouldThrowIllegalArgumentException_whenStudentDbManagerThrowsException() {
        Integer studentId = student.getStudentId();

        doThrow(new EmptyResultDataAccessException(1)).when(studentDao).delete(student);

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.delete(studentId);
        });
    }

    @Test
    void findUnenrolled_shouldThrowIllegalArgumentException_whenCourseIdIsNull() {

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.findUnenrolled(null);
        });
    }

    @Test
    void findUnenrolled_shouldReturnExpectedStudentList_whenCourseIdIsCorrect() {
        Integer courseId = 2;
        List<Student> expectedStudentList = new ArrayList<>(Arrays.asList(student));
        doReturn(expectedStudentList).when(studentDao).findUnenrolled(courseId);

        List<Student> actualStudentList = studentService.findUnenrolled(courseId);

        assertArrayEquals(expectedStudentList.toArray(), actualStudentList.toArray());
    }

    @Test
    void findUnenrolled_shouldNotThrowException_whenStudentDbManagerThrowsException() {
        Integer courseId = 2;
        doThrow(new EmptyResultDataAccessException(1)).when(studentDao).findUnenrolled(courseId);

        assertDoesNotThrow(() -> {
            studentService.findUnenrolled(courseId);
        });
    }

    @Test
    void findUnenrolled_shouldReturnEmptyList_whenStudentDbManagerThrowsException() {
        Integer courseId = 2;
        doThrow(new EmptyResultDataAccessException(1)).when(studentDao).findUnenrolled(courseId);

        List<Student> actualStudentList = studentService.findUnenrolled(courseId);
        assertTrue(actualStudentList.isEmpty());
    }

    @Test
    void removeCourse_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        int courseId = 1;
        doThrow(new EmptyResultDataAccessException(1)).when(studentDao).findById(null);
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.removeCourse(null, courseId);
        });
    }

    @Test
    void removeCourse_shouldThrowIllegalArgumentException_whenCourseIdIsNull() {
        int studentId = 1;
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.removeCourse(studentId, null);
        });
    }

    @Test
    void removeCourse_shouldRemoveStudent_whenStudentIdAndCourseIdAreValid() {
        int studentId = 1;
        int courseId = 1;

        studentService.removeCourse(studentId, courseId);
        verify(studentDao).update(student);
    }

    @Test
    void removeCourse_shouldThrowIllegalArgumentException_whenStudentDbManagerThrowsException() {
        int studentId = 1;
        int courseId = 1;

        doThrow(new EmptyResultDataAccessException(1)).when(studentDao).update(student);

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.removeCourse(studentId, courseId);
        });
    }

    @Test
    void findByCourseName_shouldReturnExpectedStudent_whenInputCorrectCourseName() {
        String courseName = "Biology";

        List<Student> expectedStudentList = new ArrayList<>(Arrays.asList(student));

        doReturn(expectedStudentList).when(studentDao).findByCourseName(courseName);
        List<Student> actualStudentList = studentService.findByCourseName(courseName);

        assertArrayEquals(expectedStudentList.toArray(), actualStudentList.toArray());
    }

    @Test
    void findByCourseName_shouldNotThrowException_whenStudentDbManagerThrowsException() {
        String courseName = "Biology";
        doThrow(new EmptyResultDataAccessException(1)).when(studentDao).findByCourseName(courseName);

        assertDoesNotThrow(() -> {
            studentService.findByCourseName(courseName);
        });
    }

    @Test
    void findByCourseName_shouldThrowIllegalArgumentException_whenCourseNameIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.findByCourseName(null);
        });
    }

    @Test
    void findByCourseName_shouldThrowIllegalArgumentException_whenCourseNameIsEmpty() {
        String courseName = "";

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.findByCourseName(courseName);
        });
    }

    @Test
    void findByCourseName_shouldThrowIllegalArgumentException_whenCourseNameIsBlank() {
        String courseName = " ";

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.findByCourseName(courseName);
        });
    }

    @Test
    void findById_shouldReturnExpectedStudentList_whenStudentIdIsValid() {
        Integer studentId = 10;
        Student expectedStudent = student;
        doReturn(expectedStudent).when(studentDao).findById(studentId);
        Student actualStudent = studentService.findById(studentId);

        assertEquals(expectedStudent, actualStudent);
    }

    @Test
    void findById_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        doThrow(new EmptyResultDataAccessException(1)).when(studentDao).findById(null);
        assertThrows(IllegalArgumentException.class, () -> {
            studentService.findById(null);
        });
    }

    @Test
    void findById_shouldThrowIllegalArgumentException_whenStudentDbManagerThrowsException() {
        Integer studentId = 10;
        doThrow(new EmptyResultDataAccessException(1)).when(studentDao).findById(studentId);

        assertThrows(IllegalArgumentException.class, () -> {
            studentService.findById(studentId);
        });
    }

}
