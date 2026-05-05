package com.web.todoapp.service.impl;

import com.web.todoapp.dto.request.NodeCreateReq;
import com.web.todoapp.dto.request.NodeUpdateReq;
import com.web.todoapp.dto.response.NodeTreeRes;
import com.web.todoapp.entity.Node;
import com.web.todoapp.entity.User;
import com.web.todoapp.repo.NodeRepo;
import com.web.todoapp.repo.UserRepo;
import com.web.todoapp.service.NodeService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NodeServiceImpl implements NodeService {

    private final ModelMapper modelMapper;
    private final NodeRepo nodeRepo;
    private final UserRepo userRepo;

    @Override
    @Transactional
    public void softDelete(Long id, String username) {
        User owner = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Node node = nodeRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Node not found"));
        //kiểm tra node có thuộc về user
        if (!node.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Unauthorized: Node does not belong to you");
        }

        if (Boolean.TRUE.equals(node.getDeleted())) {
            throw new RuntimeException("Node này đã bị xóa từ trước rồi");
        }

        Node parent = node.getParent();

        // 1. Chạy đệ quy xóa cành
        recursiveSoftDelete(node);

        // 2. Xử lý "hậu sự" cho thằng cha
        if (parent != null) {
            // Gỡ thằng con vừa chết ra khỏi danh sách để không tính % nhầm
            if (parent.getChildren() != null) {
                parent.getChildren().remove(node);
            }

            // Tính lại progress sau khi đã đuổi thằng con đi
            updateParentProgress(parent);

            // Chốt hạ: Nếu xóa con xong mà thành kẻ neo đơn, thì trở lại làm node lá (actionable = true)
            if (parent.getChildren() == null || parent.getChildren().isEmpty()) {
                parent.setActionable(true);
                nodeRepo.save(parent); // Lưu trạng thái mới của cha xuống DB
            }
        }
    }

    public void recursiveSoftDelete(Node node) {
        node.setDeleted(true);
        nodeRepo.save(node);
        if(node.getChildren() != null) {
            for(Node child : node.getChildren()) {
                // Thêm đk này để tránh query thừa vào những node đã bị xóa từ trước
                if (child.getDeleted() == false) {
                    recursiveSoftDelete(child);
                }
            }
        }
    }

    @Override
    @Transactional
    public NodeTreeRes createNode(NodeCreateReq req, String username) {
        // 1. Tìm User
        User owner = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Node parent = null;
        if (req.getParentId() != null) {
            parent = nodeRepo.findById(req.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent node not found"));

            // KIỂM TRA QUYỀN: Thằng cha phải thuộc về ông thì ông mới được thêm con vào
            if (!parent.getOwner().getId().equals(owner.getId())) {
                // Ném lỗi này để biết chính xác là do quyền
                throw new org.springframework.security.access.AccessDeniedException("Bạn không có quyền thêm con vào node này!");
            }
        }

        // 2. Tạo Entity Node mới (Giữ nguyên logic builder của ông)
        Node newNode = Node.builder()
                .title(req.getTitle())
                .weight(req.getWeight() != null ? req.getWeight() : 1) // Tránh null weight gây lỗi tính toán
                .completed(false)
                .progress(0.0)
                .actionable(true)
                .owner(owner)
                .deadline(req.getDeadline())
                .deleted(false)
                .parent(parent)
                .children(new ArrayList<>())
                .build();

        if (parent != null) {
            parent.setActionable(false);
            nodeRepo.save(parent);
        }

        Node savedNode = nodeRepo.save(newNode);

        if (parent != null) {
            updateParentProgress(parent);
        }

        return mapToNodeTreeRes(savedNode);
    }

    @Override
    @Transactional
    public void updateParentProgress(Node parent) {
        if (parent == null) return;

        List<Node> children = parent.getChildren();
        if (children == null || children.isEmpty()) {
            parent.setProgress(parent.getCompleted() ? 100.0 : 0.0);
        } else {
            // 1. Tính progress như cũ của ông
            double totalWeight = children.stream().mapToDouble(Node::getWeight).sum();
            double weightedProgress = children.stream()
                    .mapToDouble(n -> n.getProgress() * n.getWeight())
                    .sum();
            double averageProgress = totalWeight > 0 ? weightedProgress / totalWeight : 0.0;
            parent.setProgress(Math.round(averageProgress * 100.0) / 100.0);

            // 2. LOGIC QUAN TRỌNG: Tự động hoàn thành nốt cha
            // Kiểm tra xem tất cả các con đã completed chưa
            boolean allChildrenDone = children.stream().allMatch(Node::getCompleted);

            // Nếu tất cả con xong, cha tự động xong (true). Nếu có 1 đứa chưa xong, cha cũng chưa xong (false).
            parent.setCompleted(allChildrenDone);
        }

        nodeRepo.save(parent);

        // Đệ quy lên đời cha tiếp theo (Ông, Cụ...) - Nó sẽ tự động kiểm tra dây chuyền
        if (parent.getParent() != null) {
            updateParentProgress(parent.getParent());
        }
    }

    // Hàm map thủ công đã thống nhất ở trên
    @Override
    public NodeTreeRes mapToNodeTreeRes(Node node) {
        if (node == null) return null;
        return NodeTreeRes.builder()
                .id(node.getId())
                .title(node.getTitle())
                .progress(node.getProgress())
                .completed(node.getCompleted())
                .actionable(node.getActionable())
                .weight(node.getWeight())
                .children(node.getChildren() != null ?
                        node.getChildren().stream().map(this::mapToNodeTreeRes).toList() :
                        new ArrayList<>())
                .build();
    }

//    @Override
//    public NodeTreeRes updateNode(Long id, NodeUpdateReq req) {
//        Node node = nodeRepo.findById(id)
//                .orElseThrow(() -> new RuntimeException("Node not found"));
//
//        if (req.getTitle() != null) node.setTitle(req.getTitle());
//        if (req.getWeight() != null) node.setWeight(req.getWeight());
//        if (req.getDeadline() != null) node.setDeadline(req.getDeadline());
//        if (req.getActionable() != null) node.setActionable(req.getActionable());
//
//        if(node.getActionable() != null && node.getActionable()) {
//            if (req.getCompleted() != null) {
//                node.setCompleted(req.getCompleted());
//                node.setProgress(node.getCompleted() ? 100.0 :
//                        (req.getProgress() != null ? req.getProgress() : node.getProgress()));
//            }
//        }
//
//        Node savedNode = nodeRepo.save(node);
//
//        if(node.getParent() != null) {
//            updateParentProgress(node.getParent());
//        }
//
//        return modelMapper.map(savedNode, NodeTreeRes.class);
//    }

    @Override
    @Transactional
    public NodeTreeRes updateNode(Long id, NodeUpdateReq req, String username) {
        // 1. Tìm User (owner)
        User owner = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2. Tìm Node mục tiêu
        Node node = nodeRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Node not found"));

        // Kiểm tra quyền sở hữu bằng cách so sánh owner của node với user đang đăng nhập
        if (!node.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Unauthorized: Node does not belong to you");
        }

        Node oldParent = node.getParent();
        boolean parentChanged = false;

        // 3. Logic đổi cha
        if (req.getParentId() != null) {
            if (req.getParentId().equals(id)) {
                throw new RuntimeException("Cannot be parent of itself");
            }

            if (oldParent == null || !oldParent.getId().equals(req.getParentId())) {
                Node newParent = nodeRepo.findById(req.getParentId())
                        .orElseThrow(() -> new RuntimeException("New parent not found"));

                // Ép quyền: Cha mới cũng phải của thằng này
                if (!newParent.getOwner().getId().equals(owner.getId())) {
                    throw new RuntimeException("Unauthorized: New parent does not belong to you");
                }

                node.setParent(newParent);
                newParent.setActionable(false); // Có con thì hết làm lá
                nodeRepo.save(newParent);
                parentChanged = true;
            }
        }

        // 4. Cập nhật các trường cơ bản
        if (req.getTitle() != null) node.setTitle(req.getTitle());
        if (req.getWeight() != null) node.setWeight(req.getWeight());
        if (req.getDeadline() != null) node.setDeadline(req.getDeadline());

        // 5. Cập nhật completed
        if (req.getCompleted() != null) {
            // Dùng luôn list children của entity để check, đúng chuẩn OOP của ông
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                throw new RuntimeException("Phải hoàn thành các con trước");
            }
            node.setCompleted(req.getCompleted());
            node.setProgress(req.getCompleted() ? 100.0 : 0.0);
        }

        Node savedNode = nodeRepo.save(node);

        // 6. Cập nhật Progress toàn cây
        if (savedNode.getParent() != null) {
            updateParentProgress(savedNode.getParent());
        }

        if (parentChanged && oldParent != null) {
            // Loại bỏ node khỏi list con của cha cũ trong bộ nhớ để updateParentProgress tính đúng
            if (oldParent.getChildren() != null) {
                oldParent.getChildren().remove(node);
            }

            updateParentProgress(oldParent);

            // Nếu cha cũ hết con thì trả lại thành node lá
            if (oldParent.getChildren() == null || oldParent.getChildren().isEmpty()) {
                oldParent.setActionable(true);
                nodeRepo.save(oldParent);
            }
        }

        return mapToNodeTreeRes(savedNode);
    }

    @Override
    public List<Node> getNodesByUser(Long userId) {
        return nodeRepo.findByOwner(new User(userId));
    }

    @Override
    public List<Node> getRootNodes(Long userId) {
        return nodeRepo.findByOwnerAndParentIsNull(new User(userId));
    }
}
