package com.example.prodsupport.ai.tools;

import com.example.prodsupport.ai.tools.model.*;
import com.example.prodsupport.ai.tools.security.ToolAllowlist;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.execution.ToolCallResultConverter;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

@Component
public class DiagnosticToolRegistry {

    private static final Logger log = LoggerFactory.getLogger(DiagnosticToolRegistry.class);

    private final ApplicationInfoAiTool applicationInfoAiTool;
    private final HealthAiTool healthAiTool;
    private final RecentErrorsAiTool recentErrorsAiTool;
    private final DependencyAiTool dependencyAiTool;
    private final KnowledgeBaseAiTool knowledgeBaseAiTool;
    private final KafkaClusterAiTool kafkaClusterAiTool;
    private final KafkaConsumerGroupAiTool kafkaConsumerGroupAiTool;
    private final KafkaConsumerLagAiTool kafkaConsumerLagAiTool;
    private final KafkaTopicAiTool kafkaTopicAiTool;
    private final DatabaseHealthAiTool databaseHealthAiTool;
    private final DatabaseConnectionPoolAiTool databaseConnectionPoolAiTool;
    private final DatabaseActivityAiTool databaseActivityAiTool;
    private final SearchApplicationErrorsAiTool searchApplicationErrorsAiTool;
    private final GetErrorPatternSummaryAiTool getErrorPatternSummaryAiTool;
    private final GetApplicationLogTimelineAiTool getApplicationLogTimelineAiTool;
    private final SearchApplicationTracesAiTool searchApplicationTracesAiTool;
    private final GetTraceDetailsAiTool getTraceDetailsAiTool;
    private final AnalyzeSlowSpansAiTool analyzeSlowSpansAiTool;
    private final GetApplicationMetricsAiTool getApplicationMetricsAiTool;
    private final GetHttpMetricsAiTool getHttpMetricsAiTool;
    private final GetJvmMetricsAiTool getJvmMetricsAiTool;
    private final GetResourceMetricsAiTool getResourceMetricsAiTool;
    private final GetActiveAlertsAiTool getActiveAlertsAiTool;
    private final ObjectMapper objectMapper;

    private final Map<String, ToolCallback> callbacks = new LinkedHashMap<>();

    public DiagnosticToolRegistry(ApplicationInfoAiTool applicationInfoAiTool,
                                  HealthAiTool healthAiTool,
                                  RecentErrorsAiTool recentErrorsAiTool,
                                  DependencyAiTool dependencyAiTool,
                                  KnowledgeBaseAiTool knowledgeBaseAiTool,
                                  KafkaClusterAiTool kafkaClusterAiTool,
                                  KafkaConsumerGroupAiTool kafkaConsumerGroupAiTool,
                                  KafkaConsumerLagAiTool kafkaConsumerLagAiTool,
                                  KafkaTopicAiTool kafkaTopicAiTool,
                                  DatabaseHealthAiTool databaseHealthAiTool,
                                  DatabaseConnectionPoolAiTool databaseConnectionPoolAiTool,
                                  DatabaseActivityAiTool databaseActivityAiTool,
                                  SearchApplicationErrorsAiTool searchApplicationErrorsAiTool,
                                  GetErrorPatternSummaryAiTool getErrorPatternSummaryAiTool,
                                  GetApplicationLogTimelineAiTool getApplicationLogTimelineAiTool,
                                  SearchApplicationTracesAiTool searchApplicationTracesAiTool,
                                  GetTraceDetailsAiTool getTraceDetailsAiTool,
                                  AnalyzeSlowSpansAiTool analyzeSlowSpansAiTool,
                                  GetApplicationMetricsAiTool getApplicationMetricsAiTool,
                                  GetHttpMetricsAiTool getHttpMetricsAiTool,
                                  GetJvmMetricsAiTool getJvmMetricsAiTool,
                                  GetResourceMetricsAiTool getResourceMetricsAiTool,
                                  GetActiveAlertsAiTool getActiveAlertsAiTool,
                                  ObjectMapper objectMapper) {
        this.applicationInfoAiTool = applicationInfoAiTool;
        this.healthAiTool = healthAiTool;
        this.recentErrorsAiTool = recentErrorsAiTool;
        this.dependencyAiTool = dependencyAiTool;
        this.knowledgeBaseAiTool = knowledgeBaseAiTool;
        this.kafkaClusterAiTool = kafkaClusterAiTool;
        this.kafkaConsumerGroupAiTool = kafkaConsumerGroupAiTool;
        this.kafkaConsumerLagAiTool = kafkaConsumerLagAiTool;
        this.kafkaTopicAiTool = kafkaTopicAiTool;
        this.databaseHealthAiTool = databaseHealthAiTool;
        this.databaseConnectionPoolAiTool = databaseConnectionPoolAiTool;
        this.databaseActivityAiTool = databaseActivityAiTool;
        this.searchApplicationErrorsAiTool = searchApplicationErrorsAiTool;
        this.getErrorPatternSummaryAiTool = getErrorPatternSummaryAiTool;
        this.getApplicationLogTimelineAiTool = getApplicationLogTimelineAiTool;
        this.searchApplicationTracesAiTool = searchApplicationTracesAiTool;
        this.getTraceDetailsAiTool = getTraceDetailsAiTool;
        this.analyzeSlowSpansAiTool = analyzeSlowSpansAiTool;
        this.getApplicationMetricsAiTool = getApplicationMetricsAiTool;
        this.getHttpMetricsAiTool = getHttpMetricsAiTool;
        this.getJvmMetricsAiTool = getJvmMetricsAiTool;
        this.getResourceMetricsAiTool = getResourceMetricsAiTool;
        this.getActiveAlertsAiTool = getActiveAlertsAiTool;
        this.objectMapper = objectMapper;

        initCallbacks();
    }



