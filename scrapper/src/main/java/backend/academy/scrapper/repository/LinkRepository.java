package backend.academy.scrapper.repository;

import backend.academy.scrapper.dto.AddLinkRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public interface LinkRepository {
     boolean exists(String url, Long chatId);
     void add(Long chatId, AddLinkRequest request);
     void deleteChat(String url, Long chatId);
     void deleteLink(String url);
     List<String> getLinks();
}
