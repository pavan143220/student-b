package com.studentreport.controller;

import com.studentreport.model.Attendance;
import com.studentreport.model.Report;
import com.studentreport.model.Student;
import com.studentreport.model.User;
import com.studentreport.repo.AttendanceRepository;
import com.studentreport.repo.ReportRepository;
import com.studentreport.repo.StudentRepository;
import com.studentreport.repo.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class ApiController {

    private final StudentRepository studentRepo;
    private final ReportRepository reportRepo;
    private final AttendanceRepository attendanceRepo;
    private final UserRepository userRepo;
    private final ObjectMapper mapper = new ObjectMapper();

    public ApiController(StudentRepository studentRepo, ReportRepository reportRepo,
                         AttendanceRepository attendanceRepo, UserRepository userRepo) {
        this.studentRepo = studentRepo;
        this.reportRepo = reportRepo;
        this.attendanceRepo = attendanceRepo;
        this.userRepo = userRepo;
    }

    @GetMapping("/status")
    public String status() { return "Student Report API running"; }

    @GetMapping("/students")
    public List<Student> getAllStudents(Authentication auth) {
        return studentRepo.findAll();
    }

    @GetMapping("/students/{id}")
    public Student getStudent(@PathVariable Long id) {
        return studentRepo.findById(id).orElseThrow(() -> new RuntimeException("Student not found"));
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PostMapping("/students")
    public Student addStudent(@RequestBody Map<String, Object> body) {
        Student s = new Student();
        s.setName((String) body.get("name"));
        s.setRollNo((String) body.get("rollNo"));
        s.setClassName((String) body.get("className"));
        if (body.get("userId") != null) {
            Long userId = Long.valueOf(body.get("userId").toString());
            userRepo.findById(userId).ifPresent(s::setUser);
        }
        if (body.get("parentId") != null) {
            Long parentId = Long.valueOf(body.get("parentId").toString());
            userRepo.findById(parentId).ifPresent(s::setParent);
        }
        return studentRepo.save(s);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PutMapping("/students/{id}")
    public Student updateStudent(@PathVariable Long id, @RequestBody Map<String,Object> body) {
        Student existing = studentRepo.findById(id).orElseThrow(() -> new RuntimeException("Student not found"));
        if (body.get("name") != null) existing.setName((String) body.get("name"));
        if (body.get("rollNo") != null) existing.setRollNo((String) body.get("rollNo"));
        if (body.get("className") != null) existing.setClassName((String) body.get("className"));
        return studentRepo.save(existing);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @DeleteMapping("/students/{id}")
    public void deleteStudent(@PathVariable Long id) { studentRepo.deleteById(id); }

    @GetMapping("/students/my")
    public List<Student> myStudents(Authentication auth) {
        String username = auth.getName();
        User user = userRepo.findByUsername(username).orElseThrow();
        if ("TEACHER".equalsIgnoreCase(user.getRole())) {
            return studentRepo.findAll();
        } else if ("STUDENT".equalsIgnoreCase(user.getRole())) {
            return studentRepo.findByUserId(user.getId());
        } else if ("PARENT".equalsIgnoreCase(user.getRole())) {
            return studentRepo.findByParentId(user.getId());
        }
        return Collections.emptyList();
    }

    @GetMapping("/reports")
    public List<Report> getAllReports() { return reportRepo.findAll(); }

    @GetMapping("/reports/student/{studentId}")
    public List<Report> getReportsByStudent(@PathVariable Long studentId) {
        return reportRepo.findByStudentId(studentId);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PostMapping("/reports")
    public Report addReport(@RequestBody Map<String,Object> body) {
        Long sid = Long.valueOf(body.get("studentId").toString());
        Student s = studentRepo.findById(sid).orElseThrow(() -> new RuntimeException("Student not found"));
        Report r = new Report();
        r.setStudent(s);
        r.setTerm((String) body.get("term"));
        r.setRemarks((String) body.get("remarks"));
        Object gradesObj = body.get("gradesJson");
        if (gradesObj != null) {
            Map<String,Integer> grades = mapper.convertValue(gradesObj, new TypeReference<>(){});
            r.setGradesJson(grades);
        }
        return reportRepo.save(r);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PutMapping("/reports/{id}")
    public Report updateReport(@PathVariable Long id, @RequestBody Map<String,Object> body) {
        Report existing = reportRepo.findById(id).orElseThrow(() -> new RuntimeException("Report not found"));
        if (body.get("remarks") != null) existing.setRemarks((String) body.get("remarks"));
        if (body.get("term") != null) existing.setTerm((String) body.get("term"));
        if (body.get("gradesJson") != null) {
            Map<String,Integer> grades = mapper.convertValue(body.get("gradesJson"), new TypeReference<>(){});
            existing.setGradesJson(grades);
        }
        return reportRepo.save(existing);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @DeleteMapping("/reports/{id}")
    public void deleteReport(@PathVariable Long id) { reportRepo.deleteById(id); }

    @GetMapping("/reports/my")
    public List<Report> myReports(Authentication auth) {
        String username = auth.getName();
        User user = userRepo.findByUsername(username).orElseThrow();
        if ("TEACHER".equalsIgnoreCase(user.getRole())) return reportRepo.findAll();
        if ("STUDENT".equalsIgnoreCase(user.getRole())) {
            List<Student> ss = studentRepo.findByUserId(user.getId());
            if (ss.isEmpty()) return Collections.emptyList();
            return reportRepo.findByStudentId(ss.get(0).getId());
        }
        if ("PARENT".equalsIgnoreCase(user.getRole())) {
            List<Student> children = studentRepo.findByParentId(user.getId());
            List<Report> out = new ArrayList<>();
            for (Student c : children) out.addAll(reportRepo.findByStudentId(c.getId()));
            return out;
        }
        return Collections.emptyList();
    }

    @GetMapping("/attendance")
    public List<Attendance> getAllAttendance() { return attendanceRepo.findAll(); }

    @GetMapping("/attendance/student/{studentId}")
    public List<Attendance> getAttendanceByStudent(@PathVariable Long studentId) {
        return attendanceRepo.findByStudentId(studentId);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PostMapping("/attendance")
    public Attendance markAttendance(@RequestBody Map<String,Object> body) {
        Long sid = Long.valueOf(body.get("studentId").toString());
        Student s = studentRepo.findById(sid).orElseThrow(() -> new RuntimeException("Student not found"));
        Attendance a = new Attendance();
        a.setStudent(s);
        if (body.get("date") != null) a.setDate(LocalDate.parse((String) body.get("date")));
        else a.setDate(LocalDate.now());
        a.setStatus((String) body.get("status"));
        return attendanceRepo.save(a);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PutMapping("/attendance/{id}")
    public Attendance updateAttendance(@PathVariable Long id, @RequestBody Map<String,Object> body) {
        Attendance existing = attendanceRepo.findById(id).orElseThrow(() -> new RuntimeException("Attendance not found"));
        if (body.get("date") != null) existing.setDate(LocalDate.parse((String) body.get("date")));
        if (body.get("status") != null) existing.setStatus((String) body.get("status"));
        return attendanceRepo.save(existing);
    }

    @PreAuthorize("hasRole('TEACHER')")
    @DeleteMapping("/attendance/{id}")
    public void deleteAttendance(@PathVariable Long id) { attendanceRepo.deleteById(id); }

    @GetMapping("/attendance/my")
    public List<Attendance> myAttendance(Authentication auth) {
        String username = auth.getName();
        User user = userRepo.findByUsername(username).orElseThrow();
        if ("TEACHER".equalsIgnoreCase(user.getRole())) return attendanceRepo.findAll();
        if ("STUDENT".equalsIgnoreCase(user.getRole())) {
            List<Student> ss = studentRepo.findByUserId(user.getId());
            if (ss.isEmpty()) return Collections.emptyList();
            return attendanceRepo.findByStudentId(ss.get(0).getId());
        }
        if ("PARENT".equalsIgnoreCase(user.getRole())) {
            List<Student> children = studentRepo.findByParentId(user.getId());
            List<Attendance> out = new ArrayList<>();
            for (Student c : children) out.addAll(attendanceRepo.findByStudentId(c.getId()));
            return out;
        }
        return Collections.emptyList();
    }

    @GetMapping("/analytics/average-grade/{studentId}")
    public Map<String,Object> getAverageGrade(@PathVariable Long studentId) {
        List<Report> reports = reportRepo.findByStudentId(studentId);
        double sum = 0; int count = 0;
        for (Report r : reports) {
            if (r.getGradesJson() == null) continue;
            for (Integer v : r.getGradesJson().values()) {
                sum += v; count++;
            }
        }
        double avg = count == 0 ? 0 : sum / count;
        return Map.of("studentId", studentId, "averageGrade", avg, "reportsCount", reports.size());
    }

    @GetMapping("/analytics/attendance-percent/{studentId}")
    public Map<String,Object> attendancePercent(@PathVariable Long studentId) {
        List<Attendance> list = attendanceRepo.findByStudentId(studentId);
        long present = list.stream().filter(a -> "Present".equalsIgnoreCase(a.getStatus()) || "P".equalsIgnoreCase(a.getStatus())).count();
        double pct = list.isEmpty() ? 0 : (present * 100.0) / list.size();
        return Map.of("studentId", studentId, "attendancePercent", pct, "totalRecords", list.size());
    }
}
