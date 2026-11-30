package fr.iutinfo.seatingplan.promo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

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
import org.springframework.web.server.ResponseStatusException;

import fr.iutinfo.seatingplan.student.Student;
import fr.iutinfo.seatingplan.student.StudentRepository;
import fr.iutinfo.seatingplan.student.group.GroupService;
import fr.iutinfo.seatingplan.student.group.StudentGroup;
import fr.iutinfo.seatingplan.student.particularity.Particularity;
import fr.iutinfo.seatingplan.student.particularity.ParticularityRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/promos")
public class PromoController {

	private static final int PROMO_NAME_MAX_LENGTH = 50;

	private PromoRepository promoRepository;
	private StudentRepository studentRepository;
	private ParticularityRepository particularityRepository;
	private GroupService groupService;

	// ce que le front envoie pour enregistrer une promo : son nom, ses groupes et ses étudiants.
	// id null (ou vide) = nouvel étudiant ; les particularités sont désignées par leur id, comme pour PUT /api/students/{id}
	public record PromoStudentRequest(String id, @NotBlank String firstName, @NotBlank String lastName,
									  @NotBlank @Size(max = StudentGroup.NAME_MAX_LENGTH) String groupName,
									  List<@NotBlank String> particularityIds) {}

	// groups : des groupes de la promo qui n'ont (pas encore) d'étudiant ; ceux des étudiants sont rattachés tout seuls
	public record PromoSaveRequest(@NotBlank @Size(max = PROMO_NAME_MAX_LENGTH) String name,
								   List<@NotBlank @Size(max = StudentGroup.NAME_MAX_LENGTH) String> groups,
								   @Valid List<@NotNull PromoStudentRequest> students) {}

	// la promo enregistrée et TOUS ses étudiants (pas seulement ceux envoyés), pour que le front se remette à jour
	public record PromoWithStudentsResponse(Promo promo, List<Student> students) {}

	public PromoController(PromoRepository promoRepository, StudentRepository studentRepository,
						   ParticularityRepository particularityRepository, GroupService groupService) {
		this.promoRepository = promoRepository;
		this.studentRepository = studentRepository;
		this.particularityRepository = particularityRepository;
		this.groupService = groupService;
	}
	
	@GetMapping()
	public List<Promo> all(){
		return promoRepository.findAll();
	}
	
	@GetMapping("/{id}")
	public Promo one(@PathVariable Long id) {
		return promoRepository.findById(id).orElseThrow(() -> new PromoNotFoundException(id));
	}
	
	@GetMapping("/{id}/students")
	public List<Student> studentsParPromo(@PathVariable Long id){
		promoRepository.findById(id).orElseThrow(() -> new PromoNotFoundException(id));		
		return studentRepository.findByPromoId(id);
	}
	
	
	// supprimer une promo supprime ses groupes (CascadeType.REMOVE) : leurs noms redeviennent libres
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Transactional
	public void deletePromo(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean withStudents) {
	    if (!promoRepository.existsById(id)) {
	        throw new PromoNotFoundException(id);
	    }
	    String promoName = promoRepository.findNameById(id).orElseThrow(() -> new PromoNotFoundException(id));
	    long studentCount = studentRepository.countByPromoId(id);
	    if (studentCount > 0) {
	        if (!withStudents) {
	            throw new ResponseStatusException(HttpStatus.CONFLICT, "La promotion" + promoName + "contient " + studentCount + " étudiant(s) : confirmez la suppression pour les supprimer avec elle");
	        }
	        studentRepository.deleteByPromoId(id);
	    }
	    promoRepository.deleteById(id);
	}
	
	// permet de vider une promo de ses étudiants (ses groupes restent les siens)
	@DeleteMapping("/{id}/students")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Transactional
	public void emptyPromo(@PathVariable Long id) {
	    Promo promo = promoRepository.findById(id).orElseThrow(() -> new PromoNotFoundException(id));
	    if (studentRepository.countByPromoId(id) == 0) {
	        throw new ResponseStatusException(HttpStatus.CONFLICT,"La promotion " + promo.getName() + " est déjà vide");
	    }
	    studentRepository.deleteByPromoId(id);
	}
	

