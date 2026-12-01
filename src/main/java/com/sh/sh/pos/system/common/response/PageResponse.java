package com.sh.sh.pos.system.common.response;

import lombok.*;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {
    private List<T> content;

    private int pageNumber;
    private int pageSize;

    private long totalElements;
    private long totalPages;

    private boolean first;
    private boolean last;
    private boolean hasNext;
    private boolean hasPrevious;
    private boolean empty;

    private List<SortInfo> sorting;

    public static <T> PageResponse<T> from(Page<T> page){
        List<SortInfo> sorting = page.getSort()
                .stream()
                .map(order -> SortInfo.builder()
                        .property(order.getProperty())
                        .direction(order.getDirection().name())
                        .ignoreCase(order.isIgnoreCase())
                        .nullHandling(order.getNullHandling().name())
                        .build()).toList();
        return PageResponse.<T> builder()
                .content(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .empty(page.isEmpty())
                .sorting(sorting)
                .build();




    }

}
