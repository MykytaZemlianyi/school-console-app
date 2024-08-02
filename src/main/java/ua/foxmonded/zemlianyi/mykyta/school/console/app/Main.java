package ua.foxmonded.zemlianyi.mykyta.school.console.app;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.formula1reports.filereader.FileReaderServiceImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.choices.ChoiceListCreator;
import ua.foxminded.zemlianyi.mykyta.school.console.app.choices.ChoiceOptionBase;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker.FileContentBreaker;
import ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker.FileContentBreakerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.DataGeneratorImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.DataProviderImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.RandomIntSupplier;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.DataPreparator;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ResponseService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.ConsolePrinter;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.InputReader;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.Screen;

public class Main {
    public static void main(String[] args) {

        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(Constants.JDBC_URL);
        dataSource.setUser(Constants.USERNAME);
        dataSource.setPassword(Constants.PASSWORD);

        DbManager dbManager = new DbManager(dataSource);

        FileReaderServiceImpl fileReaderService = new FileReaderServiceImpl();
        File sqlFile = new File(Constants.TABLE_CREATION_SQL_FILE_PATH);

        FileContentBreaker fileContentBreakerImpl = new FileContentBreakerImpl();
        List<String> sqlFileContent = fileContentBreakerImpl.breakQueryFile(fileReaderService.getFileContent(sqlFile));

        dbManager.executeSqlBatchStatements(sqlFileContent);

        RandomIntSupplier random = new RandomIntSupplier();
        DataGeneratorImpl dataGenerator = new DataGeneratorImpl(random);

        File firstNamesFile = new File(Constants.FIRST_NAME_FILE_PATH);
        List<String> firstNamesList = fileReaderService.getFileContent(firstNamesFile);
        File lastNamesFile = new File(Constants.LAST_NAME_FILE_PATH);
        List<String> lastNamesList = fileReaderService.getFileContent(lastNamesFile);
        File coursesNamesFile = new File(Constants.COURSES_NAME_FILE_PATH);
        List<String> coursesNamesList = fileReaderService.getFileContent(coursesNamesFile);

        DataProviderImpl dataProvider = new DataProviderImpl(dataGenerator, dbManager);

        dataProvider.generateAndPushToDB(firstNamesList, lastNamesList, coursesNamesList,
                Constants.GROUP_LIST_MAX_CAPACITY, Constants.STUDENT_LIST_MAX_CAPACITY);

        InputReader inputReader = new InputReader();
        ConsolePrinter printer = new ConsolePrinter();
        ResponseService responseService = new ResponseService(inputReader, dbManager);
        ChoiceListCreator choiceListCreator = new ChoiceListCreator();
        List<ChoiceOptionBase<?>> choiceList = choiceListCreator.createChoiceList(responseService);

        Screen screen = new Screen(choiceList);

        printer.printToConsole(screen.getStartScreen());

        Integer userResponse = inputReader.readUserInteger();
        ChoiceOptionBase<?> choiceOption = screen.getChoiceList().get(userResponse);
        List<?> output = (List<?>) choiceOption.getResponse();

        DataPreparator dataPreparator = new DataPreparator();
        printer.printToConsole(dataPreparator.prepareGroupList((List<Group>) output));
    }
}
