package backend.academy.scrapper.service;

import backend.academy.scrapper.dto.LinkUpdate;
import backend.academy.scrapper.repository.MapLinkRepository;
import backend.academy.scrapper.repository.LinkData;
import backend.academy.scrapper.repository.SOUpdateRepository;
import backend.academy.scrapper.components.StackOverflowClient;
import backend.academy.scrapper.components.GitHubClient;
import backend.academy.scrapper.components.BotClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class LinkUpdateService {
    private final MapLinkRepository linkRepository;
    private final StackOverflowClient stackOverflowClient;
    private final GitHubClient gitHubClient;
    private final BotClient botClient;
    private final Random random = new Random();


    @Scheduled(fixedRate = 30000)
    public void checkForUpdates() {
        log.info("Запускаем проверку обновлений...");
        for (String url : linkRepository.getLinks()) {
            boolean updateFlg = false;
            if (url.contains("stackoverflow.com/questions")) {
                Long questionId = Long.valueOf(url.substring(url.lastIndexOf("/") + 1));
                updateFlg = stackOverflowClient.checkForUpdates(questionId);
            } else if (url.contains("github.com")) {
                String[] parts = url.split("/");
                String owner = parts[3];
                String repo = parts[4];

                updateFlg = gitHubClient.repoHasChanges(owner, repo);
            }
            if (updateFlg) {
                log.info("Изменение по ссылке: {}", url);
                sendUpdate(url, "");
            }
        }
    }

    private void sendUpdate(String url, String description) {
        List<Long> chatIds = linkRepository.getSubscribers(url);
        if (!chatIds.isEmpty()) {
            LinkUpdate update = new LinkUpdate(random.nextLong(), url, description, chatIds);
            botClient.sendUpdate(update);
            log.info("Отправлено обновление для ссылки {}: {}", url, description);
        }
    }
}
