package com.ashkan.social.repository;
import com.ashkan.social.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface MuteRepository extends JpaRepository<Mute,Long>{ Optional<Mute> findByMuterAndMuted(User a,User b); boolean existsByMuterAndMuted(User a,User b); }
