
package com.ashkan.social.service;
import com.ashkan.social.model.UserSession; import com.ashkan.social.repository.UserRepository; import com.ashkan.social.repository.UserSessionRepository;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets; import java.security.*; import java.time.LocalDateTime; import java.util.*;
@Service public class UserSessionService {
 private static final int TIMEOUT_MINUTES=30; private final UserSessionRepository sessions; private final UserRepository users;
 public UserSessionService(UserSessionRepository sessions,UserRepository users){this.sessions=sessions;this.users=users;}
 @Transactional public void register(Long userId,String sessionId,String agent,String ip){var user=users.findById(userId).orElseThrow(()->new IllegalArgumentException("Account not found"));String fingerprint=hash(sessionId);sessions.findBySessionIdHash(fingerprint).ifPresent(old->old.revoke(LocalDateTime.now()));LocalDateTime now=LocalDateTime.now();sessions.save(new UserSession(user,fingerprint,safe(agent,300),safe(ip,64),now,now.plusMinutes(TIMEOUT_MINUTES)));}
 @Transactional(readOnly=true) public boolean isActive(String sessionId){return sessionId!=null&&sessions.findBySessionIdHashAndRevokedAtIsNullAndExpiresAtAfter(hash(sessionId),LocalDateTime.now()).isPresent();}
 @Transactional public void touchIfNeeded(String sessionId){if(sessionId==null)return;LocalDateTime now=LocalDateTime.now();sessions.findBySessionIdHashAndRevokedAtIsNullAndExpiresAtAfter(hash(sessionId),now).ifPresent(s->{if(s.getLastSeenAt().isBefore(now.minusMinutes(1)))s.touch(now,now.plusMinutes(TIMEOUT_MINUTES));});}
 @Transactional(readOnly=true) public List<Map<String,Object>> listActive(Long userId,String currentId){String current=hash(currentId);return sessions.findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByLastSeenAtDesc(userId,LocalDateTime.now()).stream().map(s->{Map<String,Object> m=new LinkedHashMap<>();m.put("id",s.getId());m.put("current",current.equals(s.getSessionIdHash()));m.put("userAgent",s.getUserAgent()==null?"Unknown device":s.getUserAgent());m.put("ipAddress",s.getIpAddress()==null?"":s.getIpAddress());m.put("createdAt",s.getCreatedAt());m.put("lastSeenAt",s.getLastSeenAt());return m;}).toList();}
 @Transactional public boolean revoke(Long userId,Long recordId){return sessions.findById(recordId).filter(s->s.getUser().getId().equals(userId)&&s.isActive(LocalDateTime.now())).map(s->{s.revoke(LocalDateTime.now());return true;}).orElse(false);}
 @Transactional public void revokeOthers(Long userId,String currentId){String current=hash(currentId);sessions.findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByLastSeenAtDesc(userId,LocalDateTime.now()).stream().filter(s->!current.equals(s.getSessionIdHash())).forEach(s->s.revoke(LocalDateTime.now()));}
 @Transactional public void revokeAll(Long userId){sessions.findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByLastSeenAtDesc(userId,LocalDateTime.now()).forEach(s->s.revoke(LocalDateTime.now()));}
 @Transactional public void revokeCurrent(String sessionId){if(sessionId!=null)sessions.findBySessionIdHash(hash(sessionId)).ifPresent(s->s.revoke(LocalDateTime.now()));}
 private String hash(String raw){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
 private String safe(String value,int max){if(value==null||value.isBlank())return null;return value.length()<=max?value:value.substring(0,max);}
}
