package com.example.prodsupport;

import com.example.prodsupport.ai.tools.ApplicationInfoAiTool;
import com.example.prodsupport.ai.tools.DependencyAiTool;
import com.example.prodsupport.ai.tools.DiagnosticToolRegistry;
import com.example.prodsupport.ai.tools.HealthAiTool;
import com.example.prodsupport.ai.tools.KnowledgeBaseAiTool;
import com.example.prodsupport.ai.tools.RecentErrorsAiTool;
import com.example.prodsupport.ai.tools.security.ToolAllowlist;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DiagnosticToolRegistrationTest {

    @Autowired
    private DiagnosticToolRegistry toolRegistry;

    @Test
    @DisplayName("Verify all 23 approved diagnostic tools are registered in tool registry")
    void shouldRegisterAllApprovedTools() {
        Set<String> registeredNames = toolRegistry.getRegisteredToolNames();

        assertThat(registeredNames)
                .containsExactlyInAnyOrder(
                        ToolAllowlist.TOOL_GET_APPLICATION_INFO,
                        ToolAllowlist.TOOL_CHECK_APPLICATION_HEALTH,
                        ToolAllowlist.TOOL_GET_RECENT_ERRORS,
                        ToolAllowlist.TOOL_CHECK_DEPENDENCIES,
                        ToolAllowlist.TOOL_SEARCH_KNOWLEDGE_BASE,
                        ToolAllowlist.TOOL_CHECK_KAFKA_CLUSTER,
                        ToolAllowlist.TOOL_CHECK_KAFKA_CONSUMER_GROUP,
                        ToolAllowlist.TOOL_CHECK_KAFKA_CONSUMER_LAG,
                        ToolAllowlist.TOOL_GET_KAFKA_TOPIC_INFO,
                        ToolAllowlist.TOOL_CHECK_DATABASE_HEALTH,
                        ToolAllowlist.TOOL_CHECK_DATABASE_CONNECTION_POOL,
                        ToolAllowlist.TOOL_CHECK_DATABASE_ACTIVITY,
                        ToolAllowlist.TOOL_SEARCH_APPLICATION_ERRORS,
                        ToolAllowlist.TOOL_GET_ERROR_PATTERN_SUMMARY,
                        ToolAllowlist.TOOL_GET_APPLICATION_LOG_TIMELINE,
                        ToolAllowlist.TOOL_SEARCH_APPLICATION_TRACES,
                        ToolAllowlist.TOOL_GET_TRACE_DETAILS,
                        ToolAllowlist.TOOL_ANALYZE_SLOW_SPANS,
                        ToolAllowlist.TOOL_GET_APPLICATION_METRICS,
                        ToolAllowlist.TOOL_GET_HTTP_METRICS,
                        ToolAllowlist.TOOL_GET_JVM_METRICS,
                        ToolAllowlist.TOOL_GET_RESOURCE_METRICS,
                        ToolAllowlist.TOOL_GET_ACTIVE_ALERTS
                );

        List<ToolCallback> callbacks = toolRegistry.getAllCallbacks();
        assertThat(callbacks).hasSize(23);
    }


    @Test
    @DisplayName("Verify each tool has a clear non-empty description and name")
    void shouldHaveClearDescriptions() {
        ToolCallback appInfo = toolRegistry.getCallback(ToolAllowlist.TOOL_GET_APPLICATION_INFO);
        assertThat(appInfo).isNotNull();
        assertThat(appInfo.getToolDefinition().name()).isEqualTo(ApplicationInfoAiTool.TOOL_NAME);
        assertThat(appInfo.getToolDefinition().description()).contains("metadata and registered configuration");

        ToolCallback health = toolRegistry.getCallback(ToolAllowlist.TOOL_CHECK_APPLICATION_HEALTH);
        assertThat(health).isNotNull();
        assertThat(health.getToolDefinition().name()).isEqualTo(HealthAiTool.TOOL_NAME);
        assertThat(health.getToolDefinition().description()).contains("current application health and actuator status");

        ToolCallback errors = toolRegistry.getCallback(ToolAllowlist.TOOL_GET_RECENT_ERRORS);
        assertThat(errors).isNotNull();
        assertThat(errors.getToolDefinition().name()).isEqualTo(RecentErrorsAiTool.TOOL_NAME);
        assertThat(errors.getToolDefinition().description()).contains("recent recorded error diagnostics");

        ToolCallback deps = toolRegistry.getCallback(ToolAllowlist.TOOL_CHECK_DEPENDENCIES);
        assertThat(deps).isNotNull();
        assertThat(deps.getToolDefinition().name()).isEqualTo(DependencyAiTool.TOOL_NAME);
        assertThat(deps.getToolDefinition().description()).contains("downstream dependency health");

        ToolCallback knowledge = toolRegistry.getCallback(ToolAllowlist.TOOL_SEARCH_KNOWLEDGE_BASE);
        assertThat(knowledge).isNotNull();
        assertThat(knowledge.getToolDefinition().name()).isEqualTo(KnowledgeBaseAiTool.TOOL_NAME);
        assertThat(knowledge.getToolDefinition().description()).contains("knowledge base");

        ToolCallback dbHealth = toolRegistry.getCallback(ToolAllowlist.TOOL_CHECK_DATABASE_HEALTH);
        assertThat(dbHealth).isNotNull();
        assertThat(dbHealth.getToolDefinition().description()).contains("database");

        ToolCallback dbPool = toolRegistry.getCallback(ToolAllowlist.TOOL_CHECK_DATABASE_CONNECTION_POOL);
        assertThat(dbPool).isNotNull();
        assertThat(dbPool.getToolDefinition().description()).contains("connection pool");

        ToolCallback dbActivity = toolRegistry.getCallback(ToolAllowlist.TOOL_CHECK_DATABASE_ACTIVITY);
        assertThat(dbActivity).isNotNull();
        assertThat(dbActivity.getToolDefinition().description()).contains("database activity");

        ToolCallback logErrors = toolRegistry.getCallback(ToolAllowlist.TOOL_SEARCH_APPLICATION_ERRORS);
        assertThat(logErrors).isNotNull();
        assertThat(logErrors.getToolDefinition().description()).contains("ERROR and WARN logs");

        ToolCallback logPatterns = toolRegistry.getCallback(ToolAllowlist.TOOL_GET_ERROR_PATTERN_SUMMARY);
        assertThat(logPatterns).isNotNull();
        assertThat(logPatterns.getToolDefinition().description()).contains("aggregated counts");

        ToolCallback logTimeline = toolRegistry.getCallback(ToolAllowlist.TOOL_GET_APPLICATION_LOG_TIMELINE);
        assertThat(logTimeline).isNotNull();
        assertThat(logTimeline.getToolDefinition().description()).contains("chronological timeline");

        ToolCallback searchTraces = toolRegistry.getCallback(ToolAllowlist.TOOL_SEARCH_APPLICATION_TRACES);
        assertThat(searchTraces).isNotNull();
        assertThat(searchTraces.getToolDefinition().description()).contains("distributed traces");

        ToolCallback traceDetails = toolRegistry.getCallback(ToolAllowlist.TOOL_GET_TRACE_DETAILS);
        assertThat(traceDetails).isNotNull();
        assertThat(traceDetails.getToolDefinition().description()).contains("sanitized spans");

        ToolCallback slowSpans = toolRegistry.getCallback(ToolAllowlist.TOOL_ANALYZE_SLOW_SPANS);
        assertThat(slowSpans).isNotNull();
        assertThat(slowSpans.getToolDefinition().description()).contains("slow spans");

        ToolCallback appMetrics = toolRegistry.getCallback(ToolAllowlist.TOOL_GET_APPLICATION_METRICS);
        assertThat(appMetrics).isNotNull();
        assertThat(appMetrics.getToolDefinition().description()).contains("Retrieve a safe summary of current and recent metrics");

        ToolCallback httpMetrics = toolRegistry.getCallback(ToolAllowlist.TOOL_GET_HTTP_METRICS);
        assertThat(httpMetrics).isNotNull();
        assertThat(httpMetrics.getToolDefinition().description()).contains("Retrieve HTTP traffic");

        ToolCallback jvmMetrics = toolRegistry.getCallback(ToolAllowlist.TOOL_GET_JVM_METRICS);
        assertThat(jvmMetrics).isNotNull();
        assertThat(jvmMetrics.getToolDefinition().description()).contains("Retrieve safe JVM memory");

        ToolCallback resMetrics = toolRegistry.getCallback(ToolAllowlist.TOOL_GET_RESOURCE_METRICS);
        assertThat(resMetrics).isNotNull();
        assertThat(resMetrics.getToolDefinition().description()).contains("Retrieve safe host and process CPU metrics");

        ToolCallback alerts = toolRegistry.getCallback(ToolAllowlist.TOOL_GET_ACTIVE_ALERTS);
        assertThat(alerts).isNotNull();
        assertThat(alerts.getToolDefinition().description()).contains("Retrieve active Prometheus alerts");
    }

    @Test
    @DisplayName("Verify ToolAllowlist strictly allows approved tools only")
    void shouldValidateToolAllowlist() {
        assertThat(ToolAllowlist.isAllowed("get_application_info")).isTrue();
        assertThat(ToolAllowlist.isAllowed("check_application_health")).isTrue();
        assertThat(ToolAllowlist.isAllowed("get_recent_errors")).isTrue();
        assertThat(ToolAllowlist.isAllowed("check_dependencies")).isTrue();
        assertThat(ToolAllowlist.isAllowed("search_knowledge_base")).isTrue();
        assertThat(ToolAllowlist.isAllowed("check_kafka_cluster")).isTrue();
        assertThat(ToolAllowlist.isAllowed("check_kafka_consumer_group")).isTrue();
        assertThat(ToolAllowlist.isAllowed("check_kafka_consumer_lag")).isTrue();
        assertThat(ToolAllowlist.isAllowed("get_kafka_topic_info")).isTrue();
        assertThat(ToolAllowlist.isAllowed("check_database_health")).isTrue();
        assertThat(ToolAllowlist.isAllowed("check_database_connection_pool")).isTrue();
        assertThat(ToolAllowlist.isAllowed("check_database_activity")).isTrue();
        assertThat(ToolAllowlist.isAllowed("search_application_errors")).isTrue();
        assertThat(ToolAllowlist.isAllowed("get_error_pattern_summary")).isTrue();
        assertThat(ToolAllowlist.isAllowed("get_application_log_timeline")).isTrue();
        assertThat(ToolAllowlist.isAllowed("search_application_traces")).isTrue();
        assertThat(ToolAllowlist.isAllowed("get_trace_details")).isTrue();
        assertThat(ToolAllowlist.isAllowed("analyze_slow_spans")).isTrue();
        assertThat(ToolAllowlist.isAllowed("get_application_metrics")).isTrue();
        assertThat(ToolAllowlist.isAllowed("get_http_metrics")).isTrue();
        assertThat(ToolAllowlist.isAllowed("get_jvm_metrics")).isTrue();
        assertThat(ToolAllowlist.isAllowed("get_resource_metrics")).isTrue();
        assertThat(ToolAllowlist.isAllowed("get_active_alerts")).isTrue();

        // Non-approved tools rejected
        assertThat(ToolAllowlist.isAllowed("execute_promql_query")).isFalse();
        assertThat(ToolAllowlist.isAllowed("silence_alert")).isFalse();
        assertThat(ToolAllowlist.isAllowed("execute_jaeger_query")).isFalse();
        assertThat(ToolAllowlist.isAllowed("search_any_service")).isFalse();
        assertThat(ToolAllowlist.isAllowed("access_tracing_storage")).isFalse();
        assertThat(ToolAllowlist.isAllowed("modify_trace_data")).isFalse();
        assertThat(ToolAllowlist.isAllowed("restart_application")).isFalse();
        assertThat(ToolAllowlist.isAllowed("execute_bash_command")).isFalse();
        assertThat(ToolAllowlist.isAllowed("execute_sql")).isFalse();
        assertThat(ToolAllowlist.isAllowed("run_sql")).isFalse();
        assertThat(ToolAllowlist.isAllowed("query_database")).isFalse();
        assertThat(ToolAllowlist.isAllowed("unknown_tool")).isFalse();
    }
}
