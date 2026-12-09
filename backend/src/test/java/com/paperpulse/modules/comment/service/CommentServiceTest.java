package com.paperpulse.modules.comment.service;

import static org.mockito.Mockito.*;

import com.paperpulse.modules.comment.dto.CommentDto;
import com.paperpulse.modules.comment.model.Comment;
import com.paperpulse.modules.comment.repository.CommentRepository;
import com.paperpulse.modules.notification.service.NotificationService;
import com.paperpulse.modules.paper.service.PaperService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CommentServiceTest {
  @Test
  void replyNotifiesParentAuthor() {
    CommentRepository repository = mock(CommentRepository.class);
    PaperService papers = mock(PaperService.class);
    NotificationService notifications = mock(NotificationService.class);
    Comment parent = new Comment();
    parent.id = "parent";
    parent.paperId = "paper";
    parent.userId = "author";
    when(repository.findById("parent")).thenReturn(Optional.of(parent));
    when(repository.save(any()))
        .thenAnswer(
            invocation -> {
              Comment saved = invocation.getArgument(0);
              saved.id = "reply";
              return saved;
            });
    new CommentService(repository, papers, notifications)
        .create("reader", "paper", new CommentDto.Create("Thanks!", "parent"));
    verify(notifications).commentReply("author", "reply", "paper");
  }
}
