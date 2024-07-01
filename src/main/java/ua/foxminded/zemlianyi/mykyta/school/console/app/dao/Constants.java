package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

public class Constants {
    private Constants() {
        throw new IllegalStateException("Utility class");
    }

    public static final String JDBC_URL = "jdbc:postgresql://localhost:5432/school";
    public static final String USERNAME = "postgres";
    public static final String PASSWORD = "1234";
    public static final String TABLE_CREATION_SQL_FILE_PATH = "src\\main\\resources\\DB_tables_creation";
    public static final String FIRST_NAME_FILE_PATH = "src\\main\\resources\\firstName.txt";
    public static final String LAST_NAME_FILE_PATH = "src\\main\\resources\\lastName.txt";
    public static final String COURSES_NAME_FILE_PATH = "src\\main\\resources\\coursesName.txt";
    public static final String GROUP_NAME_FORMAT = "%c%c-%d%d";
    public static final int ASCII_LAST_UPPERCASE_CHAR_CODE = 26;
    public static final int GROUP_NAME_MAX_INT = 10;
    public static final char GROUP_START_CHAR = 'A';

}
