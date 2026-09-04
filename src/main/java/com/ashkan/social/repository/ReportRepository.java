package com.ashkan.social.repository;
import com.ashkan.social.domain.*; import org.springframework.data.jpa.repository.*; import java.util.*;
public interface ReportRepository extends JpaRepository<Report,Long>{List<Report> findTop50ByStatusOrderByCreatedAtDesc(Report.Status status);}
