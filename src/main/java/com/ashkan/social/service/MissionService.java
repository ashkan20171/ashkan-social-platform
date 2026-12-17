package com.ashkan.social.service;

import com.ashkan.social.model.*;
import com.ashkan.social.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

@Service
public class MissionService {
 private final UserRepository users; private final UserRewardEventRepository events; private final MissionClaimRepository claims;
 public MissionService(UserRepository users,UserRewardEventRepository events,MissionClaimRepository claims){this.users=users;this.events=events;this.claims=claims;}
 private record Definition(String code,String title,String description,String prefix,int target,int points,boolean weekly){}
 private static final List<Definition> DEFINITIONS=List.of(
  new Definition("daily-post","Publish a post","Share one original post today","post:",1,10,false),
  new Definition("daily-comments","Join the conversation","Write three comments today","comment:",3,15,false),
  new Definition("daily-follows","Grow your circle","Follow two people today","follow:",2,10,false),
  new Definition("weekly-posts","Weekly creator","Publish three posts this week","post:",3,40,true),
  new Definition("weekly-comments","Community voice","Write ten comments this week","comment:",10,40,true));
 @Transactional(readOnly=true) public Map<String,Object> dashboard(Long userId){
  LocalDate today=LocalDate.now(); LocalDate monday=today.with(DayOfWeek.MONDAY);
  List<Map<String,Object>> daily=new ArrayList<>(),weekly=new ArrayList<>();
  for(Definition d:DEFINITIONS){LocalDate start=d.weekly?monday:today;String period=d.weekly?monday.toString():today.toString();long progress=events.countSince(userId,d.prefix,start.atStartOfDay());boolean claimed=claims.existsByUserIdAndMissionCodeAndPeriodKey(userId,d.code,period);Map<String,Object> item=new LinkedHashMap<>();item.put("code",d.code);item.put("title",d.title);item.put("description",d.description);item.put("progress",Math.min(progress,d.target));item.put("target",d.target);item.put("points",d.points);item.put("claimed",claimed);item.put("claimable",progress>=d.target&&!claimed);item.put("period",period);(d.weekly?weekly:daily).add(item);}
  int streak=streak(userId,today);Map<String,Object> result=new LinkedHashMap<>();result.put("daily",daily);result.put("weekly",weekly);result.put("streak",streak);result.put("today",today.toString());result.put("weekStarts",monday.toString());return result;
 }
 @Transactional public Map<String,Object> claim(Long userId,String code){
  Definition d=DEFINITIONS.stream().filter(x->x.code.equals(code)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown mission"));LocalDate today=LocalDate.now();LocalDate start=d.weekly?today.with(DayOfWeek.MONDAY):today;String period=d.weekly?start.toString():today.toString();
  if(claims.existsByUserIdAndMissionCodeAndPeriodKey(userId,d.code,period))throw new IllegalArgumentException("Mission reward already claimed");
  long progress=events.countSince(userId,d.prefix,start.atStartOfDay());if(progress<d.target)throw new IllegalArgumentException("Mission is not complete yet");
  AppUser user=users.findById(userId).orElseThrow(()->new IllegalArgumentException("User not found"));
  claims.save(new MissionClaim(user,d.code,period,d.points));String rewardKey="mission:"+d.code+":"+period;
  if(!events.existsByUserIdAndEventKey(userId,rewardKey)){long earned=events.sumPointsSince(userId,today.atStartOfDay());int allowed=(int)Math.max(0,Math.min(d.points,50-earned));events.save(new UserRewardEvent(user,rewardKey,allowed));if(allowed>0)user.addPoints(allowed);}
  return dashboard(userId);
 }
 private int streak(Long userId,LocalDate today){Set<LocalDate> days=new HashSet<>();for(MissionClaim c:claims.findByUserIdAndMissionCodeStartingWithOrderByClaimedAtDesc(userId,"daily-"))days.add(c.getClaimedAt().toLocalDate());int n=0;LocalDate cursor=days.contains(today)?today:today.minusDays(1);while(days.contains(cursor)){n++;cursor=cursor.minusDays(1);}return n;}
}
