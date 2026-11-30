package fr.iutinfo.seatingplan.promo;

import java.util.ArrayList;
import java.util.HashMap;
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
import fr.iutinfo.seatingplan.student.group.Group;
import fr.iutinfo.seatingplan.student.particularity.Particularity;
import fr.iutinfo.seatingplan.student.particularity.ParticularityRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/promos")
public class PromoController {

	
	
	private PromoRepository promoRepository;
	private StudentRepository studentRepository;
	private ParticularityRepository particularityRepository;
	
	public record PromoCreateRequest(@NotBlank @Size(max = 50) String name) {}


	// ce que le front envoie pour enregistrer une promo : son nom et ses étudiants.
	// id null (ou vide) = nouvel étudiant ; les particularités sont désignées par leur id, comme pour PUT /api/students/{id}
	public record PromoStudentRequest(String id, @NotBlank String firstName, @NotBlank String lastName, @NotNull Group groupName, List<@NotBlank String> particularityIds) {}

	public record PromoUpdateRequest(@NotBlank @Size(max = 50) String name, @Valid List<@NotNull PromoStudentRequest> students) {}

	// la promo enregistrée et TOUS ses étudiants (pas seulement ceux envoyés), pour que le front se remette à jour
	public record PromoWithStudentsResponse(Promo promo, List<Student> students) {}

	public PromoController(PromoRepository promoRepository, StudentRepository studentRepository, ParticularityRepository particularityRepository) {
		this.promoRepository = promoRepository;
		this.studentRepository = studentRepository;
		this.particularityRepository = particularityRepository;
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
	
	
	@GetMapping("/{id}/group")
	public List<Group> groupsOfPromo(@PathVariable Long id) {
		Promo promo = promoRepository.findById(id).orElseThrow(() -> new PromoNotFoundException(id));
		return Group.of(promo.getName());
	}
	
	
	/* MÉTHODE PERMETTANT DE SUPPRIMER UNE PROMO MAIS PAS DE LA VIDER, SI LA PROMO CONTIENT DES ELÈVES CETTE DERNIÈRE NE PEUT ÊTRE SUPPRIMÉE
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deletePromo(@PathVariable Long id) {
	    if (!promoRepository.existsById(id)) {
	        throw new PromoNotFoundException(id);
	    }
	    long studentCount = studentRepository.countByPromoId(id);
	    if (studentCount > 0) {
	        throw new ResponseStatusException(HttpStatus.CONFLICT, "Impossible de supprimer cette promo : elle contient " + studentCount + " étudiant(s)");
	    }
	    promoRepository.deleteById(id);
	}*/
	
	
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
	
	// permet de vider une promo de ses étudiants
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
	

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Promo create(@Valid @RequestBody PromoCreateRequest request) {
	    String name = request.name().trim();
	    if (promoRepository.existsByNameIgnoreCase(name)) {
	        throw new ResponseStatusException(HttpStatus.CONFLICT, "Une promotion nommée " + name + " existe déjà");
	    }
	    return promoRepository.save(new Promo(name));
	}


	/**
	 * Enregistre une promo : renomme la promo, met à jour les étudiants envoyés avec un id et crée ceux envoyés sans id.
	 * Les étudiants absents de la liste ne sont pas touchés (la suppression passe par les routes DELETE).
	 * Tout est vérifié avant d'écrire quoi que ce soit : si une ligne est invalide, rien n'est enregistré.
	 */
	@PutMapping("/{id}")
	@Transactional
	public PromoWithStudentsResponse update(@PathVariable Long id, @Valid @RequestBody PromoUpdateRequest request) {
		Promo promo = promoRepository.findById(id).orElseThrow(() -> new PromoNotFoundException(id));

		String name = request.name().trim();
		if (promoRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Une promotion nommée " + name + " existe déjà");
		}

		List<PromoStudentRequest> rows = (request.students() == null) ? List.of() : request.students();
		Map<String, Student> current = studentRepository.findByPromoId(id).stream()
				.collect(Collectors.toMap(Student::getId, Function.identity()));

		// 1. on vérifie tout avant de modifier quoi que ce soit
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

		// un groupe n'existe que dans sa promotion (G4A seulement en BUT2) : on vérifie les groupes envoyés,
		// mais aussi ceux des étudiants non envoyés, car renommer la promo peut les rendre invalides
		Map<String, Group> finalGroups = new HashMap<>();
		for (Student student : current.values()) {
			finalGroups.put(student.getId(), student.getGroupName());
		}
		for (PromoStudentRequest row : rows) {
			if (hasId(row)) {
				finalGroups.put(row.id(), row.groupName());
			} else if (!row.groupName().belongsTo(name)) {
				throw wrongGroup(row.groupName(), name);
			}
		}
		for (Group group : finalGroups.values()) {
			if (group != null && !group.belongsTo(name)) {
				throw wrongGroup(group, name);
			}
		}

		// 2. tout est valide : on écrit
		promo.setName(name);
		promoRepository.save(promo);

		List<Student> toSave = new ArrayList<>();
		for (PromoStudentRequest row : rows) {
			List<Particularity> wanted = (row.particularityIds() == null) ? List.of()
					: row.particularityIds().stream().distinct().map(particularities::get).toList();
			if (hasId(row)) {
				Student student = current.get(row.id());
				student.setFirstName(row.firstName().trim());
				student.setLastName(row.lastName().trim());
				student.setGroupName(row.groupName());
				student.setParticularities(wanted);
				toSave.add(student);
			} else {
				toSave.add(new Student(row.firstName().trim(), row.lastName().trim(), row.groupName(), wanted, promo));
			}
		}
		studentRepository.saveAll(toSave);

		return new PromoWithStudentsResponse(promo, studentRepository.findByPromoId(id));
	}

	private static boolean hasId(PromoStudentRequest row) {
		return row.id() != null && !row.id().isBlank();
	}

	private static ResponseStatusException wrongGroup(Group group, String promoName) {
		return new ResponseStatusException(HttpStatus.BAD_REQUEST,
				"Le groupe " + group + " n'appartient pas à la promotion " + promoName);
	}
}
