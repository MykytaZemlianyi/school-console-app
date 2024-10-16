package ua.foxminded.zemlianyi.mykyta.school.console.app.main;

public class Constants {
    private Constants() {
        throw new IllegalStateException("Utility class");
    }

    public static final String TABLE_CREATION_SQL_FILE_PATH = "src\\main\\resources\\DB_tables_creation.sql";
    public static final String FIRST_NAME_FILE_PATH = "src\\main\\resources\\firstName.txt";
    public static final String LAST_NAME_FILE_PATH = "src\\main\\resources\\lastName.txt";
    public static final String COURSES_NAME_FILE_PATH = "src\\main\\resources\\coursesName.txt";

    public static final String DAO_EXCEPTION = "Error when executing query - {}";
    public static final String LOGGER_DB_CLOSE_CONNECTION_ERROR_MSG = "Unable to close connection or statement - {}: {}, {}";
    public static final String LOGGER_DB_EXECUTION_INFO_MSG = "executing prepared statement - {}";
    public static final String UPDATE_SUCCESS_LOG = "jdbcTemplate affected {} rows. Update successfull. New ID: {}";
    public static final String UPDATE_ERROR_LOG = "jdbcTemplate affected {} rows. Update failed";

    public static final int STUDENT_LIST_MAX_CAPACITY = 200;
    public static final int GROUP_LIST_MAX_CAPACITY = 10;
    public static final int GROUP_NAME_MAX_INT = 89;
    public static final char GROUP_NAME_START_ASCII_CODE = 65;
    public static final int GROUP_NAME_END_ASCII_CODE = 90;
    public static final String GROUP_NAME_FORMAT = "%c%c-%d";
    public static final String GROUP_NAME_REGEX = "^[a-zA-Z]{2}-\\d{2}$";

    public static final String STUDENT_ID_NULL_MSG = "Student ID is null";
    public static final String COURSE_ID_NULL_MSG = "Course ID is null";

    public static final String STUDENT_OBJECT_INVALID_MSG = "Student object is invalid";
    public static final String STUDENT_OBJECT_SKIP_MSG = "Skipping student - {}, {}";
    public static final String STUDENT_LIST_INVALID_MSG = "Student list is invalid";
    public static final String ADD_STUDENT_ERROR = "Error when adding student";
    public static final String FIND_STUDENT_ERROR = "Unable to find student";
    public static final String DELETE_STUDENT_ERROR = "Unable to delete student";

    public static final String GROUP_OBJECT_INVALID_MSG = "Group object is invalid";
    public static final String GROUP_OBJECT_SKIP_MSG = "Skipping group - {}, {}";
    public static final String GROUP_LIST_INVALID_MSG = "Group list is invalid";
    public static final String ADD_GROUP_ERROR = "Error when adding group";

    public static final String COURSE_OBJECT_INVALID_MSG = "Course object is invalid";
    public static final String COURSE_OBJECT_SKIP_MSG = "Skipping course - {}, {}";
    public static final String COURSE_LIST_INVALID_MSG = "Course list is invalid";
    public static final String EMPTY_COURSE_NAME_EXCEPTION = "Course name is null or empty";
    public static final String ADD_COURSE_ERROR = "Error when adding course";

    public static final String EMPTY_STRING = "";

