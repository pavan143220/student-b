package com.studentreport.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "attendance")
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate date;

    private String status; // "Present" or "Absent"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;

    public Attendance() {}
    public Long getId(){return id;}
    public void setId(Long id){this.id = id;}
    public LocalDate getDate(){return date;}
    public void setDate(LocalDate date){this.date = date;}
    public String getStatus(){return status;}
    public void setStatus(String status){this.status = status;}
    public Student getStudent(){return student;}
    public void setStudent(Student student){this.student = student;}
}
