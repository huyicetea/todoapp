package com.web.todoapp.controller;

import com.web.todoapp.dto.request.NodeCreateReq;
import com.web.todoapp.dto.request.NodeUpdateReq;
import com.web.todoapp.dto.response.NodeTreeRes;
import com.web.todoapp.entity.Node;
import com.web.todoapp.repo.NodeRepo;
import com.web.todoapp.service.NodeService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nodes")
@RequiredArgsConstructor
public class NodeController {

    private final ModelMapper modelMapper;
    private final NodeService nodeService;
    private final NodeRepo nodeRepo;

    @GetMapping
    public ResponseEntity<?> getAllNodes() {
        String username= SecurityContextHolder.getContext().getAuthentication().getName();

        // 1. Chỉ lấy roots
        List<Node> rootNodes = nodeRepo.findByOwner_UsernameAndParentIsNull(username);

        // 2. Map sang DTO Tree bằng hàm thủ công (đã nói ở trên)
        List<NodeTreeRes> tree = rootNodes.stream()
                .map(node -> nodeService.mapToNodeTreeRes(node))
                .toList();

        return ResponseEntity.ok(tree);
    }

    @GetMapping("/user/{userId}/roots")
    public ResponseEntity<List<NodeTreeRes>> getTree(@PathVariable Long userId) {
        List<NodeTreeRes> res = nodeService.getRootNodes(userId).stream()
                .map(node -> modelMapper.map(node, NodeTreeRes.class)).toList();
        return ResponseEntity.ok(res);
    }

    @PostMapping
    public ResponseEntity<NodeTreeRes> create(@RequestBody NodeCreateReq req) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        NodeTreeRes res = nodeService.createNode(req, username);
        return new ResponseEntity<>(res, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NodeTreeRes> update(
            @PathVariable Long id,
            @RequestBody NodeUpdateReq req) {

        // Lấy username giống hệt cách ông làm bên create
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        NodeTreeRes res = nodeService.updateNode(id, req, username);
        return new ResponseEntity<>(res, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        nodeService.softDelete(id, username);
        return ResponseEntity.ok("Deleted");//204 no content
    }
}
