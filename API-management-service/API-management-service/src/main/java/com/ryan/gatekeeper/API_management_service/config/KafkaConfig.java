package com.ryan.gatekeeper.API_management_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    private final String topic;

    public KafkaConfig(
            @Value("${gateway.kafka.configuration-topic:gatekeeper.route-configuration}") String topic) {
        this.topic = topic;
    }

    @Bean
    public NewTopic gatewayConfigurationTopic() {
        return TopicBuilder.name(topic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}