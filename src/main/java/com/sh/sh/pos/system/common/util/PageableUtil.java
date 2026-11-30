package com.sh.sh.pos.system.common.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageableUtil {

    private PageableUtil(){};

    public static Pageable create(
            int page,
            int size,
            String sortBy,
            String direction
    ){
        Sort.Direction sortDirection;
        try{
            sortDirection = Sort.Direction.fromString(direction);
        }catch (IllegalArgumentException | NullPointerException ex){
            sortDirection = Sort.Direction.DESC;
        }
        String property = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy;
        return PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, property)
                        .and(Sort.by(Sort.Direction.ASC, "id")));
    }

}
