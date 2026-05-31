package br.unipar.frameworks.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class Pagination {

    private static final int MAX_PAGE_SIZE = 50;

    private Pagination() {
    }

    public static Pageable page(int page, int size, String sortBy) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        return PageRequest.of(safePage, safeSize, Sort.by(sortBy).ascending());
    }
}