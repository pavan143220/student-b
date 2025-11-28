package com.studentreport.model;

import com.studentreport.converter.JpaConverterJson;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "reports")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String term;

    @Convert(converter = JpaConverterJson.class)
    @Column(name = "grades_json", columnDefinition = "CLOB")
    private Map<String, Integer> gradesJson;

    private String remarks;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;

    public Report() {}

    public Long getId(){return id;}
    public void setId(Long id){this.id = id;}
    public String getTerm(){return term;}
    public void setTerm(String term){this.term = term;}
    public Map<String,Integer> getGradesJson(){return gradesJson;}
    public void setGradesJson(Map<String,Integer> gradesJson){this.gradesJson = gradesJson;}
    public String getRemarks(){return remarks;}
    public void setRemarks(String remarks){this.remarks = remarks;}
    public java.time.LocalDateTime getCreatedAt(){return createdAt;}
    public void setCreatedAt(java.time.LocalDateTime createdAt){this.createdAt = createdAt;}
    public Student getStudent(){return student;}
    public void setStudent(Student student){this.student = student;}
}
