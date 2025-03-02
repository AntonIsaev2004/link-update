package backend.academy.scrapper.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//public class LinkUpdate {
//    private long id;
//    private String url;
//    private String description;
//    private List<Long> tgChatIds;
//}

public record LinkUpdate (
     long id,
     String url,
     String description,
     List<Long> tgChatIds
) {}
