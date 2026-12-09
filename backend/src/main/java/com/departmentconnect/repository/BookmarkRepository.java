package com.departmentconnect.repository;
import com.departmentconnect.model.ResourceBookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface BookmarkRepository extends JpaRepository<ResourceBookmark,Long> {
    List<ResourceBookmark> findByUserId(Long userId);
    Optional<ResourceBookmark> findByUserIdAndResourceId(Long userId, Long resourceId);
}