	/**
	 * Crée une promo, avec ses groupes et ses étudiants s'il y en a dans la requête.
	 * 409 si une promo porte déjà ce nom (sans tenir compte de la casse).
	 */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Transactional
	public PromoWithStudentsResponse create(@Valid @RequestBody PromoSaveRequest request) {
	    String name = request.name().trim();
	    if (promoRepository.existsByNameIgnoreCase(name)) {
	        throw new ResponseStatusException(HttpStatus.CONFLICT, "Une promotion nommée " + name + " existe déjà");
	    }
	    // la promo est enregistrée d'abord : un groupe ne peut être rattaché qu'à une promo qui a un id
	    return save(promoRepository.save(new Promo(name)), request);
	}


	/**
	 * Enregistre une promo : la renomme, rattache ses groupes, met à jour les étudiants envoyés avec un id
	 * et crée ceux envoyés sans id. Les groupes et les étudiants absents de la requête ne sont pas touchés
	 * (la suppression passe par les routes DELETE).
	 */
	@PutMapping("/{id}")
	@Transactional
	public PromoWithStudentsResponse update(@PathVariable Long id, @Valid @RequestBody PromoSaveRequest request) {
		Promo promo = promoRepository.findById(id).orElseThrow(() -> new PromoNotFoundException(id));

		String name = request.name().trim();
		if (promoRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Une promotion nommée " + name + " existe déjà");
		}
		// le nom de la promo n'a aucun lien avec ceux de ses groupes : la renommer ne les touche pas
		promo.setName(name);
		return save(promoRepository.save(promo), request);
	}

	/**
	 * Le travail commun au POST et au PUT, dans la transaction du contrôleur :
	 * tout est vérifié avant d'écrire quoi que ce soit, et un groupe refusé (409) annule tout l'enregistrement.
	 */
	private PromoWithStudentsResponse save(Promo promo, PromoSaveRequest request) {
		List<PromoStudentRequest> rows = (request.students() == null) ? List.of() : request.students();
		Map<String, Student> current = studentRepository.findByPromoId(promo.getId()).stream()
				.collect(Collectors.toMap(Student::getId, Function.identity()));

		// 1. on vérifie les étudiants envoyés avant de modifier quoi que ce soit
		Set<String> sentIds = new HashSet<>();
		Set<String> particularityIds = new HashSet<>();
		for (PromoStudentRequest row : rows) {
			if (hasId(row)) {
				if (!current.containsKey(row.id())) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'étudiant " + row.id() + " n'appartient pas à la promotion " + promo.getName());
				}
				if (!sentIds.add(row.id())) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'étudiant " + row.id() + " est présent plusieurs fois dans la liste");
				}
			}
			if (row.particularityIds() != null) {
				particularityIds.addAll(row.particularityIds());
			}
		}

		Map<String, Particularity> particularities = particularityRepository.findAllById(particularityIds).stream()
				.collect(Collectors.toMap(Particularity::getId, Function.identity()));
		if (particularities.size() != particularityIds.size()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une des particularités demandées n'existe pas");
		}

		// 2. les groupes : retrouvés dans la promo, créés s'ils sont libres, refusés (409) s'ils sont à une autre promo
		List<String> declaredGroups = (request.groups() == null) ? List.of() : request.groups();
		for (String groupName : declaredGroups) {
			groupService.attach(promo, groupName);
		}

		// 3. les étudiants
		List<Student> toSave = new ArrayList<>();
		for (PromoStudentRequest row : rows) {
			StudentGroup group = groupService.attach(promo, row.groupName());
			List<Particularity> wanted = (row.particularityIds() == null) ? List.of()
					: row.particularityIds().stream().distinct().map(particularities::get).toList();
			if (hasId(row)) {
				Student student = current.get(row.id());
				student.setFirstName(row.firstName().trim());
				student.setLastName(row.lastName().trim());
				student.setGroup(group);
				student.setParticularities(wanted);
				toSave.add(student);
			} else {
				toSave.add(new Student(row.firstName().trim(), row.lastName().trim(), group, wanted, promo));
			}
		}
		studentRepository.saveAll(toSave);

		return new PromoWithStudentsResponse(promo, studentRepository.findByPromoId(promo.getId()));
	}

	private static boolean hasId(PromoStudentRequest row) {
		return row.id() != null && !row.id().isBlank();
	}
}
