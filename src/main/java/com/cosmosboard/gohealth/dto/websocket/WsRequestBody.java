package com.cosmosboard.gohealth.dto.websocket;

import com.cosmosboard.gohealth.dto.BaseDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WsRequestBody extends BaseDto {
    String from;

    String to;

    String content;

    String type;

    long date;
}