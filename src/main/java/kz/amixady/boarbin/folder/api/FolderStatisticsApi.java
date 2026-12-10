package kz.amixady.boarbin.folder.api;

public interface FolderStatisticsApi {

    FolderStatistics getStatistics(Long userId);

    record FolderStatistics(
            long totalFolders
    ) {
    }
}