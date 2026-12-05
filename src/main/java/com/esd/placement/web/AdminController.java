package com.esd.placement.web;
import com.esd.placement.model.*;
import com.esd.placement.repo.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.nio.file.*;
import java.util.*;
@RestController @RequestMapping("/api/admin") @RequiredArgsConstructor
public class AdminController {
  private final OrganisationRepository orgs; private final DomainRepository domains; private final SpecialisationRepository specs;
  private final PlacementRepository placements; private final PlacementFilterRepository filters; private final PlacementStudentRepository apps;
  public record FilterReq(Long domainId, Long specialisationId){}
  public record PlacementReq(@NotNull Long organisationId,@NotBlank @Size(max=200) String profile,@Size(max=2000) String description,
                             @Min(1) Integer intake,@DecimalMin("0.0") @DecimalMax("10.0") Double minimumGrade,List<FilterReq> filters){}
  public record StatusReq(@NotNull @Pattern(regexp="PENDING|ACCEPTED|REJECTED") String acceptance,@Size(max=500) String comments){}
  public record OrgReq(@NotBlank @Size(max=150) String name, @Size(max=255) String address){}

  @GetMapping("/lookups") public Map<String,Object> lookups(){
    List<Map<String,Object>> o=new ArrayList<>(),d=new ArrayList<>(),s=new ArrayList<>();
    orgs.findAll().forEach(x->o.add(Map.of("id",x.getId(),"name",x.getName())));
    domains.findAll().forEach(x->d.add(Map.of("id",x.getId(),"name",x.getProgram()+" "+x.getBatch())));
    specs.findAll().forEach(x->s.add(Map.of("id",x.getId(),"name",x.getName())));
    return Map.of("organisations",o,"domains",d,"specialisations",s);
  }
  @PostMapping("/organisations") @ResponseStatus(HttpStatus.CREATED)
  public Map<String,Object> createOrg(@Valid @RequestBody OrgReq r){
    String name = r.name().trim();
    if (orgs.existsByNameIgnoreCase(name)) throw new ApiException(HttpStatus.CONFLICT,"Organisation already exists");
    Organisation o = new Organisation(); o.setName(name); o.setAddress(r.address()); orgs.save(o);
    return Map.of("id",o.getId(),"name",o.getName());
  }
  @PostMapping("/placements") @ResponseStatus(HttpStatus.CREATED)
  public Map<String,Object> create(@Valid @RequestBody PlacementReq r){
    Placement p = new Placement();
    p.setOrganisation(orgs.findById(r.organisationId()).orElseThrow(()->new ApiException(HttpStatus.BAD_REQUEST,"Unknown organisation")));
    p.setProfile(r.profile()); p.setDescription(r.description()); p.setIntake(r.intake()); p.setMinimumGrade(r.minimumGrade());
    placements.save(p);
    if (r.filters()!=null) for (FilterReq f: r.filters()) {
      PlacementFilter pf = new PlacementFilter(); pf.setPlacement(p);
      if (f.domainId()!=null) pf.setDomain(domains.findById(f.domainId()).orElseThrow(()->new ApiException(HttpStatus.BAD_REQUEST,"Unknown domain")));
      if (f.specialisationId()!=null) pf.setSpecialisation(specs.findById(f.specialisationId()).orElseThrow(()->new ApiException(HttpStatus.BAD_REQUEST,"Unknown specialisation")));
      filters.save(pf);
    }
    return Map.of("id",p.getId());
  }
  @GetMapping("/applications") public List<Map<String,Object>> list(){
    List<Map<String,Object>> out=new ArrayList<>();
    for (PlacementStudent a: apps.findAll()) { Student s=a.getStudent();
      Map<String,Object> m=new LinkedHashMap<>();
      m.put("id",a.getId()); m.put("student",s.getFirstName()+" "+s.getLastName()+" ("+s.getRollNumber()+")"); m.put("email",s.getEmail());
      m.put("organisation",a.getPlacement().getOrganisation().getName()); m.put("profile",a.getPlacement().getProfile());
      m.put("grade",a.getGradeAtApplication()); m.put("about",a.getAbout()==null?"":a.getAbout()); m.put("status",a.getAcceptance()); m.put("comments",a.getComments()==null?"":a.getComments()); m.put("date",a.getDate().toString()); out.add(m); }
    return out;
  }
  @PutMapping("/applications/{id}") public Map<String,String> status(@PathVariable Long id,@Valid @RequestBody StatusReq r){
    PlacementStudent a=apps.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Application not found"));
    a.setAcceptance(r.acceptance()); a.setComments(r.comments()); apps.save(a); return Map.of("status",a.getAcceptance());
  }
  @GetMapping("/applications/{id}/cv") public ResponseEntity<Resource> cv(@PathVariable Long id){
    PlacementStudent a=apps.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Application not found"));
    Path p=Paths.get(a.getCvApplication()); if(!Files.exists(p)) throw new ApiException(HttpStatus.NOT_FOUND,"CV file missing");
    return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header("Content-Disposition","inline; filename=cv.pdf").body(new FileSystemResource(p));
  }
}