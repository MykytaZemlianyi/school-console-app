package ua.foxminded.zemlianyi.mykyta.school.console.app.choices;

interface ChoiceOptionBase<I, O> {
    String getName();

    O getResponse(I input);
}
