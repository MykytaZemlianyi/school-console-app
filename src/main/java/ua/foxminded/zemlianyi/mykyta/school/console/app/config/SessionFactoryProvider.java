package ua.foxminded.zemlianyi.mykyta.school.console.app.config;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class SessionFactoryProvider {
    private SessionFactoryProvider() {
        throw new IllegalStateException("Utility class");
    }

    public static SessionFactory provideSessionFactory() {
        Configuration config = new Configuration();
        config.configure();
        return config.buildSessionFactory();
    }
}
