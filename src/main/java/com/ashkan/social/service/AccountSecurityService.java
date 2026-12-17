package com.ashkan.social.service;
import com.ashkan.social.model.AccountToken; import com.ashkan.social.model.AppUser;
import com.ashkan.social.repository.AccountTokenRepository; import com.ashkan.social.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets; import java.security.*; import java.time.LocalDateTime; import java.util.Base64; import java.util.HexFormat;
@Service
public class AccountSecurityService {
 private static final String RESET="PASSWORD_RESET", VERIFY="EMAIL_VERIFY";
 private final UserRepository users; private final AccountTokenRepository tokens; private final PasswordEncoder encoder; private final AccountEmailService email; private final UserSessionService sessions; private final SecureRandom random=new SecureRandom();
 public AccountSecurityService(UserRepository users,AccountTokenRepository tokens,PasswordEncoder encoder,AccountEmailService email,UserSessionService sessions){this.users=users;this.tokens=tokens;this.encoder=encoder;this.email=email;this.sessions=sessions;}
 @Transactional public void requestPasswordReset(String address){if(address!=null&&!address.isBlank())users.findByEmailIgnoreCase(address.trim()).ifPresent(u->issue(u,RESET,30));}
 @Transactional public void resetPassword(String raw,String password){validatePassword(password);AccountToken token=usable(raw,RESET);token.getUser().setPassword(encoder.encode(password));sessions.revokeAll(token.getUser().getId());token.markUsed(LocalDateTime.now());}
 @Transactional public void changePassword(Long id,String current,String next){AppUser u=users.findById(id).orElseThrow(()->new IllegalArgumentException("Account not found"));if(current==null||!encoder.matches(current,u.getPassword()))throw new IllegalArgumentException("Current password is incorrect");validatePassword(next);u.setPassword(encoder.encode(next));}
 @Transactional public void requestEmailVerification(Long id){AppUser u=users.findById(id).orElseThrow(()->new IllegalArgumentException("Account not found"));if(!u.isEmailVerified())issue(u,VERIFY,1440);}
 @Transactional public void verifyEmail(String raw){AccountToken t=usable(raw,VERIFY);t.getUser().setEmailVerified(true);t.markUsed(LocalDateTime.now());}
 private void issue(AppUser u,String purpose,int minutes){tokens.deleteByUserIdAndPurpose(u.getId(),purpose);byte[] bytes=new byte[32];random.nextBytes(bytes);String raw=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);tokens.save(new AccountToken(u,hash(raw),purpose,LocalDateTime.now().plusMinutes(minutes)));email.sendAccountLink(u.getEmail(),purpose,raw);}
 private AccountToken usable(String raw,String purpose){if(raw==null||raw.length()<32||raw.length()>128)throw new IllegalArgumentException("Invalid or expired link");AccountToken t=tokens.findByTokenHashAndPurpose(hash(raw),purpose).orElseThrow(()->new IllegalArgumentException("Invalid or expired link"));if(!t.isUsable(LocalDateTime.now()))throw new IllegalArgumentException("Invalid or expired link");return t;}
 private String hash(String raw){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8)));}catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
 private void validatePassword(String p){if(p==null||p.length()<12||p.length()>128||p.chars().noneMatch(Character::isLetter)||p.chars().noneMatch(Character::isDigit))throw new IllegalArgumentException("Password must contain 12–128 characters and include letters and numbers");}
}
