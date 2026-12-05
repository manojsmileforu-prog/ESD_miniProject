package com.esd.placement.web;
import com.esd.placement.model.*;
import com.esd.placement.repo.*;
import com.esd.placement.service.PlacementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;
@RestController @RequestMapping("/api/student") @RequiredArgsConstructor
public class StudentController {
  private final PlacementService svc; private final PlacementStudentRepository apps;
  @GetMapping("/profile") public Map<String,Object> profile(@AuthenticationPrincipal OidcUser u){
    Student s = svc.studentByEmail(u.getEmail()); svc.computeGrade(s);
    Map<String,Object> m = new LinkedHashMap<>();
    m.put("rollNumber",s.getRollNumber()); m.put("name",s.getFirstName()+" "+s.getLastName()); m.put("email",s.getEmail());
    m.put("domain",s.getDomain()==null?"-":s.getDomain().getProgram()); m.put("specialisation",s.getSpecialisation()==null?"-":s.getSpecialisation().getName());
    m.put("cgpa",s.getCgpa()); m.put("totalCredits",s.getTotalCredits()); m.put("graduationYear",s.getGraduationYear()==null?0:s.getGraduationYear()); return m;
  }
  @GetMapping("/offers") public Map<String,Object> offers(@AuthenticationPrincipal OidcUser u){ return svc.offers(svc.studentByEmail(u.getEmail())); }
  @PostMapping("/apply/{placementId}") @ResponseStatus(HttpStatus.CREATED)
  public Map<String,Object> apply(@AuthenticationPrincipal OidcUser u,@PathVariable Long placementId,
      @RequestParam(required=false) String about,@RequestParam("cv") MultipartFile cv){
    PlacementStudent a = svc.apply(svc.studentByEmail(u.getEmail()),placementId,about,cv);
    return Map.of("applicationId",a.getId(),"gradeRecorded",a.getGradeAtApplication(),"status",a.getAcceptance());
  }
  @GetMapping("/applications") public List<Map<String,Object>> mine(@AuthenticationPrincipal OidcUser u){
    List<Map<String,Object>> out = new ArrayList<>();
    for (PlacementStudent a: apps.findByStudentId(svc.studentByEmail(u.getEmail()).getId()))
      out.add(Map.of("id",a.getId(),"organisation",a.getPlacement().getOrganisation().getName(),"profile",a.getPlacement().getProfile(),
        "status",a.getAcceptance(),"date",a.getDate().toString(),"comments",a.getComments()==null?"":a.getComments()));
    return out;
  }
}
