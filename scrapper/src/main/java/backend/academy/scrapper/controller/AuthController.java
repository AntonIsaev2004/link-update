package backend.academy.scrapper.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/oauth")
@Slf4j
public class AuthController {
    //
    //    private String clientId = "31172";
    //
    //    private String redirectUri = "http://localhost:8081/oauth/callback";
    //
    //    private String authUrl = "https://stackoverflow.com/oauth";
    //
    //    private final GetAccessToken authService;
    //
    //    public AuthController(GetAccessToken authService) {
    //        this.authService = authService;
    //    }
    //
    //    @GetMapping("/login")
    //    public RedirectView login() {
    //        log.info("вызвали метод логина");
    //        String url = UriComponentsBuilder.fromUriString(authUrl)
    //                .queryParam("client_id", clientId)
    //                .queryParam("scope", "private_info")
    //                .queryParam("redirect_uri", redirectUri)
    //                .toUriString();
    //        return new RedirectView(url);
    //    }
    //
    //    @PostMapping("/callback")
    //    public String callback(@RequestParam("code") String code) {
    //        log.info("вызвали метод токена");
    //        String accessToken = authService.getAccessToken(code);
    //        log.info("Access Token: {}", accessToken);
    //        return "Access Token: " + accessToken;
    //    }
}
