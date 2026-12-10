package kz.amixady.boarbin.folder.api;

import kz.amixady.boarbin.folder.repository.FolderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FolderStatistics implements FolderStatisticsApi {
    private final FolderRepository repository;

    @Override
    public FolderStatistics getStatistics(Long userId) {
        return new FolderStatistics(repository.countByUserId(userId));
    }
}
