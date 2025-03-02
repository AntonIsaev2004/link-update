package backend.academy.scrapper.service;

import backend.academy.scrapper.dto.AddLinkRequest;
import backend.academy.scrapper.dto.LinkResponse;
import backend.academy.scrapper.dto.ListLinksResponse;
import backend.academy.scrapper.dto.RemoveLinkRequest;
import backend.academy.scrapper.exception.TMPException;
import backend.academy.scrapper.repository.LinkData;
import backend.academy.scrapper.repository.MapLinkRepository;
import backend.academy.scrapper.components.LinkValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackedLinkService {
    private final MapLinkRepository linkRepository;
    private final LinkValidator linkValidator;
    private final Random random = new Random();

    public ListLinksResponse getTrackedLinks(Long chatId) {
        List<String> links = linkRepository.getTrackedLinksByChat(chatId);
        log.info("Запрос на получение ссылок {}", links.isEmpty() ? null : links.getFirst());

        return new ListLinksResponse(
            links.stream()
                .map(link -> {
                    LinkData data = linkRepository.getLinkData(link, chatId);
                    return new LinkResponse(random.nextLong(), link,
                        data != null ? data.tags() : List.of(),
                        data != null ? data.filters() : List.of());
                })
                .collect(Collectors.toList()),
            links.size()
        );
    }

    public LinkResponse addTrackedLink(Long chatId, AddLinkRequest request) {
        String link = request.link();
        log.info("Пришла ссылка {}", link);

        if (!linkValidator.isValidUrl(link)) {
            log.error("Некорректная ссылка: {}", link);
            throw new TMPException();
        }

        if (linkValidator.isValidStackOverflowUrl(link)) {
            link = linkValidator.normalizeStackOverflowUrl(link);
        }

        if (linkValidator.isValidGitHubUrl(link) && !linkValidator.isExistingGitHubRepo(link)) {
            log.error("Репозиторий не существует: {}", link);
            throw new TMPException();
        }

        if (linkRepository.exists(link, chatId)) {
            throw new TMPException();
        }

        linkRepository.add(chatId, new AddLinkRequest(link, request.tags(), request.filters()));

        return new LinkResponse(random.nextLong(), link, request.tags(), request.filters());
//        return null;
    }

    public LinkResponse removeTrackedLink(Long chatId, RemoveLinkRequest request) {
        String link = request.link();

        if (!linkRepository.exists(link, chatId)) {
            throw new TMPException();
        }

        LinkData data = linkRepository.getLinkData(link, chatId);
        linkRepository.deleteChat(link, chatId);

        return new LinkResponse(random.nextLong(), link,
            data != null ? data.tags() : List.of(),
            data != null ? data.filters() : List.of());
//        return null;
    }
}
