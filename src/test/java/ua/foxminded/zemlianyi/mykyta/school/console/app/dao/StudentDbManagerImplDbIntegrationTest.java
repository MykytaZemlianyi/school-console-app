package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

class StudentDbManagerImplDbIntegrationTest {
    StudentDbManagerImpl studentDbManager;

    Student student;

    PGSimpleDataSource dataSource;

    @BeforeEach
    void setUp() {

        student = new Student();
        student.setFirstName("Mykyta");
        student.setLastName("Zemlianyi");
        student.setStudentId(1);
        student.setGroupId(10);
        student.setCourseIdList(Arrays.asList(1, 2, 3));

        dataSource = new PGSimpleDataSource();
        dataSource.setURL("jdbc:postgresql://localhost:5432/school");
        dataSource.setUser("postgres");
        dataSource.setPassword("1234");

        studentDbManager = new StudentDbManagerImpl(dataSource);
    }

    @Test
    void addNewStudent_shouldAddNewStudent_whenStudentIsValid() {
        student.setCourseIdList(new ArrayList<>());

        Student expectedStudent = studentDbManager.addNewStudent(student);

        Student actualStudent = findStudent(expectedStudent.getStudentId());

        assertEquals(expectedStudent, actualStudent);

        studentDbManager.deleteStudent(expectedStudent.getStudentId());
    }

    private Student findStudent(int studentId) {
        Student actualStudent = new Student();

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement("Select * From school_schema.students Where student_id = ?")) {
            preparedStatement.setInt(1, studentId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    actualStudent.setStudentId(resultSet.getInt("student_id"));
                    actualStudent.setFirstName(resultSet.getString("student_first_name"));
                    actualStudent.setLastName(resultSet.getString("student_last_name"));
                    actualStudent.setGroupId(resultSet.getInt("group_id"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return actualStudent;
    }

    @Test
    void deleteStudent_shouldDeleteStudent_whenStudentIdIsCorrect() {
        Student expectedStudent = studentDbManager.addNewStudent(student);
        int studentId = expectedStudent.getStudentId();

        if (expectedStudent.equals(findStudent(studentId))) {

            studentDbManager.deleteStudent(studentId);

            Student emptyStudentNotFound = new Student();
            Student actualStudent = findStudent(studentId);

            assertEquals(emptyStudentNotFound, actualStudent);
        }
    }

}
