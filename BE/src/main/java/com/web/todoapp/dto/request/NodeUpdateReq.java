package com.web.todoapp.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NodeUpdateReq {
    private String title;
    private Boolean completed;
    private Integer weight;
    private LocalDateTime deadline;
    private Long parentId;
}
