package com.sh.sh.pos.system.common.response;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SortInfo {

    private String property;
    private String direction;
    private boolean ignoreCase;
    private String nullHandling;

}
