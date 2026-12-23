package br.com.foodsystem.shared;

import graphql.analysis.MaxQueryComplexityInstrumentation;
import graphql.analysis.MaxQueryDepthInstrumentation;
import graphql.execution.instrumentation.Instrumentation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GraphqlConfiguration {
    @Bean Instrumentation queryDepthLimit() { return new MaxQueryDepthInstrumentation(12); }
    @Bean Instrumentation queryComplexityLimit() { return new MaxQueryComplexityInstrumentation(400); }
}
