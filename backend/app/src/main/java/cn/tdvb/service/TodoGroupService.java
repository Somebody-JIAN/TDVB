package cn.tdvb.service;

import cn.tdvb.entity.TodoGroup;
import cn.tdvb.entity.TodoGroupStatus;
import cn.tdvb.model.TodoGroupDTO;
import cn.tdvb.repository.TodoGroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TodoGroupService {

    private final TodoGroupRepository todoGroupRepository;

    public TodoGroupService(TodoGroupRepository todoGroupRepository) {
        this.todoGroupRepository = todoGroupRepository;
    }

    @Transactional(readOnly = true)
    public List<TodoGroupDTO> listOpenGroups() {
        return todoGroupRepository.findAllByStatusNotOrderByIdDesc(TodoGroupStatus.COMPLETED)
            .stream()
            .map(this::toModel)
            .toList();
    }

    @Transactional
    public TodoGroupDTO create(String name, String description, String operator) {
        TodoGroup group = new TodoGroup();
        group.setName(name);
        group.setDescription(description);
        group.setStatus(TodoGroupStatus.ACTIVE);
        group.setCreateUser(operator);
        group.setUpdateUser(operator);
        return toModel(todoGroupRepository.save(group));
    }

    private TodoGroupDTO toModel(TodoGroup entity) {
        return new TodoGroupDTO(
            entity.getId(),
            entity.getName(),
            entity.getDescription(),
            entity.getStatus(),
            entity.getCloseUser()
        );
    }
}
