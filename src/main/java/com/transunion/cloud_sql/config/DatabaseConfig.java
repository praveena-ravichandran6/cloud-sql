package com.transunion.cloud_sql.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class DatabaseConfig {

    @Value("${spring.datasource.url:}")
    private String datasourceUrl;

    @Value("${spring.datasource.username:}")
    private String datasourceUsername;

    @Value("${spring.jpa.database-platform:}")
    private String databasePlatform;

    @Value("${spring.jpa.hibernate.ddl-auto:validate}")
    private String hibernateDdlAuto;

    @Value("${database.type:mysql}")
    private String databaseType;

    @Bean
    public DatabaseInfo databaseInfo() {
        log.info("Initializing database configuration");
        log.info("Database Type: {}", databaseType);
        log.info("Database Platform: {}", databasePlatform);
        log.info("Datasource URL: {}", maskUrl(datasourceUrl));
        log.info("Hibernate DDL Auto: {}", hibernateDdlAuto);

        return new DatabaseInfo(databaseType, databasePlatform, datasourceUrl);
    }

    private String maskUrl(String url) {
        if (url == null || url.isEmpty()) {
            return "NOT_SET";
        }
        return url.replaceAll("(?<=:).*(?=@)", "***");
    }

    public static class DatabaseInfo {
        private final String type;
        private final String platform;
        private final String url;

        public DatabaseInfo(String type, String platform, String url) {
            this.type = type;
            this.platform = platform;
            this.url = url;
        }

        public String getType() {
            return type;
        }

        public String getPlatform() {
            return platform;
        }

        public String getUrl() {
            return url;
        }

        public boolean isMySQL() {
            return "mysql".equalsIgnoreCase(type);
        }

        public boolean isPostgreSQL() {
            return "postgresql".equalsIgnoreCase(type);
        }
    }
}
