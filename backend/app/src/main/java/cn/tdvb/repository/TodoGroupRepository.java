package cn.tdvb.repository;

import cn.tdvb.entity.TodoGroup;
import cn.tdvb.entity.TodoGroupStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TodoGroupRepository extends JpaRepository<TodoGroup, Long> {

    List<TodoGroup> findAllByStatusNotOrderByIdDesc(TodoGroupStatus status);
}
