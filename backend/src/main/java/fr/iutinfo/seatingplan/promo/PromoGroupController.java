package fr.iutinfo.seatingplan.promo;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.iutinfo.seatingplan.student.group.GroupService;
import fr.iutinfo.seatingplan.student.group.StudentGroup;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Les groupes d'une promotion. Toutes les règles sont dans GroupService :
 * ce contrôleur ne fait que retrouver la promotion et renvoyer la liste à jour de ses noms de groupes.
 */
@RestController
@RequestMapping("/api/promos/{id}/group")
public class PromoGroupController {

	public record GroupNameRequest(@NotBlank @Size(max = StudentGroup.NAME_MAX_LENGTH) String name) {}

	private final PromoRepository promoRepository;
	private final GroupService groupService;

	public PromoGroupController(PromoRepository promoRepository, GroupService groupService) {
		this.promoRepository = promoRepository;
		this.groupService = groupService;
	}

	// les noms des groupes de la promotion, qu'ils aient des étudiants ou non
	@GetMapping
	public List<String> all(@PathVariable Long id) {
		return promo(id).getGroupNames();
	}

	// 409 si le nom est déjà utilisé, par cette promotion ou par une autre
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Transactional
	public List<String> create(@PathVariable Long id, @Valid @RequestBody GroupNameRequest request) {
		Promo promo = promo(id);
		groupService.create(promo, request.name());
		return promo.getGroupNames();
	}

	// renommer un groupe : ses étudiants le gardent
	@PutMapping("/{name}")
	@Transactional
	public List<String> rename(@PathVariable Long id, @PathVariable String name, @Valid @RequestBody GroupNameRequest request) {
		Promo promo = promo(id);
		groupService.rename(promo, name, request.name());
		return promo.getGroupNames();
	}

	// 409 si le groupe a des étudiants, sauf withStudents=true : ils sont alors supprimés avec lui
	@DeleteMapping("/{name}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Transactional
	public void delete(@PathVariable Long id, @PathVariable String name,
					   @RequestParam(defaultValue = "false") boolean withStudents) {
		groupService.delete(promo(id), name, withStudents);
	}

	private Promo promo(Long id) {
		return promoRepository.findById(id).orElseThrow(() -> new PromoNotFoundException(id));
	}
}
