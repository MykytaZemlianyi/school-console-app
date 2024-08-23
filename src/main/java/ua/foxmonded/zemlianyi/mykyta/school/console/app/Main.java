package ua.foxmonded.zemlianyi.mykyta.school.console.app;

import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.MenuOptionCreator;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.ConsoleOperator;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.InputReader;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.Screen;

public class Main {
    public static void main(String[] args) {

        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(System.getenv("PG_DB_URL"));
        dataSource.setUser(System.getenv("PG_DB_USERNAME"));
        dataSource.setPassword(System.getenv("PG_DB_PASSWORD"));

        DbService dbService = new DbService(dataSource);

        dbService.prepareDbBeforeStart();

        dbService.fillDBwithGeneratedData();

        InputReader inputReader = new InputReader();

        ConsoleOperator consoleOperator = new ConsoleOperator(inputReader);
        MenuOptionCreator menuOptionCreator = new MenuOptionCreator(dbService.getResponseService(), consoleOperator);
        Screen screen = new Screen(menuOptionCreator.createStartMenu(), inputReader, consoleOperator);

        screen.start();
    }
}
