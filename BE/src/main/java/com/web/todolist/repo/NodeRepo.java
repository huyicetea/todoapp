package com.web.todolist.repo;

import com.web.todolist.entity.Node;
import com.web.todolist.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NodeRepo extends JpaRepository<Node, Long> {
    List<Node> findByOwner(User owner);

    List<Node> findByOwnerAndParentIsNull(User owner);

    List<Node> findByOwner_UsernameAndParentIsNull(String username);

}
