package ua.foxminded.zemlianyi.mykyta.school.console.app.fileoperators;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import ua.foxminded.zemlianyi.mykyta.formula1reports.filereader.FileReaderService;
@Component
public class FileReaderServiceImpl implements FileReaderService {
    private static Logger logger = LogManager.getLogger(FileReaderServiceImpl.class.getName());

    @Override
    public List<String> getFileContent(File file) {
        try {
            if (file.exists() && file.isFile()) {
                logger.info("Reading file from file system: {}", file.getAbsolutePath());
                return Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
            } else {
                logger.info("File not found in file system, trying to load from classpath: {}", file.getName());
                return loadFromClasspath(file.getName());
            }
        } catch (IOException e) {
            logger.error("Cannot read file - {}, in directory - {} \n error - {}", file.getName(),
                    file.getAbsolutePath(), e.getMessage());
            throw new IllegalArgumentException("Unable to read file: " + file.getAbsolutePath(), e);
        }
    }

    private List<String> loadFromClasspath(String fileName) throws IOException {
        ClassLoader classLoader = getClass().getClassLoader();
        try (InputStream inputStream = classLoader.getResourceAsStream(fileName)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("File not found in resources: " + fileName);
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.toList());
            }
        }
    }
}
