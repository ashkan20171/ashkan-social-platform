
package com.ashkan.social.security;
import com.ashkan.social.service.UserSessionService;
import jakarta.servlet.*; import jakarta.servlet.http.*;
import org.springframework.web.filter.OncePerRequestFilter; import java.io.IOException;
public class SessionRevocationFilter extends OncePerRequestFilter {
 private final UserSessionService sessions;
 public SessionRevocationFilter(UserSessionService sessions){this.sessions=sessions;}
 @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
  HttpSession session=request.getSession(false);
  if(session!=null&&session.getAttribute("userId") instanceof Long){
   if(!sessions.isActive(session.getId())){session.invalidate();if(request.getRequestURI().startsWith("/api/")){response.setStatus(401);response.setContentType("application/json;charset=UTF-8");response.getWriter().write("{\"error\":\"Session expired or revoked. Please sign in again.\"}");return;}response.sendRedirect("/login");return;}
   sessions.touchIfNeeded(session.getId());
  }
  chain.doFilter(request,response);
 }
}
