package ua.foxminded.zemlianyi.mykyta.school.console.app.choices;

@FunctionalInterface
interface ChoiceFunction<O> {
    O execute();
}