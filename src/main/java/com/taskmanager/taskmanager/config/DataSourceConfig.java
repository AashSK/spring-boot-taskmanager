package com.taskmanager.taskmanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class DataSourceConfig {

    public class DataSourceInfo {

        private final String description;

        public DataSourceInfo(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    @Bean
    @Profile("dev")
    public DataSourceInfo devDataSource() {
        return new DataSourceInfo("H2 in memory database");
    }

    @Bean
    @Profile("dev")
    public DataSourceInfo prodDataSource() {
        return new DataSourceInfo("postgres database");
    }
}
