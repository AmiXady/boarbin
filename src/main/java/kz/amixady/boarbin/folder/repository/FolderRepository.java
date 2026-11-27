package kz.amixady.boarbin.folder.repository;

import kz.amixady.boarbin.folder.domain.Folder;
import kz.amixady.boarbin.folder.domain.FolderName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FolderRepository extends JpaRepository<Folder, Long> {
    boolean existsByUserIdAndName(Long userId, FolderName name);

    long countByUserId(Long userId);
    List<Folder> findAllByUserIdOrderByCreatedAtDescIdDesc(Long userId);


}
