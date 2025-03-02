package backend.academy.scrapper.components;

import backend.academy.scrapper.dto.LinkUpdate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class BotClient {
    private final RestClient restClient;

    @Autowired
    public BotClient(RestClient.Builder builder, @Value("${bot.base-url}") String botApiUrl) {
        this.restClient = builder.baseUrl(botApiUrl).build();
    }

    public void sendUpdate(LinkUpdate update) {
        log.info("Отправляю уведомление");
        restClient.post()
            .uri("/updates")
            .body(update)
            .retrieve()
            .toBodilessEntity();
    }
}
