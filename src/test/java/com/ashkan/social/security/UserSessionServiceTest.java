package com.ashkan.social.security;

import com.ashkan.social.model.AppUser;
import com.ashkan.social.model.UserSession;
import com.ashkan.social.repository.UserRepository;
import com.ashkan.social.repository.UserSessionRepository;
import com.ashkan.social.service.UserSessionService;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserSessionServiceTest {
 @Test void unknownSessionIsNotActive(){
  UserSessionRepository repo=mock(UserSessionRepository.class);
  UserSessionService service=new UserSessionService(repo,mock(UserRepository.class));
  when(repo.findBySessionIdHashAndRevokedAtIsNullAndExpiresAtAfter(anyString(),any())).thenReturn(Optional.empty());
  assertFalse(service.isActive("servlet-session-id"));
 }
 @Test void activeSessionIsRecognized(){
  UserSessionRepository repo=mock(UserSessionRepository.class);
  UserSessionService service=new UserSessionService(repo,mock(UserRepository.class));
  when(repo.findBySessionIdHashAndRevokedAtIsNullAndExpiresAtAfter(anyString(),any())).thenReturn(Optional.of(mock(UserSession.class)));
  assertTrue(service.isActive("servlet-session-id"));
 }
}