    private void initCallbacks() {
        log.info("Registering safe read-only AI diagnostic tools with Spring AI...");

        ToolCallResultConverter resultConverter = (result, returnType) -> {
            if (result == null) {
                return "null";
            }
            if (result instanceof String str) {
                return str;
            }
            try {
                return objectMapper.writeValueAsString(result);
            } catch (Exception ex) {
                throw new IllegalStateException("Failed to serialize AI tool result to JSON", ex);
            }
        };

        registerTool(ApplicationInfoAiTool.TOOL_NAME, ApplicationInfoAiTool.TOOL_DESCRIPTION, ApplicationInfoRequest.class, applicationInfoAiTool, resultConverter);
        registerTool(HealthAiTool.TOOL_NAME, HealthAiTool.TOOL_DESCRIPTION, ApplicationHealthRequest.class, healthAiTool, resultConverter);
        registerTool(RecentErrorsAiTool.TOOL_NAME, RecentErrorsAiTool.TOOL_DESCRIPTION, RecentErrorsRequest.class, recentErrorsAiTool, resultConverter);
        registerTool(DependencyAiTool.TOOL_NAME, DependencyAiTool.TOOL_DESCRIPTION, DependenciesRequest.class, dependencyAiTool, resultConverter);
        registerTool(KnowledgeBaseAiTool.TOOL_NAME, KnowledgeBaseAiTool.TOOL_DESCRIPTION, KnowledgeSearchToolRequest.class, knowledgeBaseAiTool, resultConverter);
        registerTool(KafkaClusterAiTool.TOOL_NAME, KafkaClusterAiTool.TOOL_DESCRIPTION, KafkaClusterRequest.class, kafkaClusterAiTool, resultConverter);
        registerTool(KafkaConsumerGroupAiTool.TOOL_NAME, KafkaConsumerGroupAiTool.TOOL_DESCRIPTION, KafkaConsumerGroupRequest.class, kafkaConsumerGroupAiTool, resultConverter);
        registerTool(KafkaConsumerLagAiTool.TOOL_NAME, KafkaConsumerLagAiTool.TOOL_DESCRIPTION, KafkaConsumerLagRequest.class, kafkaConsumerLagAiTool, resultConverter);
        registerTool(KafkaTopicAiTool.TOOL_NAME, KafkaTopicAiTool.TOOL_DESCRIPTION, KafkaTopicRequest.class, kafkaTopicAiTool, resultConverter);
        registerTool(DatabaseHealthAiTool.TOOL_NAME, DatabaseHealthAiTool.TOOL_DESCRIPTION, DatabaseDiagnosticToolRequest.class, databaseHealthAiTool, resultConverter);
        registerTool(DatabaseConnectionPoolAiTool.TOOL_NAME, DatabaseConnectionPoolAiTool.TOOL_DESCRIPTION, DatabaseDiagnosticToolRequest.class, databaseConnectionPoolAiTool, resultConverter);
        registerTool(DatabaseActivityAiTool.TOOL_NAME, DatabaseActivityAiTool.TOOL_DESCRIPTION, DatabaseDiagnosticToolRequest.class, databaseActivityAiTool, resultConverter);
        registerTool(SearchApplicationErrorsAiTool.TOOL_NAME, SearchApplicationErrorsAiTool.TOOL_DESCRIPTION, SearchApplicationErrorsRequest.class, searchApplicationErrorsAiTool, resultConverter);
        registerTool(GetErrorPatternSummaryAiTool.TOOL_NAME, GetErrorPatternSummaryAiTool.TOOL_DESCRIPTION, ErrorPatternSummaryRequest.class, getErrorPatternSummaryAiTool, resultConverter);
        registerTool(GetApplicationLogTimelineAiTool.TOOL_NAME, GetApplicationLogTimelineAiTool.TOOL_DESCRIPTION, ApplicationLogTimelineRequest.class, getApplicationLogTimelineAiTool, resultConverter);
        registerTool(SearchApplicationTracesAiTool.TOOL_NAME, SearchApplicationTracesAiTool.TOOL_DESCRIPTION, SearchApplicationTracesRequest.class, searchApplicationTracesAiTool, resultConverter);
        registerTool(GetTraceDetailsAiTool.TOOL_NAME, GetTraceDetailsAiTool.TOOL_DESCRIPTION, GetTraceDetailsRequest.class, getTraceDetailsAiTool, resultConverter);
        registerTool(AnalyzeSlowSpansAiTool.TOOL_NAME, AnalyzeSlowSpansAiTool.TOOL_DESCRIPTION, AnalyzeSlowSpansRequest.class, analyzeSlowSpansAiTool, resultConverter);
        registerTool(GetApplicationMetricsAiTool.TOOL_NAME, GetApplicationMetricsAiTool.TOOL_DESCRIPTION, GetApplicationMetricsRequest.class, getApplicationMetricsAiTool, resultConverter);
        registerTool(GetHttpMetricsAiTool.TOOL_NAME, GetHttpMetricsAiTool.TOOL_DESCRIPTION, GetHttpMetricsRequest.class, getHttpMetricsAiTool, resultConverter);
        registerTool(GetJvmMetricsAiTool.TOOL_NAME, GetJvmMetricsAiTool.TOOL_DESCRIPTION, GetJvmMetricsRequest.class, getJvmMetricsAiTool, resultConverter);
        registerTool(GetResourceMetricsAiTool.TOOL_NAME, GetResourceMetricsAiTool.TOOL_DESCRIPTION, GetResourceMetricsRequest.class, getResourceMetricsAiTool, resultConverter);
        registerTool(GetActiveAlertsAiTool.TOOL_NAME, GetActiveAlertsAiTool.TOOL_DESCRIPTION, GetActiveAlertsRequest.class, getActiveAlertsAiTool, resultConverter);

        log.info("Successfully registered {} diagnostic tools: {}", callbacks.size(), callbacks.keySet());
    }

    private <I, O> void registerTool(String name,
                                     String description,
                                     Class<I> inputType,
                                     Function<I, O> toolFunction,
                                     ToolCallResultConverter resultConverter) {
        ToolCallback callback = FunctionToolCallback.builder(name, toolFunction)
                .description(description)
                .inputType(inputType)
                .toolCallResultConverter(resultConverter)
                .build();
        callbacks.put(name, callback);
    }

    public List<ToolCallback> getAllCallbacks() {
        return Collections.unmodifiableList(new ArrayList<>(callbacks.values()));
    }

    public ToolCallback getCallback(String toolName) {
        return callbacks.get(toolName);
    }

    public Set<String> getRegisteredToolNames() {
        return Collections.unmodifiableSet(callbacks.keySet());
    }

    public boolean isRegistered(String toolName) {
        return callbacks.containsKey(toolName);
    }
}
