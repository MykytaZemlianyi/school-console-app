package ua.foxminded.zemlianyi.mykyta.school.console.app.database;

public class Constants {
    private Constants() {
        throw new IllegalStateException("Utility class");
    }

    public static final String JDBC_URL = "jdbc:postgresql://localhost:5432/school";
    public static final String USERNAME = "postgres";
    public static final String PASSWORD = "1234";
    public static final String TABLE_CREATION_SQL_FILE_PATH = "src\\main\\resources\\DB_tables_creation";
    public static final String REGEX_QUERY_STRUCTURE = null; // TODO write regex

}
