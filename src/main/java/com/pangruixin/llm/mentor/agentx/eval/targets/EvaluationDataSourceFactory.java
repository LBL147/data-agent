package com.pangruixin.llm.mentor.agentx.eval.targets;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Creates a small, read-only pool for one evaluation target.
 *
 * <p>This class is intentionally not a Spring component: the production
 * {@code DataSource} must keep serving authentication, sessions, Skills and
 * trace persistence.</p>
 */
public final class EvaluationDataSourceFactory {

    private EvaluationDataSourceFactory() {
    }

    public static HikariDataSource open(EvaluationTarget target) {
        return open(target, true);
    }

    static HikariDataSource open(EvaluationTarget target, boolean validateOnOpen) {
        HikariConfig config = new HikariConfig();
        config.setPoolName("eval-" + target.targetId().replace('/', '-'));
        config.setJdbcUrl(target.jdbcUrl());
        config.setUsername(target.username());
        config.setPassword(readPassword(target));
        config.setReadOnly(true);
        config.setAutoCommit(true);
        config.setMaximumPoolSize(2);
        config.setMinimumIdle(0);
        config.setConnectionTimeout(5_000);
        config.setValidationTimeout(3_000);
        config.setInitializationFailTimeout(validateOnOpen ? 1_000 : -1);
        config.setRegisterMbeans(false);
        return new HikariDataSource(config);
    }

    private static String readPassword(EvaluationTarget target) {
        try {
            String password = Files.readString(Path.of(target.passwordFile()), StandardCharsets.UTF_8).trim();
            if (password.isEmpty()) {
                throw new IllegalStateException("只读密码文件为空：" + target.targetId());
            }
            return password;
        } catch (IOException ex) {
            throw new IllegalStateException("无法读取只读密码文件：" + target.targetId(), ex);
        }
    }
}
