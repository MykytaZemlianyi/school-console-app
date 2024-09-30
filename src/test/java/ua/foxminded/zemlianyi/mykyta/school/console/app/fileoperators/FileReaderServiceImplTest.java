package ua.foxminded.zemlianyi.mykyta.school.console.app.fileoperators;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = { FileReaderServiceImpl.class })
class FileReaderServiceImplTest {

    @Autowired
    FileReaderServiceImpl fileReader;

    File mockFile = mock(File.class);

    File validFile = new File("src\\test\\resources\\coursesNameTest.txt");

    @Test
    void getFileContent_shouldReadFileFromFileSystem_whenFileObjectIsCorrect() {
        List<String> expectedFileContent = new ArrayList<>();
        expectedFileContent.add("Mathematics");
        expectedFileContent.add("Biology");
        expectedFileContent.add("Chemistry");

        List<String> actualFileContent = fileReader.getFileContent(validFile);

        assertArrayEquals(expectedFileContent.toArray(), actualFileContent.toArray());
    }

    @Test
    void getFileContent_shouldLoadFileFromClassPath_whenFileNotExistInFileSystem() {
        List<String> expectedFileContent = new ArrayList<>();
        expectedFileContent.add("Mathematics");
        expectedFileContent.add("Biology");
        expectedFileContent.add("Chemistry");

        when(mockFile.exists()).thenReturn(false);
        when(mockFile.getName()).thenReturn(validFile.getName());

        List<String> actualFileContent = fileReader.getFileContent(mockFile);

        assertArrayEquals(expectedFileContent.toArray(), actualFileContent.toArray());
    }

    @Test
    void getFileContent_shouldThrowIllegalArgumentException_whenFileObjectIsInvalid() {
        File directory = new File("src\\test\\resources\\");

        when(mockFile.exists()).thenReturn(true);
        when(mockFile.isFile()).thenReturn(true);
        when(mockFile.getAbsolutePath()).thenReturn(directory.getAbsolutePath());
        when(mockFile.toPath()).thenReturn(directory.toPath());

        assertThrows(IllegalArgumentException.class, () -> {
            fileReader.getFileContent(mockFile);
        });
    }

    @Test
    void getFileContent_shouldThrowIllegalArgumentException_whenUnableToLoadFromClassPath() {
        File invalidFile = new File("src\\test\\resources\\invalidFile.txt");

        assertThrows(IllegalArgumentException.class, () -> {
            fileReader.getFileContent(invalidFile);
        });
    }

}
