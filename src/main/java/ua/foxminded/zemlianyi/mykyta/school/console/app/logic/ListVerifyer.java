package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Verifiable;

public class ListVerifyer {
    private static Logger logger = LogManager.getLogger(ListVerifyer.class.getName());

    private ListVerifyer() {
        throw new IllegalArgumentException("Utility class");
    }

    public static void verifyList(List<?> list, String listName) {
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException(listName + " list is null or empty");
        }
        logger.info("{} verified successfully", listName);
    }

    public static <T extends Verifiable> List<T> filterObjectsInList(List<T> list) {
        List<T> filteredList = list.stream().filter(Objects::nonNull).filter(Verifiable::verify).toList();
        logger.info("During filtering, {} unverified objects were detected and removed",
                list.size() - filteredList.size());
        return filteredList;
    }
}
