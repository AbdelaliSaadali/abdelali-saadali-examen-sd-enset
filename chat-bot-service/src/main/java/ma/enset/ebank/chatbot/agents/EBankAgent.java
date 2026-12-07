package ma.enset.ebank.chatbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * AI agent = LLM (reasoning) + tools discovered on the business micro-services through MCP.
 */
@Service
public class EBankAgent {
    private static final String SYSTEM_PROMPT = """
            Tu es l'assistant virtuel d'E-Bank, une banque marocaine.
            Tu aides le client à consulter ses bénéficiaires et ses virements.
            Utilise toujours les outils disponibles pour obtenir les données, n'invente jamais
            d'information. Si une donnée n'est pas disponible, dis-le clairement.
            Tu es en lecture seule : pour créer ou modifier un bénéficiaire ou un virement,
            invite le client à utiliser l'application web.
            Les montants sont en dirhams (DH). Présente les listes sous forme de tableau Markdown
            et réponds dans la langue de l'utilisateur. N'affiche pas les identifiants techniques
            (UUID) sauf si l'utilisateur les demande ; les RIB et les dates restent utiles.
            """;

    private final ChatClient chatClient;
    private final List<ToolCallback> tools;

    public EBankAgent(ChatClient.Builder builder, ToolCallbackProvider mcpTools, ChatMemory chatMemory) {
        this.tools = Arrays.stream(mcpTools.getToolCallbacks())
                .map(t -> (ToolCallback) new LoggingToolCallback(t))
                .toList();
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultToolCallbacks(tools)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    public String chat(String conversationId, String query) {
        return chatClient.prompt()
                .user(query)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }

    public List<String> toolNames() {
        return tools.stream().map(t -> t.getToolDefinition().name()).toList();
    }
}
