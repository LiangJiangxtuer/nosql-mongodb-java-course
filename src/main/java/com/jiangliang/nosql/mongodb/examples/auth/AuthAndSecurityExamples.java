package com.jiangliang.nosql.mongodb.examples.auth;

import com.jiangliang.nosql.mongodb.config.MongoSettingsExamples;
import com.mongodb.MongoClientSettings;

/**
 * 认证与 TLS 示例：只构造配置，不默认连接，避免课堂本机无账号/TLS时报错。
 */
public class AuthAndSecurityExamples {

    public static void main(String[] args) {
        MongoClientSettings credentialSettings = MongoSettingsExamples.credentialSettings(
            "mongodb://localhost:27017/student_demo",
            "student_user",
            "student_pwd",
            "admin"
        );
        MongoClientSettings tlsSettings = MongoSettingsExamples.tlsSettings(
            "mongodb://localhost:27017/student_demo"
        );

        System.out.println("认证配置已构造：" + credentialSettings.getCredential());
        System.out.println("TLS 是否启用：" + tlsSettings.getSslSettings().isEnabled());
    }
}
