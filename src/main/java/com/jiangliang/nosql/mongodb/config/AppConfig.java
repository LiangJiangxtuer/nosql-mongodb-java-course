package com.jiangliang.nosql.mongodb.config;

import java.util.Objects;

/**
 * 项目运行配置。
 *
 * <p>课堂上优先从默认值开始：本机 MongoDB、student_demo 数据库。
 * 需要切换环境时，可以使用 JVM 参数或环境变量覆盖。</p>
 */
public record AppConfig(
    String connectionString,
    String databaseName,
    String applicationName,
    int minPoolSize,
    int maxPoolSize,
    int connectTimeoutSeconds,
    int socketTimeoutSeconds,
    int serverSelectionTimeoutSeconds
) {
    public static final String DEFAULT_CONNECTION_STRING = "mongodb://localhost:27017";
    public static final String DEFAULT_DATABASE = "student_demo";

    public AppConfig {
        Objects.requireNonNull(connectionString, "connectionString");
        Objects.requireNonNull(databaseName, "databaseName");
        Objects.requireNonNull(applicationName, "applicationName");
        if (minPoolSize < 0 || maxPoolSize <= 0 || minPoolSize > maxPoolSize) {
            throw new IllegalArgumentException("连接池大小配置不合法");
        }
        if (connectTimeoutSeconds <= 0 || socketTimeoutSeconds <= 0 || serverSelectionTimeoutSeconds <= 0) {
            throw new IllegalArgumentException("超时时间必须大于0秒");
        }
    }

    public static AppConfig defaults() {
        return new AppConfig(DEFAULT_CONNECTION_STRING, DEFAULT_DATABASE, "StudentDemoApp", 1, 30, 3, 5, 2);
    }

    public static AppConfig forDatabase(String databaseName) {
        AppConfig defaults = defaults();
        return new AppConfig(
            defaults.connectionString(),
            databaseName,
            defaults.applicationName(),
            defaults.minPoolSize(),
            defaults.maxPoolSize(),
            defaults.connectTimeoutSeconds(),
            defaults.socketTimeoutSeconds(),
            defaults.serverSelectionTimeoutSeconds()
        );
    }

    public static AppConfig fromEnvironment() {
        AppConfig defaults = defaults();
        return new AppConfig(
            value("mongo.uri", "MONGODB_URI", defaults.connectionString()),
            value("mongo.database", "MONGODB_DATABASE", defaults.databaseName()),
            value("mongo.applicationName", "MONGODB_APP_NAME", defaults.applicationName()),
            intValue("mongo.minPoolSize", "MONGODB_MIN_POOL_SIZE", defaults.minPoolSize()),
            intValue("mongo.maxPoolSize", "MONGODB_MAX_POOL_SIZE", defaults.maxPoolSize()),
            intValue("mongo.connectTimeoutSeconds", "MONGODB_CONNECT_TIMEOUT_SECONDS", defaults.connectTimeoutSeconds()),
            intValue("mongo.socketTimeoutSeconds", "MONGODB_SOCKET_TIMEOUT_SECONDS", defaults.socketTimeoutSeconds()),
            intValue("mongo.serverSelectionTimeoutSeconds", "MONGODB_SERVER_SELECTION_TIMEOUT_SECONDS",
                defaults.serverSelectionTimeoutSeconds())
        );
    }

    private static String value(String propertyName, String envName, String defaultValue) {
        String property = System.getProperty(propertyName);
        if (property != null && !property.isBlank()) {
            return property.trim();
        }
        String env = System.getenv(envName);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return defaultValue;
    }

    private static int intValue(String propertyName, String envName, int defaultValue) {
        return Integer.parseInt(value(propertyName, envName, Integer.toString(defaultValue)));
    }
}
