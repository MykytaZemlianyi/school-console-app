package ua.foxmonded.zemlianyi.mykyta.school.console.app;

import java.io.File;
import java.util.List;

import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.formula1reports.filereader.FileReaderServiceImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDbManagerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManagerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDbManagerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManagerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker.FileContentBreaker;
import ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker.FileContentBreakerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.DataGeneratorImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.DataProviderImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.RandomIntSupplier;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.DataPreparator;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.MenuOptionCreator;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ResponseService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.ConsoleOperator;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.InputReader;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.Screen;

public class Main {
    public static void main(String[] args) {

        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(System.getenv("PG_DB_URL"));
        dataSource.setUser(System.getenv("PG_DB_USERNAME"));
        dataSource.setPassword(System.getenv("PG_DB_PASSWORD"));

        RandomIntSupplier random = new RandomIntSupplier();

        DataGeneratorImpl dataGenerator = new DataGeneratorImpl(random);
        DbManager dbManagerImpl = new DbManagerImpl(dataSource);
        StudentDbManager studentDbManagerImpl = new StudentDbManagerImpl(dataSource);
        GroupDbManager groupDbManager = new GroupDbManagerImpl(dataSource);
        CourseDbManager courseDbManager = new CourseDbManagerImpl(dataSource);
        DataPreparator dataPreparator = new DataPreparator();
        InputReader inputReader = new InputReader();

        FileReaderServiceImpl fileReaderService = new FileReaderServiceImpl();
        File sqlFile = new File(Constants.TABLE_CREATION_SQL_FILE_PATH);

        FileContentBreaker fileContentBreakerImpl = new FileContentBreakerImpl();
        List<String> sqlFileContent = fileContentBreakerImpl.breakQueryFile(fileReaderService.getFileContent(sqlFile));

        // dbManagerImpl.executeSqlBatchStatements(sqlFileContent);

        File firstNamesFile = new File(Constants.FIRST_NAME_FILE_PATH);
        List<String> firstNamesList = fileReaderService.getFileContent(firstNamesFile);
        File lastNamesFile = new File(Constants.LAST_NAME_FILE_PATH);
        List<String> lastNamesList = fileReaderService.getFileContent(lastNamesFile);
        File coursesNamesFile = new File(Constants.COURSES_NAME_FILE_PATH);
        List<String> coursesNamesList = fileReaderService.getFileContent(coursesNamesFile);

        DataProviderImpl dataProvider = new DataProviderImpl(dataGenerator, studentDbManagerImpl, groupDbManager,
                courseDbManager);

        // dataProvider.generateAndPushToDB(firstNamesList, lastNamesList,
        // coursesNamesList,
        // Constants.GROUP_LIST_MAX_CAPACITY, Constants.STUDENT_LIST_MAX_CAPACITY);

        ResponseService responseService = new ResponseService(studentDbManagerImpl, groupDbManager, courseDbManager,
                dataPreparator);
        ConsoleOperator consoleOperator = new ConsoleOperator(inputReader);
        MenuOptionCreator menuOptionCreator = new MenuOptionCreator(responseService, consoleOperator);
        Screen screen = new Screen(menuOptionCreator.createStartMenu(), inputReader, consoleOperator);

        screen.start();
    }
}
