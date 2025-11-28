package com.studentreport.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "students")
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "roll_no")
    private String rollNo;

    @Column(name = "class_name")
    private String className;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "parent_id")
    private User parent;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<com.studentreport.model.Report> reports;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<com.studentreport.model.Attendance> attendances;

    public Student() {}
    public Long getId(){return id;}
    public String getName(){return name;}
    public void setName(String name){this.name = name;}
    public String getRollNo(){return rollNo;}
    public void setRollNo(String rollNo){this.rollNo = rollNo;}
    public String getClassName(){return className;}
    public void setClassName(String className){this.className = className;}
    public com.studentreport.model.User getUser(){return user;}
    public void setUser(com.studentreport.model.User user){this.user = user;}
    public com.studentreport.model.User getParent(){return parent;}
    public void setParent(com.studentreport.model.User parent){this.parent = parent;}
    public java.util.List<com.studentreport.model.Report> getReports(){return reports;}
    public void setReports(java.util.List<com.studentreport.model.Report> reports){this.reports = reports;}
    public java.util.List<com.studentreport.model.Attendance> getAttendances(){return attendances;}
    public void setAttendances(java.util.List<com.studentreport.model.Attendance> attendances){this.attendances = attendances;}
}
