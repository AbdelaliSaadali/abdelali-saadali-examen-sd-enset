package ma.enset.ebank.chatbot.agents;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.metadata.ToolMetadata;

/** Decorator that logs every MCP tool call made by the agent (makes the ReAct loop visible). */
@Slf4j
public class LoggingToolCallback implements ToolCallback {
    private final ToolCallback delegate;

    public LoggingToolCallback(ToolCallback delegate) {
        this.delegate = delegate;
    }

    @Override
    public ToolDefinition getToolDefinition() {
        return delegate.getToolDefinition();
    }

    @Override
    public ToolMetadata getToolMetadata() {
        return delegate.getToolMetadata();
    }

    @Override
    public String call(String toolInput) {
        return call(toolInput, null);
    }

    @Override
    public String call(String toolInput, ToolContext toolContext) {
        log.info("[MCP tool call] {} input={}", getToolDefinition().name(), toolInput);
        String result = toolContext == null ? delegate.call(toolInput) : delegate.call(toolInput, toolContext);
        log.info("[MCP tool result] {} -> {} chars", getToolDefinition().name(), result == null ? 0 : result.length());
        return result;
    }
}
