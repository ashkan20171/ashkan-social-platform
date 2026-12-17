package com.ashkan.social.config;
import com.ashkan.social.model.AppUser; import com.ashkan.social.model.Post; import com.ashkan.social.repository.UserRepository; import com.ashkan.social.repository.PostRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration; import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration public class DemoData {
 @Bean @ConditionalOnProperty(name="ashkan.demo-data.enabled", havingValue="true") CommandLineRunner seed(UserRepository users,PostRepository posts,PasswordEncoder encoder){return args->{if(!users.existsByUsername("ashkan")){AppUser demo=users.save(new AppUser("ashkan","hello@ashkansocial.local",encoder.encode("Ashkan123!"),"Ashkan Creator"));demo.setBio("Building meaningful connections, one story at a time ✨");posts.save(new Post(demo,"Welcome to Ashkan Social! A new space to connect, share ideas and inspire each other. 🌱",null));posts.save(new Post(demo,"Your voice matters. Share something that made your day better! 💜",null));}};}
}
