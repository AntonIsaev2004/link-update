package backend.academy.scrapper.controller;

import backend.academy.scrapper.config.ScrapperConfig;
import backend.academy.scrapper.dto.AddLinkRequest;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import backend.academy.scrapper.dto.RemoveLinkRequest;
import backend.academy.scrapper.service.TgChatService;
import backend.academy.scrapper.service.TrackedLinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;


@RestController
@RequiredArgsConstructor
@Slf4j
public class ScrapperController {
    private final ScrapperConfig scrapperConfig;
    private final TgChatService tgChatService;
    private final TrackedLinkService linkService;

//    @Autowired
//    public ScrapperController(ScrapperConfig scrapperConfig, TgChatService tgChatService, TrackedLinkService linkService) {
//        this.scrapperConfig = scrapperConfig;
//        this.tgChatService = tgChatService;
//        this.linkService = linkService;
//    }

    @PostMapping("/tg-chat/{id}")
    public ResponseEntity<Void> registerChat(@PathVariable Long id) {
        log.info("Регистрация чата: {}", id);
        tgChatService.registerChat(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChat(@PathVariable Long id) {
        log.info("Удаление чата: {}", id);
        tgChatService.deleteChat(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/links")
    public ResponseEntity<ListLinksResponse> getTrackedLinks(@RequestHeader("Tg-Chat-Id") Long chatId) {
        log.info("Получение отслеживаемых ссылок для чата: {}", chatId);
        ListLinksResponse links = linkService.getTrackedLinks(chatId);
//        log.info(links.links().getFirst().filters().getFirst());
//        log.info(links.links().getFirst().tags().getFirst());
//        log.info(links.links().getFirst().tags().getLast());
        return ResponseEntity.ok(links);
    }

    @PostMapping("/links")
    public ResponseEntity<LinkResponse> addTrackedLink(@RequestHeader("Tg-Chat-Id") Long chatId,
                                                       @RequestBody @Valid AddLinkRequest request) {
        log.info("Добавление ссылки {} для чата {}", request.link(), chatId);
        LinkResponse response = linkService.addTrackedLink(chatId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/links")
    public ResponseEntity<LinkResponse> removeTrackedLink(@RequestHeader("Tg-Chat-Id") Long chatId,
                                                          @RequestBody @Valid RemoveLinkRequest request) {
        log.info("Удаление ссылки {} для чата {}", request.link(), chatId);
        LinkResponse response = linkService.removeTrackedLink(chatId, request);
        return ResponseEntity.ok(response);
    }
}
