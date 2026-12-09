package com.paperpulse.modules.interaction.service;

import static org.mockito.Mockito.*;

import com.paperpulse.modules.interaction.repository.BookmarkRepository;
import com.paperpulse.modules.interaction.repository.LikeRepository;
import com.paperpulse.modules.paper.dto.PaperDto;
import com.paperpulse.modules.paper.service.PaperService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

class InteractionServiceTest {
  @Test
  void duplicateLikeDoesNotIncrementCounter() {
    LikeRepository likes = mock(LikeRepository.class);
    BookmarkRepository bookmarks = mock(BookmarkRepository.class);
    PaperService papers = mock(PaperService.class);
    when(papers.get("p1"))
        .thenReturn(
            new PaperDto(
                "p1",
                "2512.12345",
                "Title",
                List.of(),
                "Abstract",
                List.of(),
                null,
                null,
                "",
                "",
                0,
                0));
    when(likes.save(any())).thenThrow(new DuplicateKeyException("duplicate"));
    new InteractionService(likes, bookmarks, papers).like("u1", "p1");
    verify(papers, never()).changeLikeCount(anyString(), anyLong());
  }
}
