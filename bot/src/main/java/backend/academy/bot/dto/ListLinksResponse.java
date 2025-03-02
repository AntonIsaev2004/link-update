package backend.academy.bot.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//public class ListLinksResponse {
//    private List<LinkResponse> links;
//    private int size;
//}

public record ListLinksResponse (
     List<LinkResponse> links,
     int size
) {}
