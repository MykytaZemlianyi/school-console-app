package ua.foxminded.zemlianyi.mykyta.school.console.app.config;

import javax.sql.DataSource;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSourceConfig {

    @Bean
    public
    DataSource getDataSource() {
        DataSourceBuilder<?> dataSourceBuilder = DataSourceBuilder.create();
        dataSourceBuilder.driverClassName("org.postgresql.ds.PGSimpleDataSource");
        dataSourceBuilder.url(System.getenv("PG_DB_URL"));
        dataSourceBuilder.username(System.getenv("PG_DB_USERNAME"));
        dataSourceBuilder.password(System.getenv("PG_DB_PASSWORD"));
        return dataSourceBuilder.build();
    }
}
