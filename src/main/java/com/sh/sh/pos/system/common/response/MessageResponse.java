package com.sh.sh.pos.system.common.response;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MessageResponse {
    private String message;

    public static MessageResponse of(String message){
        return MessageResponse.builder().message(message).build();
    }

    
}
