package com.web.todoapp.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NodeTreeRes {
    private Long id;
    private String title;
    private Double progress;
    private Boolean completed;
    private Boolean actionable;
    private Integer weight;
    private List<NodeTreeRes> children;
}
