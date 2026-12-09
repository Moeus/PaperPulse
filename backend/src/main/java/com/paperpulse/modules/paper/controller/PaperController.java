package com.paperpulse.modules.paper.controller;

import com.paperpulse.common.response.ApiResponse;
import com.paperpulse.modules.paper.dto.PaperDto;
import com.paperpulse.modules.paper.service.PaperService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/papers")
public class PaperController {
  private final PaperService papers;

  public PaperController(PaperService papers) {
    this.papers = papers;
  }

  @GetMapping
  public ApiResponse<Page<PaperDto>> list(
      @RequestParam(defaultValue = "latest") String tab,
      @RequestParam(required = false) String category,
      @RequestParam(required = false) String q,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ApiResponse.ok(papers.list(tab, category, q, page, size));
  }

  @GetMapping("/{id}")
  public ApiResponse<PaperDto> get(@PathVariable String id) {
    return ApiResponse.ok(papers.get(id));
  }

  @GetMapping("/categories")
  public ApiResponse<List<String>> categories() {
    return ApiResponse.ok(papers.categories());
  }
}
