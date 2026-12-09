package com.departmentconnect.controller;
import com.departmentconnect.model.AppUser; import com.departmentconnect.repository.UserRepository; import org.springframework.web.bind.annotation.*; import org.springframework.http.*; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import java.util.*;
@RestController @RequestMapping("/api/auth") @CrossOrigin(origins="http://localhost:5173")
public class AuthController {
 private final UserRepository users; private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
 public AuthController(UserRepository users){this.users=users;}
 @PostMapping("/register") public ResponseEntity<?> register(@RequestBody Map<String,String> body){
 String name=body.getOrDefault("name","").trim(), email=body.getOrDefault("email","").trim().toLowerCase(), password=body.getOrDefault("password",""), role=body.getOrDefault("role","STUDENT").toUpperCase(), dept=body.getOrDefault("departmentCode","").toUpperCase();
 if(name.isBlank()||email.isBlank()||password.length()<6||dept.isBlank())return ResponseEntity.badRequest().body(Map.of("message","Please complete all fields. Password must be at least 6 characters."));
 if(!role.equals("STUDENT")&&!role.equals("FACULTY"))return ResponseEntity.badRequest().body(Map.of("message","Public registration is available for students and faculty only."));
 if(users.findByEmail(email).isPresent())return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","This email is already registered."));
 AppUser saved=users.save(new AppUser(name,email,encoder.encode(password),role,dept)); return ResponseEntity.ok(publicUser(saved)); }
 @PostMapping("/login") public ResponseEntity<?> login(@RequestBody Map<String,String> body){String email=body.getOrDefault("email","").trim().toLowerCase(); AppUser u=users.findByEmail(email).orElse(null); if(u==null||!encoder.matches(body.getOrDefault("password",""),u.getPassword()))return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message","Incorrect email or password.")); return ResponseEntity.ok(publicUser(u));}
 private Map<String,Object> publicUser(AppUser u){Map<String,Object> m=new LinkedHashMap<>();m.put("id",u.getId());m.put("name",u.getName());m.put("email",u.getEmail());m.put("role",u.getRole());m.put("departmentCode",u.getDepartmentCode());return m;}
}
