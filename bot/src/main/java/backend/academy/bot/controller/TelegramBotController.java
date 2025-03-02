package backend.academy.bot.controller;

import backend.academy.bot.dto.LinkUpdate;
import backend.academy.bot.dto.ListLinksResponse;
import backend.academy.bot.service.TelegramBotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
public class TelegramBotController {
    private final TelegramBotService botService;

    @PostMapping("/updates")
    public void sendLinkUpdate(@Validated @RequestBody LinkUpdate link) {
        log.info("Получил обновление по ссылке: {}", link.url());
        botService.sendUpdates(link);
//        return ResponseEntity.ok().build();
    }
}
