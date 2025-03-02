package backend.academy.scrapper.dto;


import backend.academy.scrapper.dto.LinkResponse;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
