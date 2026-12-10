package kz.amixady.boarbin.statistics.web.dto;

import kz.amixady.boarbin.note.api.NoteStatisticsApi.NoteStatistics;
import kz.amixady.boarbin.folder.api.FolderStatisticsApi.FolderStatistics;

public record StatisticsResponse(
        NoteStatistics notes,
        FolderStatistics folders
) {
}