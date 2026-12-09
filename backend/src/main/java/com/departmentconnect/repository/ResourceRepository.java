package com.departmentconnect.repository;
import com.departmentconnect.model.StudyResource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ResourceRepository extends JpaRepository<StudyResource,Long> {
    List<StudyResource> findByDepartmentCodeAndStatusOrderByUploadedAtDesc(String code, String status);
    List<StudyResource> findByDepartmentCodeOrderByUploadedAtDesc(String code);
    List<StudyResource> findByStatusOrderByUploadedAtDesc(String status);
    List<StudyResource> findByUploadedByOrderByUploadedAtDesc(String email);
}
