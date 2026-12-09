package com.departmentconnect.model;
import jakarta.persistence.*;
@Entity
public class Department {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(unique=true,nullable=false) private String code;
 private String name; @Column(length=1500) private String description; private String email; private String office; private String hod; private String faculty;
 public Department() {}
 public Department(String code,String name,String description,String email,String office,String hod,String faculty){this.code=code;this.name=name;this.description=description;this.email=email;this.office=office;this.hod=hod;this.faculty=faculty;}
 public Long getId(){return id;} public String getCode(){return code;} public String getName(){return name;} public String getDescription(){return description;} public String getEmail(){return email;} public String getOffice(){return office;} public String getHod(){return hod;} public String getFaculty(){return faculty;}
 public void setId(Long v){id=v;} public void setCode(String v){code=v;} public void setName(String v){name=v;} public void setDescription(String v){description=v;} public void setEmail(String v){email=v;} public void setOffice(String v){office=v;} public void setHod(String v){hod=v;} public void setFaculty(String v){faculty=v;}
}
