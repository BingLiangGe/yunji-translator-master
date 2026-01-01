package com.yunjivip.cloud.starter.provider.microsfot.model;

import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MicrosoftLDRequest implements Serializable {

    private List<String> textList;

}
