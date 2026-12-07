package ma.enset.ebank.transfer.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Shows values read from config-service; POST /actuator/refresh reloads them without restart. */
@RestController
@RefreshScope
public class ConfigTestController {
    @Value("${global.params.bank-name:not configured}")
    private String bankName;
    @Value("${spring.datasource.url:not configured}")
    private String datasourceUrl;

    @GetMapping("/query/transfers/config")
    public Map<String, String> config() {
        return Map.of("bankName", bankName, "datasourceUrl", datasourceUrl);
    }
}
