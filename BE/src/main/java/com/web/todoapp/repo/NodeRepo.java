package com.web.todoapp.repo;

import com.web.todoapp.entity.Node;
import com.web.todoapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NodeRepo extends JpaRepository<Node, Long> {
    List<Node> findByOwner(User owner);

    List<Node> findByOwnerAndParentIsNull(User owner);

    List<Node> findByOwner_UsernameAndParentIsNull(String username);

}
