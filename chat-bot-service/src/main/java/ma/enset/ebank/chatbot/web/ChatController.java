package ma.enset.ebank.chatbot.web;

import lombok.AllArgsConstructor;
import ma.enset.ebank.chatbot.agents.EBankAgent;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chat")
@AllArgsConstructor
public class ChatController {
    private final EBankAgent agent;

    /** Returns the raw Markdown answer of the agent. */
    @GetMapping(produces = MediaType.TEXT_PLAIN_VALUE)
    public String chat(@RequestParam String query,
                       @RequestParam(defaultValue = "default") String conversationId) {
        return agent.chat(conversationId, query);
    }

    /** Tools discovered on the MCP servers (beneficiary-service, transfer-service). */
    @GetMapping("/tools")
    public List<String> tools() {
        return agent.toolNames();
    }
}
