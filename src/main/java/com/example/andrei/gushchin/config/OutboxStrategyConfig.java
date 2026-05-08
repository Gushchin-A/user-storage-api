package com.example.andrei.gushchin.config;

import com.example.andrei.gushchin.entity.outbox.OutboxTaskType;
import com.example.andrei.gushchin.service.outbox.OutboxStrategy;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OutboxStrategyConfig {

    @Bean
    public Map<OutboxTaskType, OutboxStrategy> outboxStrategies(List<OutboxStrategy> strategies) {
        return strategies.stream().collect(Collectors.toMap(OutboxStrategy::getStrategy, Function.identity()));
    }
}
