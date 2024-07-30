package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.List;

public class Screen {
    private List<String> response;
    private String userInput;
    private List<String> startScreen;

    public List<String> getResponse() {
        return response;
    }

    public void setResponse(List<String> response) {
        this.response = response;
    }

    public String getUserInput() {
        return userInput;
    }

    public void setUserInput(String userInput) {
        this.userInput = userInput;
    }

    public List<String> getStartScreen() {
        return startScreen;
    }

    public void setStartScreen(List<String> startScreen) {
        this.startScreen = startScreen;
    }

}
