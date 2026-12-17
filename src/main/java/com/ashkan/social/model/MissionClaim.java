package com.ashkan.social.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="mission_claims", uniqueConstraints=@UniqueConstraint(name="uk_mission_user_period", columnNames={"user_id","mission_code","period_key"}), indexes=@Index(name="idx_mission_user_claimed", columnList="user_id, claimed_at"))
public class MissionClaim {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) private AppUser user;
 @Column(name="mission_code",nullable=false,length=40) private String missionCode;
 @Column(name="period_key",nullable=false,length=20) private String periodKey;
 @Column(nullable=false) private int points;
 @Column(name="claimed_at",nullable=false) private LocalDateTime claimedAt=LocalDateTime.now();
 protected MissionClaim() {}
 public MissionClaim(AppUser user,String missionCode,String periodKey,int points){this.user=user;this.missionCode=missionCode;this.periodKey=periodKey;this.points=points;}
 public Long getId(){return id;} public AppUser getUser(){return user;} public String getMissionCode(){return missionCode;} public String getPeriodKey(){return periodKey;} public int getPoints(){return points;} public LocalDateTime getClaimedAt(){return claimedAt;}
}
