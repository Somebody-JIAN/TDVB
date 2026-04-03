package cn.tdvb.repository;

import cn.tdvb.entity.TodoItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TodoRepository extends JpaRepository<TodoItem, Long> {

    List<TodoItem> findAllByUserIdOrderByIdAsc(Long userId);

    Optional<TodoItem> findByIdAndUserId(Long id, Long userId);
}
