package com.departmentconnect.controller;

import com.departmentconnect.model.StudyResource;
import com.departmentconnect.model.ResourceBookmark;
import com.departmentconnect.repository.ResourceRepository;
import com.departmentconnect.repository.BookmarkRepository;
import com.departmentconnect.repository.UserRepository;
import com.departmentconnect.model.AppUser;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/resources")
@CrossOrigin(origins="http://localhost:5173")
public class ResourceController {
    private final ResourceRepository repo;
    private final BookmarkRepository bookmarks;
    private final UserRepository users;
    private final Path uploadDir = Paths.get("uploads").toAbsolutePath().normalize();

    public ResourceController(ResourceRepository repo, BookmarkRepository bookmarks, UserRepository users) {
        this.repo=repo; this.bookmarks=bookmarks; this.users=users;
        try { Files.createDirectories(uploadDir); } catch(Exception e) { throw new RuntimeException(e); }
    }

    @GetMapping("/{code}")
    public List<StudyResource> list(@PathVariable String code, @RequestParam(defaultValue="STUDENT") String role,
                                    @RequestParam(required=false) String q, @RequestParam(required=false) String type) {
        List<StudyResource> result = role.equalsIgnoreCase("FACULTY") || role.equalsIgnoreCase("ADMIN")
            ? repo.findByDepartmentCodeOrderByUploadedAtDesc(code.toUpperCase())
            : repo.findByDepartmentCodeAndStatusOrderByUploadedAtDesc(code.toUpperCase(), "APPROVED");
        return result.stream()
            .filter(r -> q == null || q.isBlank() || (r.getTitle()+" "+r.getSubject()).toLowerCase().contains(q.toLowerCase()))
            .filter(r -> type == null || type.isBlank() || r.getType().equalsIgnoreCase(type))
            .collect(Collectors.toList());
    }

    @GetMapping("/pending")
    public List<StudyResource> pending(@RequestParam String actorEmail) {
        requireRole(actorEmail, "ADMIN");
        return repo.findByStatusOrderByUploadedAtDesc("PENDING");
    }

    @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> upload(@RequestParam String title, @RequestParam String subject, @RequestParam String type,
            @RequestParam String departmentCode, @RequestParam String uploadedBy, @RequestParam MultipartFile file) {
        try {
            AppUser faculty = users.findByEmail(uploadedBy.toLowerCase()).orElse(null);
            if (faculty == null || !"FACULTY".equals(faculty.getRole()))
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message","Only registered faculty can upload resources."));
            if (!faculty.getDepartmentCode().equalsIgnoreCase(departmentCode))
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message","You can upload only to your own department."));
            if (file.isEmpty() || file.getSize() > 15 * 1024 * 1024)
                return ResponseEntity.badRequest().body(Map.of("message","Choose a file smaller than 15 MB."));
            String original=Paths.get(file.getOriginalFilename()==null?"resource":file.getOriginalFilename()).getFileName().toString();
            String ext=original.contains(".")?original.substring(original.lastIndexOf('.')+1).toLowerCase():"";
            if (!Set.of("pdf","ppt","pptx","doc","docx").contains(ext))
                return ResponseEntity.badRequest().body(Map.of("message","Allowed formats: PDF, PPT, PPTX, DOC and DOCX."));
            String safe=UUID.randomUUID()+"_"+original.replaceAll("[^a-zA-Z0-9._-]","_");
            Files.copy(file.getInputStream(),uploadDir.resolve(safe),StandardCopyOption.REPLACE_EXISTING);
            StudyResource saved=repo.save(new StudyResource(title,subject,type,safe,faculty.getEmail(),departmentCode.toUpperCase()));
            return ResponseEntity.ok(saved);
        } catch(Exception e) { return ResponseEntity.internalServerError().body(Map.of("message","Could not save the file.")); }
    }

    @PostMapping("/{id}/review")
    public ResponseEntity<?> review(@PathVariable Long id, @RequestParam String actorEmail, @RequestParam String decision) {
        try { requireRole(actorEmail,"ADMIN"); } catch(RuntimeException e) { return ResponseEntity.status(403).body(Map.of("message",e.getMessage())); }
        StudyResource resource=repo.findById(id).orElse(null);
        if(resource==null) return ResponseEntity.notFound().build();
        if(!Set.of("APPROVED","REJECTED").contains(decision.toUpperCase())) return ResponseEntity.badRequest().body(Map.of("message","Decision must be APPROVED or REJECTED."));
        resource.setStatus(decision.toUpperCase());
        return ResponseEntity.ok(repo.save(resource));
    }

    @GetMapping("/bookmarks/{userId}")
    public List<StudyResource> getBookmarks(@PathVariable Long userId) {
        return bookmarks.findByUserId(userId).stream().map(b -> repo.findById(b.getResourceId()).orElse(null)).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @PostMapping("/{id}/bookmark")
    public ResponseEntity<?> bookmark(@PathVariable Long id, @RequestParam Long userId) {
        if(!users.existsById(userId)) return ResponseEntity.notFound().build();
        if(!repo.existsById(id)) return ResponseEntity.notFound().build();
        if(bookmarks.findByUserIdAndResourceId(userId,id).isEmpty()) bookmarks.save(new ResourceBookmark(userId,id));
        return ResponseEntity.ok(Map.of("message","Resource saved to your bookmarks."));
    }

    @DeleteMapping("/{id}/bookmark")
    public ResponseEntity<?> removeBookmark(@PathVariable Long id, @RequestParam Long userId) {
        bookmarks.findByUserIdAndResourceId(userId,id).ifPresent(bookmarks::delete);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<?> download(@PathVariable String fileName) {
        try {
            Path p=uploadDir.resolve(fileName).normalize();
            if(!p.startsWith(uploadDir)||!Files.exists(p)) return ResponseEntity.notFound().build();
            repo.findAll().stream().filter(r -> r.getFileName().equals(fileName)).findFirst().ifPresent(r -> {r.incrementDownloads();repo.save(r);});
            String displayName=fileName.substring(fileName.indexOf('_')+1);
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+displayName+"\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM).body(Files.readAllBytes(p));
        } catch(Exception e) { return ResponseEntity.notFound().build(); }
    }

    private void requireRole(String email,String role) {
        AppUser user=users.findByEmail(email.toLowerCase()).orElseThrow(() -> new RuntimeException("Account not found."));
        if(!role.equals(user.getRole())) throw new RuntimeException("Administrator access required.");
    }
}
