package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;

public class Group {
    private int id;
    private String name;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null)
            this.name = name;
    }

    public boolean verify() {
        return this.name.matches(Constants.GROUP_NAME_REGEX);
    }
}
