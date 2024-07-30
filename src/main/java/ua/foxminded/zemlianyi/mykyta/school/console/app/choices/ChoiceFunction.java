package ua.foxminded.zemlianyi.mykyta.school.console.app.choices;

@FunctionalInterface
interface ChoiceFunction<I, O> {
    O execute(I input);
}