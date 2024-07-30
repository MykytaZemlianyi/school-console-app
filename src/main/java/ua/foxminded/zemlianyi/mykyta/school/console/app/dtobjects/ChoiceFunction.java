package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.List;

@FunctionalInterface
interface ChoiceFunction<I> {
    List<String> execute(I input);
}