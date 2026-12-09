package com.departmentconnect.controller;
import com.departmentconnect.model.Department; import com.departmentconnect.repository.DepartmentRepository; import org.springframework.web.bind.annotation.*; import org.springframework.http.*; import java.util.*;
@RestController @RequestMapping("/api/departments") @CrossOrigin(origins="http://localhost:5173")
public class DepartmentController {private final DepartmentRepository repo; public DepartmentController(DepartmentRepository repo){this.repo=repo;}
 @GetMapping public List<Department> all(){return repo.findAll();}
 @GetMapping("/{code}") public ResponseEntity<?> one(@PathVariable String code){return repo.findByCode(code.toUpperCase()).<ResponseEntity<?>>map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());}
}
