package ua.foxminded.zemlianyi.mykyta.school.console.app.choices;

import java.util.ArrayList;
import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

public class ChoiceListCreator {

    public List<ChoiceOptionBase<?, ?>> createChoiceList(DbManager dbManager) {
        List<ChoiceOptionBase<?, ?>> choiceList = new ArrayList<>();

        ChoiceOptionBase<String, List<Student>> choice1 = new GenericChoiceOption<>(
                "Find all groups with less or equal students’ number", dbManager::findStudentsByCourseName);
        choiceList.add(choice1);

        ChoiceOptionBase<String, List<Student>> choice2 = new GenericChoiceOption<>(
                "Find all students related to the course with the given name", dbManager::findStudentsByCourseName);
        choiceList.add(choice2);

        ChoiceOptionBase<Student, Void> choice3 = new GenericChoiceOption<>("Add a new student", student -> {
            dbManager.addNewStudent(student);
            return null;
        });
        choiceList.add(choice3);

        ChoiceOptionBase<Integer, Void> choice4 = new GenericChoiceOption<>("Delete a student by the STUDENT_ID",
                studentId -> {
                    dbManager.deleteStudent(studentId);
                    return null;
                });
        choiceList.add(choice4);

        ChoiceOptionBase<Student, Void> choice5 = new GenericChoiceOption<>("Add a student to the course (from a list)",
                student -> {
                    dbManager.assignStudentToCourses(student);
                    return null;
                });
        choiceList.add(choice5);

        ChoiceOptionBase<Student, Void> choice6 = new GenericChoiceOption<>(
                "Remove the student from one of their courses", student -> {
                    dbManager.removeStudentFromCourse(student);
                    return null;
                });
        choiceList.add(choice6);

        return choiceList;
    }
}
