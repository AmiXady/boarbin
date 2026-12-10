package kz.amixady.boarbin.statistics.service;

import kz.amixady.boarbin.folder.api.FolderStatisticsApi;
import kz.amixady.boarbin.note.api.NoteStatisticsApi;
import kz.amixady.boarbin.statistics.web.dto.StatisticsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

import kz.amixady.boarbin.note.api.NoteStatisticsApi.NoteStatistics;
import kz.amixady.boarbin.folder.api.FolderStatisticsApi.FolderStatistics;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final NoteStatisticsApi noteStatisticsApi;
    private final FolderStatisticsApi folderStatisticsApi;
    private final Clock clock;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public StatisticsResponse getStatistics(Long userId) {
        Instant now = clock.instant();

        NoteStatistics noteStatistics = noteStatisticsApi.getStatistics(userId, now);
        FolderStatistics folderStatistics = folderStatisticsApi.getStatistics(userId);

        return new StatisticsResponse(noteStatistics, folderStatistics);
    }

}
