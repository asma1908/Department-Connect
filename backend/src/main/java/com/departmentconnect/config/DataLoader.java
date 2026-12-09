package com.departmentconnect.config;

import com.departmentconnect.model.Department;
import com.departmentconnect.model.AppUser;
import com.departmentconnect.repository.DepartmentRepository;
import com.departmentconnect.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DataLoader {
    @Bean CommandLineRunner loadData(DepartmentRepository departments, UserRepository users) {
        return args -> {
            add(departments,new Department("CSE","Computer Science & Engineering","Explore programming, software development, artificial intelligence, databases and computer networks.","cse@college.edu","Block A · Room 201","Dr. Ananya Rao","12 faculty members"));
            add(departments,new Department("ECE","Electronics & Communication","Learn electronics, communication systems, embedded systems, VLSI and signal processing.","ece@college.edu","Block B · Room 105","Dr. Ravi Kumar","10 faculty members"));
            add(departments,new Department("EEE","Electrical & Electronics","Study electrical machines, power systems, control systems and renewable energy.","eee@college.edu","Block C · Room 110","Dr. Meera Nair","9 faculty members"));
            add(departments,new Department("MECH","Mechanical Engineering","Explore design, manufacturing, thermal engineering, robotics and materials.","mech@college.edu","Block D · Room 202","Dr. Suresh Reddy","11 faculty members"));
            add(departments,new Department("CIVIL","Civil Engineering","Learn structural engineering, construction, transportation, surveying and environmental engineering.","civil@college.edu","Block E · Room 101","Dr. Priya Sharma","8 faculty members"));
            if(users.findByEmail("admin@departmentconnect.demo").isEmpty()) {
                users.save(new AppUser("Portal Admin","admin@departmentconnect.demo",new BCryptPasswordEncoder().encode("Admin@12345"),"ADMIN","CSE"));
            }
        };
    }
    private void add(DepartmentRepository repo, Department department) {
        if(repo.findByCode(department.getCode()).isEmpty()) repo.save(department);
    }
}
