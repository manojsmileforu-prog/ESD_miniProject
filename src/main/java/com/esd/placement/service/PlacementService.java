package com.esd.placement.service;
import com.esd.placement.model.*;
import com.esd.placement.repo.*;
import com.esd.placement.web.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
@Service @RequiredArgsConstructor
public class PlacementService {
  private final StudentRepository students; private final StudentCourseRepository scs;
  private final PlacementRepository placements; private final PlacementFilterRepository filters;
  private final PlacementStudentRepository apps;
  @Value("${app.upload-dir}") String uploadDir;

  public Student studentByEmail(String email){
    return students.findByEmail(email==null?"":email.toLowerCase()).orElseThrow(()->new ApiException(HttpStatus.FORBIDDEN,"No student record for this account"));
  }
  /** Credit-weighted grade (CGPA) over all graded courses till today; stored back on the student. */
  @Transactional
  public double computeGrade(Student s){
    double pts=0; int cr=0;
    for (StudentCourse sc: scs.findByStudentId(s.getId())) {
      if (sc.getGrade()==null||sc.getGrade().getGradePoints()==null||sc.getCourse().getCredits()==null) continue;
      pts+=sc.getGrade().getGradePoints()*sc.getCourse().getCredits(); cr+=sc.getCourse().getCredits();
    }
    double g = cr==0?0:Math.round(pts/cr*100.0)/100.0;
    s.setCgpa(g); s.setTotalCredits(cr); students.save(s);
    return g;
  }
  boolean eligible(Placement p, Student s, double grade){
    if (p.getMinimumGrade()!=null && grade < p.getMinimumGrade()) return false;
    List<PlacementFilter> fs = filters.findByPlacementId(p.getId());
    if (fs.isEmpty()) return true;
    return fs.stream().anyMatch(f ->
      (f.getDomain()==null || (s.getDomain()!=null && f.getDomain().getId().equals(s.getDomain().getId()))) &&
      (f.getSpecialisation()==null || (s.getSpecialisation()!=null && f.getSpecialisation().getId().equals(s.getSpecialisation().getId()))));
  }
  public Map<String,Object> offers(Student s){
    double g = computeGrade(s);
    Set<Long> applied = new HashSet<>(); apps.findByStudentId(s.getId()).forEach(a->applied.add(a.getPlacement().getId()));
    List<Map<String,Object>> out = new ArrayList<>();
    for (Placement p: placements.findAll()) if (eligible(p,s,g)) {
      Map<String,Object> m = new LinkedHashMap<>();
      m.put("id",p.getId()); m.put("organisation",p.getOrganisation().getName()); m.put("profile",p.getProfile());
      m.put("description",p.getDescription()==null?"":p.getDescription()); m.put("intake",p.getIntake()); m.put("minimumGrade",p.getMinimumGrade());
      m.put("applied",applied.contains(p.getId())); out.add(m);
    }
    return Map.of("grade",g,"totalCredits",s.getTotalCredits(),"offers",out);
  }
  @Transactional
  public PlacementStudent apply(Student s, Long placementId, String about, MultipartFile cv){
    Placement p = placements.findById(placementId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Offer not found"));
    double g = computeGrade(s);
    if (!eligible(p,s,g)) throw new ApiException(HttpStatus.FORBIDDEN,"You are not eligible for this offer");
    if (apps.existsByPlacementIdAndStudentId(placementId,s.getId())) throw new ApiException(HttpStatus.CONFLICT,"You have already applied to this offer");
    if (cv==null||cv.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST,"Please upload your CV (PDF)");
    if (about!=null && about.length()>2000) throw new ApiException(HttpStatus.BAD_REQUEST,"'About' must be at most 2000 characters");
    try {
      byte[] b = cv.getBytes();
      if (b.length<4 || b[0]!='%'||b[1]!='P'||b[2]!='D'||b[3]!='F') throw new ApiException(HttpStatus.BAD_REQUEST,"CV must be a valid PDF file");
      Path dir = Paths.get(uploadDir); Files.createDirectories(dir);
      Path f = dir.resolve("cv_"+s.getId()+"_"+placementId+"_"+System.currentTimeMillis()+".pdf");
      Files.write(f,b);
      PlacementStudent a = new PlacementStudent();
      a.setPlacement(p); a.setStudent(s); a.setCvApplication(f.toString()); a.setAbout(about);
      a.setGradeAtApplication(g); a.setDate(LocalDateTime.now());
      return apps.save(a);
    } catch (IOException e){ throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not store CV, please retry"); }
  }
}
