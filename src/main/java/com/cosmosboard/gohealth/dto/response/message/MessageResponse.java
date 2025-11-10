package com.cosmosboard.gohealth.dto.response.message;

import com.cosmosboard.gohealth.dto.response.BaseResponse;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@RequiredArgsConstructor
public class MessageResponse extends BaseResponse {

    private LocalDateTime date;

    private String content;

    private String direction;
}
