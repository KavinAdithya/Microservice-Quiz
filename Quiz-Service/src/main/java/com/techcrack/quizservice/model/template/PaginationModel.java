package com.techcrack.quizservice.model.template;

import com.techcrack.quizservice.constant.SortingOrder;

public record PaginationModel(int page, int size, String sortBy, SortingOrder direction) {
}
