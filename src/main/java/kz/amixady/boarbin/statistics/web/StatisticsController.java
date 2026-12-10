package kz.amixady.boarbin.statistics.web;


import kz.amixady.boarbin.security.AuthenticatedUser;
import kz.amixady.boarbin.security.CurrentUser;
import kz.amixady.boarbin.statistics.service.StatisticsService;
import kz.amixady.boarbin.statistics.web.dto.StatisticsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stats")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService service;

    @GetMapping
    public StatisticsResponse getStatistics(@CurrentUser AuthenticatedUser user) {
        return service.getStatistics(user.id());
    }
}
