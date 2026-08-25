package org.example.it213_session10_bai2.config;


import io.langfuse.client.LangfuseClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(LangfuseProperties.class)
public class LangfuseConfig {

    private static final Logger log = LoggerFactory.getLogger(LangfuseConfig.class);

    @Bean
    public LangfuseClient langfuseClient(LangfuseProperties properties) {
        log.info("Khởi tạo LangfuseClient kết nối tới host: {}", properties.getHost());

        return new LangfuseClient(
                properties.getPublicKey(),
                properties.getSecretKey(),
                properties.getHost()
        );
    }
}
