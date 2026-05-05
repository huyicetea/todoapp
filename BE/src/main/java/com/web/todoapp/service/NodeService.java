package com.web.todoapp.service;

import com.web.todoapp.dto.request.NodeCreateReq;
import com.web.todoapp.dto.request.NodeUpdateReq;
import com.web.todoapp.dto.response.NodeTreeRes;
import com.web.todoapp.entity.Node;

import java.util.List;

public interface NodeService {
    NodeTreeRes createNode(NodeCreateReq req, String username);
    NodeTreeRes updateNode(Long id, NodeUpdateReq req, String username);
    void softDelete(Long id, String username);
    List<Node> getNodesByUser(Long userId);
    List<Node> getRootNodes(Long userId);
    void updateParentProgress(Node parent);
    NodeTreeRes mapToNodeTreeRes(Node node);
}
