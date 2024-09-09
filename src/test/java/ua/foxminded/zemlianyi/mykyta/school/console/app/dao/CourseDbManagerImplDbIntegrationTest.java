package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

class CourseDbManagerImplDbIntegrationTest {
    CourseDbManagerImpl courseDbManager;
    PGSimpleDataSource dataSource;
    Course course;

    @BeforeEach
    void setUp() {

        course = new Course();
        course.setName("very good course");
        course.setCourseDescription("description of course");

        dataSource = new PGSimpleDataSource();
        dataSource.setURL("jdbc:postgresql://localhost:5432/school");
        dataSource.setUser("postgres");
        dataSource.setPassword("1234");

        courseDbManager = new CourseDbManagerImpl(dataSource);
    }

    @Test
    void addNewCourse__shouldAddCourse_whenCourseIsValid() {

        Course expectedCourse = courseDbManager.addNewCourse(course);

        Course actualCourse = findCourse(expectedCourse.getCourseId());

        assertEquals(expectedCourse, actualCourse);

        removeCourse();
    }

    private Course findCourse(int courseId) {
        Course actualCourse = new Course();

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement("SELECT * FROM school_schema.courses WHERE course_id = ?")) {

            preparedStatement.setInt(1, courseId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    actualCourse.setCourseId(resultSet.getInt("course_id"));
                    actualCourse.setName(resultSet.getString("course_name"));
                    actualCourse.setCourseDescription(resultSet.getString("course_description"));
                }

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return actualCourse;
    }

    private void removeCourse() {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement("DELETE FROM school_schema.courses WHERE course_name = ?")) {

            preparedStatement.setString(1, "very good course");
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Test
    void getCourses_shouldReturnCorrectCourseList_whenDbConnectionValid() {
        List<Course> expectedCourseList = new ArrayList<>();

        Course mathematics = new Course();
        mathematics.setCourseId(1);
        mathematics.setName("Mathematics");
        expectedCourseList.add(mathematics);

        Course biology = new Course();
        biology.setCourseId(2);
        biology.setName("Biology");
        expectedCourseList.add(biology);

        Course chemistry = new Course();
        chemistry.setCourseId(3);
        chemistry.setName("Chemistry");
        expectedCourseList.add(chemistry);

        Course physics = new Course();
        physics.setCourseId(4);
        physics.setName("Physics");
        expectedCourseList.add(physics);

        Course computerScience = new Course();
        computerScience.setCourseId(5);
        computerScience.setName("Computer Science");
        expectedCourseList.add(computerScience);

        Course history = new Course();
        history.setCourseId(6);
        history.setName("History");
        expectedCourseList.add(history);

        Course literature = new Course();
        literature.setCourseId(7);
        literature.setName("Literature");
        expectedCourseList.add(literature);

        Course psychology = new Course();
        psychology.setCourseId(8);
        psychology.setName("Psychology");
        expectedCourseList.add(psychology);

        Course economics = new Course();
        economics.setCourseId(9);
        economics.setName("Economics");
        expectedCourseList.add(economics);

        Course philosophy = new Course();
        philosophy.setCourseId(10);
        philosophy.setName("Philosophy");
        expectedCourseList.add(philosophy);

        List<Course> actualCourseList = courseDbManager.getCourses();

        assertEquals(10, actualCourseList.size());
        assertArrayEquals(expectedCourseList.toArray(), actualCourseList.toArray());
    }

    @Test
    void getCoursesForStudent_shouldReturnCorrectCoursesList_whenStudentExists() {
        List<Course> expectedCourseList = new ArrayList<>();

        Course course1 = new Course();
        course1.setCourseId(1);
        course1.setName("Mathematics");

        Course course2 = new Course();
        course2.setCourseId(2);
        course2.setName("Biology");

        Course course3 = new Course();
        course3.setCourseId(3);
        course3.setName("Chemistry");

        expectedCourseList.add(course1);
        expectedCourseList.add(course2);
        expectedCourseList.add(course3);

        StudentDbManagerImpl studentDbManager = new StudentDbManagerImpl(dataSource);

        Student preparedStudent = prepareStudentInDb();

        preparedStudent = studentDbManager.addNewStudent(preparedStudent);
        studentDbManager.assignStudentToCourses(preparedStudent);

        List<Course> actualCourseList = courseDbManager.getCoursesForStudent(preparedStudent.getStudentId());

        assertArrayEquals(expectedCourseList.toArray(), actualCourseList.toArray());

        studentDbManager.deleteStudent(preparedStudent.getStudentId());
    }

    private Student prepareStudentInDb() {
        Student student = new Student();
        student.setFirstName("Mykyta");
        student.setLastName("Zemlianyi");
        student.setGroupId(1);
        student.setCourseIdList(Arrays.asList(1, 2, 3));
        return student;
    }

}
