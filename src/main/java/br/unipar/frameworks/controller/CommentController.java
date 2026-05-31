package br.unipar.frameworks.controller;

import br.unipar.frameworks.dto.CommentRequest;
import br.unipar.frameworks.dto.CommentResponse;
import br.unipar.frameworks.dto.PageResponse;
import br.unipar.frameworks.model.Comment;
import br.unipar.frameworks.model.Product;
import br.unipar.frameworks.repository.CommentRepository;
import br.unipar.frameworks.repository.ProductRepository;
import br.unipar.frameworks.util.Pagination;
import jakarta.validation.Valid;
import org.springframework.web.util.HtmlUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentRepository commentRepository;
    private final ProductRepository productRepository;

    public CommentController(CommentRepository commentRepository, ProductRepository productRepository) {
        this.commentRepository = commentRepository;
        this.productRepository = productRepository;
    }

    @GetMapping("/product/{productId}")
    public PageResponse<CommentResponse> listByProduct(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return PageResponse.from(commentRepository.findByProductId(productId, Pagination.page(page, size, "id"))
                .map(CommentResponse::from));
    }

    @PostMapping
    public CommentResponse create(@Valid @RequestBody CommentRequest request) {
        Product product = productRepository.findById(request.productId()).orElseThrow();
        Comment comment = new Comment();
        comment.setText(HtmlUtils.htmlEscape(request.text()));
        comment.setProduct(product);
        return CommentResponse.from(commentRepository.save(comment));
    }
}
