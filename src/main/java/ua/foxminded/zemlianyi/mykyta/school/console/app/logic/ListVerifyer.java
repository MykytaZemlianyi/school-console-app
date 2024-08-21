package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.DataGeneratorImpl;

public class ListVerifyer {
    private static Logger logger = LogManager.getLogger(DataGeneratorImpl.class.getName());
    private ListVerifyer() {
        throw new IllegalArgumentException("Utility class");
    }

    public static void verifyList(List<?> list, String listName) {
        if (list == null || list.isEmpty()) {
            logger.error("{} is null or empty", listName);
            throw new IllegalArgumentException(listName + "list is null or empty");
        }
    }
}
