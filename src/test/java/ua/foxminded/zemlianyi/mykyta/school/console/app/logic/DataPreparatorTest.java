package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

class DataPreparatorTest {
    DataPreparator dataPreparator = new DataPreparator();

    @Test
    void prepareStudentInGroupList_shouldReturnCorrectList_whenInputCorrectGroupList() {
        List<String> expectedList = new ArrayList<>();
        expectedList.add("ID | Group | Students");
        expectedList.add("1  | AA-11 | 5");
        expectedList.add("2  | AB-12 | 3");

        List<Group> groupList = new ArrayList<>();
        Group group1 = new Group();
        group1.setGroupId(1);
        group1.setGroupName("AA-11");
        group1.setStudentIdList(Set.of(1, 2, 3, 4, 5));

        Group group2 = new Group();
        group2.setGroupId(2);
        group2.setGroupName("AB-12");
        group2.setStudentIdList(Set.of(1, 2, 3));

        groupList.add(group1);
        groupList.add(group2);

        List<String> actualList = dataPreparator.prepareStudentInGroupList(groupList);

        assertArrayEquals(expectedList.toArray(), actualList.toArray());
    }

    @Test
    void prepareStudentInGroupList_shouldReturnCorrectList_whenInputGroupListWithEmptyGroup() {
        List<String> expectedList = new ArrayList<>();
        expectedList.add("ID | Group | Students");
        expectedList.add("1  | AA-11 | 5");

        List<Group> groupList = new ArrayList<>();
        Group group1 = new Group();
        group1.setGroupId(1);
        group1.setGroupName("AA-11");
        group1.setStudentIdList(Set.of(1, 2, 3, 4, 5));

        Group group2 = new Group();

        groupList.add(group1);
        groupList.add(group2);

        List<String> actualList = dataPreparator.prepareStudentInGroupList(groupList);

        assertArrayEquals(expectedList.toArray(), actualList.toArray());
    }

    @Test
    void prepareStudentInGroupList_shouldReturnCorrectList_whenInputGroupListContainsNullGroup() {
        List<String> expectedList = new ArrayList<>();
        expectedList.add("ID | Group | Students");
        expectedList.add("1  | AA-11 | 5");

        List<Group> groupList = new ArrayList<>();
        Group group1 = new Group();
        group1.setGroupId(1);
        group1.setGroupName("AA-11");
        group1.setStudentIdList(Set.of(1, 2, 3, 4, 5));

        groupList.add(group1);
        groupList.add(null);

        List<String> actualList = dataPreparator.prepareStudentInGroupList(groupList);

        assertArrayEquals(expectedList.toArray(), actualList.toArray());
    }

