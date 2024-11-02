package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@ExtendWith(MockitoExtension.class)
class DataGeneratorTest {

    DataGeneratorImpl dataGenerator;

    List<String> firstNames;
    List<String> lastNames;
    List<String> courseNames;
    int studentListSize = 3;
    int groupListSize = 3;

    RandomIntSupplier randomMock;

    @BeforeEach
    void setUp() {
        randomMock = mock(RandomIntSupplier.class);
        dataGenerator = new DataGeneratorImpl(randomMock);

        firstNames = Arrays.asList("James", "Michael", "Robert");
        lastNames = Arrays.asList("Smith", "Johnson", "Williams");
        courseNames = Arrays.asList("Mathematics", "Biology", "Chemistry");

    }

    @Test
    void generateStudentList_shouldReturnCorrectListSize_whenInputIsCorrect() {
        Student student1 = new Student();
        student1.setFirstName("James");
        student1.setLastName("Smith");

        Student student2 = new Student();
        student2.setFirstName("Michael");
        student2.setLastName("Johnson");

        Student student3 = new Student();
        student3.setFirstName("Robert");
        student3.setLastName("Williams");

        List<Student> expectedStudentList = new ArrayList<>();
        expectedStudentList.add(student1);
        expectedStudentList.add(student2);
        expectedStudentList.add(student3);

        when(randomMock.getRandomValue(anyInt())).thenReturn(0, 0, 1, 1, 2, 2);

        List<Student> actualOutput = dataGenerator.generateStudentList(firstNames, lastNames, studentListSize);
        assertArrayEquals(expectedStudentList.toArray(), actualOutput.toArray());
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputNullFirstNamesList() {

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(null, lastNames, studentListSize);
        });
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputEmptyFirstNamesList() {

        List<String> emptyFirstNameList = new ArrayList<String>();
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(emptyFirstNameList, lastNames, studentListSize);
        });
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputNullLastNamesList() {

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(firstNames, null, studentListSize);
        });
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputEmptyLastNamesList() {

        List<String> emptyLastNameList = new ArrayList<String>();
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(firstNames, emptyLastNameList, studentListSize);
        });
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputincorrectListSize() {

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(firstNames, lastNames, 0);
        });
    }

    @Test
    void generateGroupList_shouldReturnCorrectGroupList() {

        Group group1 = new Group();
        group1.setGroupName("AA-11");
        Group group2 = new Group();
        group2.setGroupName("BB-12");
        Group group3 = new Group();
        group3.setGroupName("CC-13");
        List<Group> expectedGroupList = Arrays.asList(group1, group2, group3);

        when(randomMock.getRandomValue(anyInt(), anyInt())).thenReturn(65, 65).thenReturn(66, 66).thenReturn(67, 67);
        when(randomMock.getRandomValue(anyInt())).thenReturn(1).thenReturn(2).thenReturn(3);
        List<Group> actualGroupList = dataGenerator.generateGroupList(groupListSize);
        assertArrayEquals(expectedGroupList.toArray(), actualGroupList.toArray());
    }

    @Test
    void generateGroupList_shouldThrowsIllegalArgumentException_whenGroupListSizeLessThan1() {

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateGroupList(0);
        });
    }

    @Test
    void generateCourseList_shouldReturnCorrectList_whenInputCorrect() {
        List<String> courseNamesList = Arrays.asList("Mathematics", "Biology", "Chemistry");
        List<Course> expectedCourseList = new ArrayList<>();
        Course course1 = new Course();
        course1.setName("Mathematics");

        Course course2 = new Course();
        course2.setName("Biology");

        Course course3 = new Course();
        course3.setName("Chemistry");

        expectedCourseList.add(course1);
        expectedCourseList.add(course2);
        expectedCourseList.add(course3);

        List<Course> actualCourseList = dataGenerator.generateCourseList(courseNamesList);

        for (int i = 0; i < expectedCourseList.size(); i++) {
            Course expectedCourse = expectedCourseList.get(i);
            Course actualCourse = actualCourseList.get(i);
            assertEquals(expectedCourse.getName(), actualCourse.getName());
        }

    }

    @Test
    void generateCourseList_shouldThrowsIllegalArgumentException_whenInputListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateCourseList(null);
        });
    }

    @Test
    void generateCourseList_shouldThrowsIllegalArgumentException_whenInputListIsEmpty() {
        List<String> emptyCourseNameList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateCourseList(emptyCourseNameList);
        });
    }

    @Test
    void assignStudentsToGroups_shouldAssignStudentToGroup_whenInputCorrectLists() {
        int studentId = 123;
        int groupId = 5;

        Student student = new Student();
        student.setStudentId(studentId);
        List<Student> studentList = Arrays.asList(student);

        Group group = new Group();
        group.setGroupId(groupId);
        List<Group> groupList = Arrays.asList(group);

        dataGenerator.assignStudentsToGroups(studentList, groupList);

        assertEquals(student.getGroup(), group);
        assertEquals(group.getStudents(), Set.of(student));
    }

    @Test
    void assignStudentsToGroups_shouldFindNextGroup_whenStudentsInGroupIsMax() {
        int studentId = 123;
        int group1Id = 5;
        int group2Id = 6;
        when(randomMock.getRandomValue(anyInt())).thenReturn(0, 1);

        Student student = spy(new Student());
        student.setStudentId(studentId);
        List<Student> studentList = Arrays.asList(student);

        Group group1 = spy(Group.class);
        Group group2 = spy(Group.class);

        Set<Student> group1Students = new HashSet<>();
        for (int i = 0; i < Constants.MAX_STUDENTS_IN_GROUP; i++) {
            Student currentStudent = new Student();
            currentStudent.setStudentId(i);
            group1Students.add(currentStudent);
        }

        group1.setGroupId(group1Id);
        group1.setStudents(group1Students);

        group2.setGroupId(group2Id);

        List<Group> groupList = Arrays.asList(group1, group2);

        dataGenerator.assignStudentsToGroups(studentList, groupList);

        verify(group1, never()).addStudent(student);
        verify(student, never()).setGroup(group1);

        verify(student).setGroup(group2);
        verify(group2, times(2)).addStudent(student);
    }

    @Test
    void assignStudentsToGroups_shouldThrowIllegalArgumentException_whenInputEmptyStudentList() {
        List<Student> emptyStudentList = new ArrayList<>();
        List<Group> groupList = Arrays.asList(new Group());

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToGroups(emptyStudentList, groupList);
        });
    }

    @Test
    void assignStudentsToGroups_shouldThrowIllegalArgumentException_whenInputStudentListIsNull() {
        List<Group> groupList = Arrays.asList(new Group());

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToGroups(null, groupList);
        });
    }

    @Test
    void assignStudentsToGroups_shouldThrowIllegalArgumentException_whenInputEmptyGroupList() {
        List<Student> studentList = Arrays.asList(new Student());
        List<Group> emptyGroupList = new ArrayList<>();

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToGroups(studentList, emptyGroupList);
        });
    }

    @Test
    void assignStudentsToGroups_shouldThrowIllegalArgumentException_whenInputGroupListIsNull() {
        List<Student> studentList = Arrays.asList(new Student());

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToGroups(studentList, null);
        });
    }

    @Test
    void assignStudentToCourses_shouldAssignStudent_whenStudentNotOnCourse() {
        Student student = spy(new Student());
        List<Student> studentList = Arrays.asList(student);

        Course course1 = spy(new Course());
        course1.setCourseId(1);
        List<Course> courseList = Arrays.asList(course1);

        dataGenerator.assignStudentsToCourses(studentList, courseList);

        verify(student).addCourse(course1);
        verify(course1, times(2)).addStudent(student);
    }

    @Test
    void assignStudentToCourses_shouldAssignStudentOnSecondCourse_whenStudentAlreadyOnFirstCourseCourse() {

        int studentId = 123;
        int course1Id = 1;
        int course2Id = 2;

        Course course1 = spy(new Course());
        course1.setCourseId(course1Id);

        Course course2 = spy(new Course());
        course2.setCourseId(course2Id);

        Student student = spy(new Student());
        student.setStudentId(studentId);
        student.addCourse(course1);

        List<Student> studentList = Arrays.asList(student);

        List<Course> courseList = Arrays.asList(course1, course2);

        when(randomMock.getRandomValue(Constants.MAX_COURSES_FOR_STUDENT)).thenReturn(1);
        when(randomMock.getRandomValue(courseList.size())).thenReturn(0, 1);
        dataGenerator.assignStudentsToCourses(studentList, courseList);

        verify(student, times(1)).addCourse(course1);
        verify(course1, times(1)).addStudent(student);

        verify(student).addCourse(course2);
        verify(course2, times(2)).addStudent(student);

    }

    @Test
    void assignStudentToCourses_shouldThrowIllegalArgumentException_whenInputStudentListIsNull() {
        List<Course> courseList = Arrays.asList(new Course());
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToCourses(null, courseList);
        });
    }

    @Test
    void assignStudentToCourses_shouldThrowIllegalArgumentException_whenInputStudentListIsEmpty() {
        List<Course> courseList = Arrays.asList(new Course());
        List<Student> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToCourses(emptyStudentList, courseList);
        });
    }

    @Test
    void assignStudentToCourses_shouldThrowIllegalArgumentException_whenInputCourseListIsNull() {
        List<Student> studentList = Arrays.asList(new Student());
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToCourses(studentList, null);
        });
    }

    @Test
    void assignStudentToCourses_shouldThrowIllegalArgumentException_whenInputCoursetListIsEmpty() {
        List<Student> studentList = Arrays.asList(new Student());
        List<Course> emptyCourseList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToCourses(studentList, emptyCourseList);
        });
    }

}
