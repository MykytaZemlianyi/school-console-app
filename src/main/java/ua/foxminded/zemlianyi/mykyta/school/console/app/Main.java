package ua.foxminded.zemlianyi.mykyta.school.console.app;

import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.formula1reports.filereader.FileReaderService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.*;
import ua.foxminded.zemlianyi.mykyta.school.console.app.fileoperators.FileContentBreakerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.fileoperators.FileReaderServiceImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.*;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.*;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.*;

public class Main {
    public static void main(String[] args) {

        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(System.getenv("PG_DB_URL"));
        dataSource.setUser(System.getenv("PG_DB_USERNAME"));
        dataSource.setPassword(System.getenv("PG_DB_PASSWORD"));

        FileReaderService fileReaderService = new FileReaderServiceImpl();
        FileContentBreakerImpl fileContentBreakerImpl = new FileContentBreakerImpl();

        RandomIntSupplier random = new RandomIntSupplier();
        DataGenerator dataGenerator = new DataGeneratorImpl(random);
        StudentDbManager studentDbManager = new StudentDbManagerImpl(dataSource);
        GroupDbManager groupDbManager = new GroupDbManagerImpl(dataSource);
        CourseDbManager courseDbManager = new CourseDbManagerImpl(dataSource);
        DataProviderImpl dataProvider = new DataProviderImpl(dataGenerator, studentDbManager, groupDbManager,
                courseDbManager);
        DbManager dbManager = new DbManagerImpl(dataSource);

        DbService dbService = new DbService(fileReaderService, fileContentBreakerImpl, dbManager, dataProvider);

        dbService.prepareDbBeforeStart();

        dbService.fillDBwithGeneratedData();

        InputReader inputReader = new InputReader();

        ConsoleOperator consoleOperator = new ConsoleOperator(inputReader);

        DataPreparator dataPreparator = new DataPreparator();
        ResponseService responceService = new ResponseService(studentDbManager, groupDbManager, courseDbManager,
                dataPreparator);
        MenuOptionCreator menuOptionCreator = new MenuOptionCreator(responceService, consoleOperator);

        Screen screen = new Screen(menuOptionCreator.createStartMenu(), inputReader, consoleOperator);

        screen.start();
    }
}
