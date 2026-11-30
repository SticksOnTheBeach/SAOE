package fr.iutinfo.seatingplan.student.group;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    public record GroupResponse(String code, String promo) {}

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    // tous les groupes et la promotion de chacun : le front en déduit les groupes proposés pour une promotion
    @GetMapping
    public List<GroupResponse> all() {
        return groupService.findAll().stream()
                .map(group -> new GroupResponse(group.getName(), group.getPromo().getName()))
                .toList();
    }
}
