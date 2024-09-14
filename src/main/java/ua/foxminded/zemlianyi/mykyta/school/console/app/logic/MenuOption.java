package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.List;
import java.util.function.Supplier;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class MenuOption {
    private String name;
    private Supplier<List<String>> function;

    public MenuOption(String name, Supplier<List<String>> function) {
        this.name = name;
        this.function = function;
    }

    public String getName() {
        return name;
    }

    public Supplier<List<String>> getFunction() {
        return function;
    }

    public List<String> execute() {
        return function.get();
    }
}
