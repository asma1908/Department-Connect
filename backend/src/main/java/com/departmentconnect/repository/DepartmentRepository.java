package com.departmentconnect.repository;
import com.departmentconnect.model.Department; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface DepartmentRepository extends JpaRepository<Department,Long>{Optional<Department> findByCode(String code);}