    public static final String INSERT_INTO_STUDENT = "INSERT INTO school_schema.students (student_first_name, student_last_name, group_id) VALUES (?,?,?) RETURNING student_id;";
    public static final String INSERT_INTO_GROUPS = "INSERT INTO school_schema.groups (group_name) VALUES (?) RETURNING group_id;";
    public static final String INSERT_INTO_COURSE = "INSERT INTO school_schema.courses (course_name, course_description) VALUES (:courseName,:courseDescription) RETURNING course_id;";
    public static final String INSERT_INTO_STUDENT_COURSES = "INSERT INTO school_schema.student_courses (student_id,course_id) VALUES (?,?)";
    public static final String UPDATE_GROUP_ID_IN_STUDENT = "UPDATE school_schema.students set group_id =? where student_id =?";
    public static final String DELETE_STUDENT = "DELETE FROM school_schema.students WHERE student_id = ?";
    public static final String DELETE_STUDENT_FROM_COURSE = "DELETE FROM school_schema.student_courses WHERE student_id = ? AND course_id = ?";
    public static final String FIND_STUDENT_BY_ID = "SELECT * FROM school_schema.students WHERE student_id = ?";
    public static final String FIND_GROUPS_BY_STUDENT_COUNT = """
            WITH StudentCountInGroup AS (
            SELECT
                g.group_id,
                g.group_name,
                COUNT(s.student_id) AS student_count
            FROM
                school_schema.groups g
            LEFT JOIN
                school_schema.students s ON g.group_id = s.group_id
            GROUP BY
                g.group_id,
                g.group_name
            HAVING
                COUNT(s.student_id) <= ?
            )
            SELECT
                sc.group_id,
                sc.group_name,
                s.student_id
            FROM
                StudentCountInGroup sc
            LEFT JOIN
                school_schema.students s ON sc.group_id = s.group_id
            ORDER BY
                sc.group_id,
                s.student_id;
                        """;
    public static final String FIND_STUDENTS_IN_COURSE = """
            SELECT
                s.student_id,
                s.student_first_name,
                s.student_last_name,
                s.group_id,
                sc.course_id
            FROM
                school_schema.students s
            INNER JOIN
                school_schema.student_courses sc ON s.student_id = sc.student_id
            INNER JOIN
                school_schema.courses c ON sc.course_id = c.course_id
            WHERE
                c.course_name = ?
            ORDER BY
                s.student_id;
                        """;
    public static final String FIND_STUDENTS_THAT_ARE_NOT_ON_COURSE = """
            SELECT
                s.student_id,
                s.student_first_name,
                s.student_last_name,
                s.group_id
            FROM
                school_schema.students s
            LEFT JOIN
                school_schema.student_courses sc
            ON
                s.student_id = sc.student_id AND sc.course_id = ?
            WHERE
                sc.course_id IS NULL
            ORDER BY
                s.student_id;
            """;
    public static final String FIND_COURSES_FOR_STUDENT = """
            SELECT
                c.course_id,
                c.course_name,
                c.course_description
            FROM
                school_schema.courses c
            JOIN
                school_schema.student_courses sc ON c.course_id = sc.course_id
            WHERE
                sc.student_id = ?
            ORDER BY
                 c.course_id;
            """;
    public static final String GET_ROW_COUNT_FROM_ALL_TABLES = """
            SELECT COUNT(*)
            FROM school_schema.students s
            JOIN school_schema.student_courses sc ON s.student_id = sc.student_id
            JOIN school_schema.courses c ON sc.course_id = c.course_id
            JOIN school_schema.groups g ON s.group_id = g.group_id;
                        """;
    public static final String GET_COURSE_TABLE = "SELECT * FROM school_schema.courses ORDER BY course_id";
    public static final int MAX_STUDENTS_IN_GROUP = 30;
    public static final int MIN_COURSES_FOR_STUDENT = 1;
    public static final int MAX_COURSES_FOR_STUDENT = 3;

    public static final String PIPE = "|";
    public static final String SPACE = " ";
    public static final String SEMICOLON = ";";
    public static final String NEXT_LINE_SYMBOL = "\n";
    public static final String CLEAR_CONSOLE_REGEX = "\033[H\033[2J";
    public static final String STUDENT_LIST_NAME = "Student list";
    public static final String GROUP_LIST_NAME = "Group list";
    public static final String COURSE_LIST_NAME = "Course list";

    public static final int INDEX_COLUMN_WIDTH = 3;
    public static final int COURSE_DESCRIPTION_WORD_COUNT = 10;
    public static final int COURSE_DESCRIPTION_WORD_MIN_LENGHT = 3;
    public static final int COURSE_DESCRIPTION_WORD_MAX_LENGHT = 10;
    public static final char COURSE_DESCRIPTION_WORD_START_ASCII_CODE = 97;
    public static final int COURSE_DESCRIPTION_WORD_END_ASCII_CODE = 122;
    public static final String QUIT = "q";
    public static final String BACK = "b";

}