    @Test
    void prepareStudentInGroupList_shouldThrowIllegalArgumentException_whenInputGroupListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            dataPreparator.prepareStudentInGroupList(null);
        });
    }

    @Test
    void prepareStudentListForStudentInCourse_shouldReturnCorrectList_whenInputCorrectStudentList() {
        List<String> expectedList = new ArrayList<>();
        expectedList.add("ID | Student");
        expectedList.add("1  | Ivan Ivanov");
        expectedList.add("2  | Mykyta Zemlianyi");

        List<Student> studentList = new ArrayList<>();
        Student student1 = new Student();
        student1.setStudentId(1);
        student1.setFirstName("Ivan");
        student1.setLastName("Ivanov");

        Student student2 = new Student();
        student2.setStudentId(2);
        student2.setFirstName("Mykyta");
        student2.setLastName("Zemlianyi");

        studentList.add(student1);
        studentList.add(student2);

        List<String> actualList = dataPreparator.prepareStudentListForStudentInCourse(studentList);

        assertArrayEquals(expectedList.toArray(), actualList.toArray());
    }

    @Test
    void prepareStudentListForStudentInCourse_shouldReturnCorrectList_whenStudentListContainsEmptyStudent() {
        List<String> expectedList = new ArrayList<>();
        expectedList.add("ID | Student");
        expectedList.add("1  | Ivan Ivanov");

        List<Student> studentList = new ArrayList<>();
        Student student1 = new Student();
        student1.setStudentId(1);
        student1.setFirstName("Ivan");
        student1.setLastName("Ivanov");

        Student student2 = new Student();

        studentList.add(student1);
        studentList.add(student2);

        List<String> actualList = dataPreparator.prepareStudentListForStudentInCourse(studentList);

        assertArrayEquals(expectedList.toArray(), actualList.toArray());
    }

    @Test
    void prepareStudentListForStudentInCourse_shouldReturnCorrectList_whenStudentListContainsNullStudent() {
        List<String> expectedList = new ArrayList<>();
        expectedList.add("ID | Student");
        expectedList.add("1  | Ivan Ivanov");

        List<Student> studentList = new ArrayList<>();
        Student student1 = new Student();
        student1.setStudentId(1);
        student1.setFirstName("Ivan");
        student1.setLastName("Ivanov");

        studentList.add(student1);
        studentList.add(null);

        List<String> actualList = dataPreparator.prepareStudentListForStudentInCourse(studentList);

        assertArrayEquals(expectedList.toArray(), actualList.toArray());
    }

    @Test
    void prepareStudentListForStudentInCourse_shouldReturnCorrectList_whenStudentListContainsRecordsWithoutFirstNames() {
        List<String> expectedList = new ArrayList<>();
        expectedList.add("ID | Student");
        expectedList.add("1  | Ivan Ivanov");
        expectedList.add("2  |  Zemlianyi");

        List<Student> studentList = new ArrayList<>();
        Student student1 = new Student();
        student1.setStudentId(1);
        student1.setFirstName("Ivan");
        student1.setLastName("Ivanov");

        Student student2 = new Student();
        student2.setStudentId(2);
        student2.setLastName("Zemlianyi");

        studentList.add(student1);
        studentList.add(student2);

        List<String> actualList = dataPreparator.prepareStudentListForStudentInCourse(studentList);

        assertArrayEquals(expectedList.toArray(), actualList.toArray());
    }

    @Test
    void prepareStudentListForStudentInCourse_shouldReturnCorrectList_whenStudentListContainsRecordsWithoutLastNames() {
        List<String> expectedList = new ArrayList<>();
        expectedList.add("ID | Student");
        expectedList.add("1  | Ivan Ivanov");
        expectedList.add("2  | Mykyta ");

        List<Student> studentList = new ArrayList<>();
        Student student1 = new Student();
        student1.setStudentId(1);
        student1.setFirstName("Ivan");
        student1.setLastName("Ivanov");

        Student student2 = new Student();
        student2.setStudentId(2);
        student2.setFirstName("Mykyta");

        studentList.add(student1);
        studentList.add(student2);

        List<String> actualList = dataPreparator.prepareStudentListForStudentInCourse(studentList);

        assertArrayEquals(expectedList.toArray(), actualList.toArray());
    }

    @Test
    void prepareStudentListForStudentInCourse_shouldThrowIllegalArgumentException_whenStudentListisNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            dataPreparator.prepareStudentListForStudentInCourse(null);
        });
    }

    @Test
    void prepareCourseListToPrint_shouldReturnCorrectCourseList_wheninputCourseListIsCorrect() {
        List<String> expectedList = new ArrayList<>();
        expectedList.add("ID | Course");
        expectedList.add("1  | Mathematics");
        expectedList.add("2  | Biology");

        List<Course> courseList = new ArrayList<>();
        Course course1 = new Course();
        course1.setCourseId(1);
        course1.setName("Mathematics");

        Course course2 = new Course();
        course2.setCourseId(2);
        course2.setName("Biology");

        courseList.add(course1);
        courseList.add(course2);

        List<String> actualList = dataPreparator.prepareCourseListToPrint(courseList);

        assertArrayEquals(expectedList.toArray(), actualList.toArray());
    }

    @Test
    void prepareCourseListToPrint_shouldReturnCorrectCourseList_whenCourseListContainsEmptyCourse() {
        List<String> expectedList = new ArrayList<>();
        expectedList.add("ID | Course");
        expectedList.add("1  | Mathematics");

        List<Course> courseList = new ArrayList<>();
        Course course1 = new Course();
        course1.setCourseId(1);
        course1.setName("Mathematics");

        Course course2 = new Course();

        courseList.add(course1);
        courseList.add(course2);

        List<String> actualList = dataPreparator.prepareCourseListToPrint(courseList);

        assertArrayEquals(expectedList.toArray(), actualList.toArray());
    }

    @Test
    void prepareCourseListToPrint_shouldReturnCorrectCourseList_whenCourseListContainsNullCourse() {
        List<String> expectedList = new ArrayList<>();
        expectedList.add("ID | Course");
        expectedList.add("1  | Mathematics");

        List<Course> courseList = new ArrayList<>();
        Course course1 = new Course();
        course1.setCourseId(1);
        course1.setName("Mathematics");

        courseList.add(course1);
        courseList.add(null);

        List<String> actualList = dataPreparator.prepareCourseListToPrint(courseList);

        assertArrayEquals(expectedList.toArray(), actualList.toArray());
    }

    @Test
    void prepareCourseListToPrint_shouldThrowIllegalArgumentException_whenCourseListNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            dataPreparator.prepareCourseListToPrint(null);
        });
    }

    @Test
    void calculateSpacesForIndexColumn_shouldReturnCorrectAmountOfSpaces() {
        int input = 5;
        String expectedString = "  ";
        String actualString = dataPreparator.calculateSpacesForIndexColumn(input);
        assertEquals(expectedString, actualString);

        input = 12;
        expectedString = " ";
        actualString = dataPreparator.calculateSpacesForIndexColumn(input);
        assertEquals(expectedString, actualString);

        input = 123;
        expectedString = "";
        actualString = dataPreparator.calculateSpacesForIndexColumn(input);
        assertEquals(expectedString, actualString);

        input = 1234;
        expectedString = "";
        actualString = dataPreparator.calculateSpacesForIndexColumn(input);
        assertEquals(expectedString, actualString);
    }

}
