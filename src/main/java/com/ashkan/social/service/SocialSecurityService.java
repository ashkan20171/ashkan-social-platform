package com.ashkan.social.service;
import com.ashkan.social.domain.*; import com.ashkan.social.repository.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.util.*;
@Service @Transactional public class SocialSecurityService {
 private final MuteRepository mutes; private final FollowRequestRepository requests;
 public SocialSecurityService(MuteRepository m,FollowRequestRepository r){mutes=m;requests=r;}
 public boolean toggleMute(User a,User b){var x=mutes.findByMuterAndMuted(a,b); if(x.isPresent()){mutes.delete(x.get());return false;} if(a.getId().equals(b.getId())) throw new IllegalArgumentException("Cannot mute yourself"); mutes.save(new Mute(a,b)); return true;}
 public boolean muted(User a,User b){return mutes.existsByMuterAndMuted(a,b);}
 public FollowRequest request(User a,User b){if(a.getId().equals(b.getId()))throw new IllegalArgumentException("Cannot follow yourself"); if(!b.isPrivateAccount()){b.getFollowers().add(a);return null;} var old=requests.findByRequesterAndTarget(a,b); if(old.isPresent()) return old.get(); return requests.save(new FollowRequest(a,b));}
 public void accept(User target,Long id){FollowRequest r=requests.findById(id).orElseThrow(); if(!r.getTarget().getId().equals(target.getId()))throw new SecurityException(); r.accept(); r.getTarget().getFollowers().add(r.getRequester());}
 public void reject(User target,Long id){FollowRequest r=requests.findById(id).orElseThrow(); if(!r.getTarget().getId().equals(target.getId()))throw new SecurityException(); r.reject();}
 @Transactional(readOnly=true) public List<FollowRequest> pending(User target){return requests.findByTargetAndStatusOrderByCreatedAtDesc(target,"PENDING");}
}
