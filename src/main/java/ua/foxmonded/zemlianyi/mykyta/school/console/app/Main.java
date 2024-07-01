package ua.foxmonded.zemlianyi.mykyta.school.console.app;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.formula1reports.filereader.FileReaderServiceImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.SqlTableCreator;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker.FileContentBreaker;
import ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker.FileContentBreakerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.StudentGeneratorImpl;

public class Main {
    public static void main(String[] args) {

        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(Constants.JDBC_URL);
        dataSource.setUser(Constants.USERNAME);
        dataSource.setPassword(Constants.PASSWORD);

        FileReaderServiceImpl fileReaderService = new FileReaderServiceImpl();
        File sqlFile = new File(Constants.TABLE_CREATION_SQL_FILE_PATH);
        SqlTableCreator sqlTableCreator = new SqlTableCreator(dataSource);

        FileContentBreaker fileContentBreakerImpl = new FileContentBreakerImpl();
        List<String> sqlFileContent = fileContentBreakerImpl.breakQueryFile(fileReaderService.getFileContent(sqlFile));
        sqlTableCreator.executeSqlStatement(sqlFileContent);

        Random random = new Random();
        File firstNamesFile = new File(Constants.FIRST_NAME_FILE_PATH);
        List<String> firstNamesList = fileReaderService.getFileContent(firstNamesFile);
        File lastNamesFile = new File(Constants.LAST_NAME_FILE_PATH);
        List<String> lastNamesList = fileReaderService.getFileContent(lastNamesFile);
        File coursesNamesFile = new File(Constants.COURSES_NAME_FILE_PATH);
        List<String> coursesNamesList = fileReaderService.getFileContent(coursesNamesFile);
        StudentGeneratorImpl dataGenerator = new StudentGeneratorImpl(firstNamesList, lastNamesList, coursesNamesList,
                random);

        List<Student> studentList = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            studentList.add(dataGenerator.generateStudentEntity());
            System.out.println(studentList.get(i).getFirstName() + " " + studentList.get(i).getLastName());
        }

        System.out.println("--------------------------- \n");

        List<Course> courseList = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            courseList.add(dataGenerator.generateCourse());
            System.out.println(courseList.get(i).getName() + " " + courseList.get(i).getCourseDescription());
        }

    }
}
