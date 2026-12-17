package com.ashkan.social.controller;
import com.ashkan.social.security.SessionGuard;
import com.ashkan.social.service.MissionService;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/missions")
public class MissionsController {
 private final MissionService missions; public MissionsController(MissionService missions){this.missions=missions;}
 private Long current(HttpSession s){Object id=s.getAttribute("userId");if(id==null)throw new IllegalArgumentException("Please sign in first");return (Long)id;}
 @GetMapping public ResponseEntity<?> dashboard(HttpSession s){try{return ResponseEntity.ok(missions.dashboard(current(s)));}catch(IllegalArgumentException e){return ResponseEntity.status(401).body(Map.of("error",e.getMessage()));}}
 @PostMapping("/{code}/claim") public ResponseEntity<?> claim(@PathVariable String code,HttpSession s,HttpServletRequest r){try{if(!SessionGuard.valid(s,r.getHeader(SessionGuard.HEADER_NAME)))throw new IllegalArgumentException("Invalid security token. Refresh the page and try again.");return ResponseEntity.ok(missions.claim(current(s),code));}catch(IllegalArgumentException e){return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));}}
}
