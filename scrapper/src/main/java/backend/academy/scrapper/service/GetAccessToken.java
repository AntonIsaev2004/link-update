package backend.academy.scrapper.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class GetAccessToken {
    //    private final RestClient restClient = RestClient.create();
    //    private String accessToken;
    //
    //    public String getAccessToken(String code) {
    //        if (accessToken != null) {
    //            return accessToken;
    //        }
    //
    //        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
    //        body.add("client_id", "");
    //        body.add("client_secret", "");
    //        body.add("code", code);
    //        body.add("redirect_uri", "http://localhost:8081/oauth/callback");
    //
    //        HttpHeaders headers = new HttpHeaders();
    //        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
    //        log.info("Сфомировали тело запроса");
    //
    //        ResponseEntity<Map> response = restClient
    //                .post()
    //                .uri("https://stackoverflow.com/oauth/access_token/json")
    //                .headers(h -> h.addAll(headers))
    //                .body(body)
    //                .retrieve()
    //                .toEntity(Map.class);
    //
    //        accessToken = (String) response.getBody().get("access_token");
    //        return accessToken;
    //    }
}
