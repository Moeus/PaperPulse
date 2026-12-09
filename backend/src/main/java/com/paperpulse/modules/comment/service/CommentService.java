package com.paperpulse.modules.comment.service;

import com.paperpulse.common.exception.ApiException;
import com.paperpulse.modules.comment.dto.CommentDto;
import com.paperpulse.modules.comment.model.Comment;
import com.paperpulse.modules.comment.repository.CommentRepository;
import com.paperpulse.modules.notification.service.NotificationService;
import com.paperpulse.modules.paper.service.PaperService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class CommentService {
  private final CommentRepository comments;
  private final PaperService papers;
  private final NotificationService notifications;

  public CommentService(
      CommentRepository comments, PaperService papers, NotificationService notifications) {
    this.comments = comments;
    this.papers = papers;
    this.notifications = notifications;
  }

  public Page<CommentDto> list(String paperId, int page) {
    papers.get(paperId);
    return comments
        .findByPaperId(
            paperId,
            PageRequest.of(Math.max(0, page), 20, Sort.by(Sort.Direction.DESC, "createdAt")))
        .map(CommentDto::from);
  }

  public CommentDto create(String userId, String paperId, CommentDto.Create input) {
    papers.get(paperId);
    Comment parent = null;
    if (input.parentId() != null) {
      parent =
          comments
              .findById(input.parentId())
              .orElseThrow(
                  () -> new ApiException(HttpStatus.BAD_REQUEST, "Parent comment not found"));
      if (!paperId.equals(parent.paperId))
        throw new ApiException(HttpStatus.BAD_REQUEST, "Parent belongs to another paper");
    }
    Comment c = new Comment();
    c.userId = userId;
    c.paperId = paperId;
    c.parentId = input.parentId();
    c.content = input.content().trim();
    if (c.content.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, "Comment is empty");
    c = comments.save(c);
    papers.changeCommentCount(paperId, 1);
    if (parent != null && !parent.userId.equals(userId))
      notifications.commentReply(parent.userId, c.id, paperId);
    return CommentDto.from(c);
  }

  public void delete(String userId, String id) {
    Comment c =
        comments
            .findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Comment not found"));
    if (!c.userId.equals(userId)) throw new ApiException(HttpStatus.FORBIDDEN, "Not your comment");
    comments.deleteById(id);
    papers.changeCommentCount(c.paperId, -1);
  }
}
