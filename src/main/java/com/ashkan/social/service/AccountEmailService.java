package com.ashkan.social.service;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider; import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage; import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
@Service
public class AccountEmailService {
 private static final Logger log=LoggerFactory.getLogger(AccountEmailService.class);
 private final ObjectProvider<JavaMailSender> providers; private final String from,baseUrl;
 public AccountEmailService(ObjectProvider<JavaMailSender> providers,@Value("${ashkan.mail.from:no-reply@ashkansocial.local}") String from,@Value("${ashkan.public-url:http://localhost:8080}") String baseUrl){this.providers=providers;this.from=from;this.baseUrl=baseUrl;}
 public void sendAccountLink(String email,String purpose,String rawToken){
  String path="PASSWORD_RESET".equals(purpose)?"/reset-password.html":"/verify-email.html"; String link=baseUrl+path+"?token="+rawToken;
  JavaMailSender sender=providers.getIfAvailable();
  if(sender==null){log.warn("Mail sender is not configured. Development-only {} link for {}: {}",purpose,email,link);return;}
  SimpleMailMessage message=new SimpleMailMessage(); message.setFrom(from);message.setTo(email);
  message.setSubject("Ashkan Social - "+("PASSWORD_RESET".equals(purpose)?"Password reset":"Verify your email"));
  message.setText("Use this one-time link before it expires:\n"+link+"\nIf you did not request this, ignore this message."); sender.send(message);
 }
}
