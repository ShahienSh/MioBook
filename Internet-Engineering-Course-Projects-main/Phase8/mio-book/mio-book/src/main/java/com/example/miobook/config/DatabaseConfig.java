package com.example.miobook.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.util.FileCopyUtils;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

@Configuration
public class DatabaseConfig {

    @Value("${spring.datasource.password-file}")
    private Resource passwordFile;

    @Value("${spring.datasource.password}")
    private String password;

    @PostConstruct
    public void init() throws IOException {
        if (passwordFile != null && passwordFile.exists()) {
            try (Reader reader = new InputStreamReader(passwordFile.getInputStream(), StandardCharsets.UTF_8)) {
                String fileContent = FileCopyUtils.copyToString(reader).trim();
                System.setProperty("spring.datasource.password", fileContent);
            }
        }
    }
} 