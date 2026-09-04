package com.ashkan.social.service;
import com.ashkan.social.domain.*; import com.ashkan.social.repository.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.util.*;
@Service @Transactional public class PostService {
 private final PostRepository posts; private final CommentRepository comments; private final NotificationRepository notifications; private final BookmarkRepository bookmarks; private final ReportRepository reports;
 public PostService(PostRepository p,CommentRepository c,NotificationRepository n,BookmarkRepository b,ReportRepository r){posts=p;comments=c;notifications=n;bookmarks=b;reports=r;}
 public Post create(User a,String content,String media){if(content==null||content.isBlank())throw new IllegalArgumentException("Post cannot be empty");return posts.save(new Post(a,content.trim(),media));}
 @Transactional(readOnly=true) public List<Post> feed(){return posts.findTop50ByOrderByCreatedAtDesc().stream().filter(p->!p.isDeleted()).toList();}
 @Transactional(readOnly=true) public List<Post> profile(User u){return posts.findTop50ByAuthorOrderByCreatedAtDesc(u).stream().filter(p->!p.isDeleted()).toList();}
 public void edit(User me,Post p,String c,String m){ensureOwner(me,p);if(c==null||c.isBlank())throw new IllegalArgumentException("Post cannot be empty");p.edit(c,m);}
 public void delete(User me,Post p){ensureOwner(me,p);p.softDelete();}
 private void ensureOwner(User me,Post p){if(!p.getAuthor().getId().equals(me.getId()))throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);}
 public void toggleLike(User me,Post p){if(p.getLikedBy().contains(me))p.getLikedBy().remove(me);else{p.getLikedBy().add(me);if(!p.getAuthor().getId().equals(me.getId()))notifications.save(new Notification(p.getAuthor(),me,"LIKE",p.getId()));}posts.save(p);}
 public Comment comment(User me,Post p,String text){if(text==null||text.isBlank())throw new IllegalArgumentException("Comment cannot be empty");Comment c=comments.save(new Comment(p,me,text));if(!p.getAuthor().getId().equals(me.getId()))notifications.save(new Notification(p.getAuthor(),me,"COMMENT",p.getId()));return c;}
 @Transactional(readOnly=true) public List<Comment> comments(Post p){return comments.findByPostOrderByCreatedAtAsc(p);}
 public boolean toggleBookmark(User me,Post p){Optional<Bookmark> b=bookmarks.findByUserAndPost(me,p);if(b.isPresent()){bookmarks.delete(b.get());return false;}bookmarks.save(new Bookmark(me,p));return true;}
 @Transactional(readOnly=true) public List<Post> bookmarks(User me){return bookmarks.findTop50ByUserOrderByCreatedAtDesc(me).stream().map(Bookmark::getPost).filter(p->!p.isDeleted()).toList();}
 public Post repost(User me,Post original){Post p=new Post(me,"",null);p.setRepostOf(original);return posts.save(p);}
 public void report(User me,Post p,String reason){reports.save(new Report(me,p,reason));}
}
