package ma.enset.ebank.beneficiary.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.axonframework.serialization.Serializer;
import org.axonframework.serialization.json.JacksonSerializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AxonConfig {

    /**
     * Query responses of type List travel through Axon Server as JSON. Without type
     * information Jackson rebuilds them as List<LinkedHashMap>, so Axon cannot convert
     * them back to the expected DTO. Default typing keeps the element classes.
     */
    @Bean
    @Qualifier("messageSerializer")
    public Serializer messageSerializer(ObjectMapper objectMapper) {
        return JacksonSerializer.builder()
                .objectMapper(objectMapper.copy())
                .defaultTyping()
                .build();
    }
}
