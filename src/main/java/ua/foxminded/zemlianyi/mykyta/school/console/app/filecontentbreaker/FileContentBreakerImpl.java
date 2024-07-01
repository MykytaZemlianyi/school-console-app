package ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FileContentBreakerImpl implements FileContentBreaker {
    private static Logger logger = LogManager.getLogger(FileContentBreakerImpl.class);

    @Override
    public List<String> breakQueryFile(List<String> queryFileContent) {
        if (queryFileContent == null) {
            logger.error("query file content is null");
            throw new IllegalArgumentException("query file content is null");
        }

        List<String> queryList = new ArrayList<>();
        StringBuilder queryBuilder = new StringBuilder();

        for (String line : queryFileContent) {
            queryBuilder.append(line).append("\n");

            if (line.trim().endsWith(";")) {
                queryList.add(queryBuilder.toString().trim());
                queryBuilder.setLength(0);
            }
        }

        if (queryBuilder.length() > 0) {
            queryList.add(queryBuilder.toString().trim());
        }

        return queryList;
    }

}
