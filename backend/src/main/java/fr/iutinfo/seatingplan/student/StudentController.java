package fr.iutinfo.seatingplan.student;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import fr.iutinfo.seatingplan.promo.Promo;
import fr.iutinfo.seatingplan.promo.PromoRepository;
import fr.iutinfo.seatingplan.student.Exception.StudentNotFoundException;
import fr.iutinfo.seatingplan.student.group.GroupService;
import fr.iutinfo.seatingplan.student.group.StudentGroup;
import fr.iutinfo.seatingplan.student.particularity.Particularity;
import fr.iutinfo.seatingplan.student.particularity.ParticularityRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/students")
public class StudentController {

	private static final int PROMO_NAME_MAX_LENGTH = 50;

	private StudentRepository studentRepository;
	private PromoRepository promoRepository;
	private ParticularityRepository particularityRepository;
	private GroupService groupService;


	StudentController(StudentRepository repository, PromoRepository promoRepository,
					  ParticularityRepository particularityRepository, GroupService groupService){

		this.studentRepository = repository;
		this.promoRepository = promoRepository;
		this.particularityRepository = particularityRepository;
		this.groupService = groupService;
	}


	@GetMapping()
	public List<Student> all(){
		return studentRepository.findAll();
	}

	@GetMapping("/{id}")
	public Student one(@PathVariable String id) {
		return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
	}


	// ce que le front envoie pour modifier un étudiant : les particularités sont désignées par leur id,
	// et le groupe par son nom (libre : il est créé dans la promo de l'étudiant s'il n'existe nulle part)
	public record StudentUpdateRequest(@NotBlank String firstName,
									   @NotBlank String lastName,
									   @NotBlank @Size(max = StudentGroup.NAME_MAX_LENGTH) String groupName,
									   List<String> particularityIds) {}

	// PUT sur un id inconnu : 404 (on ne crée pas d'étudiant par un PUT)
	@PutMapping("/{id}")
	@Transactional
	public Student replaceStudent(@Valid @RequestBody StudentUpdateRequest request, @PathVariable String id) {

		Student student = studentRepository.findById(id)
				.orElseThrow(() -> new StudentNotFoundException(id));

		List<String> ids = (request.particularityIds() == null) ? List.of() : request.particularityIds().stream().distinct().toList();
		List<Particularity> particularities = particularityRepository.findAllById(ids);
		if (particularities.size() != ids.size()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une des particularités demandées n'existe pas");
		}

		// un groupe appartient à une promo : sans promo, on ne sait pas à qui rattacher celui de l'étudiant
		if (student.getPromo() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"L'étudiant " + id + " n'a pas de promotion : impossible de lui donner un groupe");
		}

		student.setFirstName(request.firstName().trim());
		student.setLastName(request.lastName().trim());
		// retrouve le groupe dans la promo de l'étudiant, le crée s'il est libre, refuse (409) s'il est à une autre promo
		student.setGroup(groupService.attach(student.getPromo(), request.groupName()));
		student.setParticularities(particularities);
		return studentRepository.save(student);
	}

	@GetMapping("/firstName/{firstName}")
	public List<Student> findStudentByFirstName(@PathVariable String firstName){
		return studentRepository.findByFirstName(firstName);
	}


	@GetMapping("/lastName/{lastName}")
	public List<Student> findStudentByLastName(@PathVariable String lastName){
		return studentRepository.findByLastNameIgnoreCase(lastName);
	}



	@DeleteMapping("/{id}")
	void deleteStudent(@PathVariable String id) {
		studentRepository.deleteById(id);
	  }


	// une ligne du CSV, déjà lue et validée
	private record CsvRow(String firstName, String lastName, String groupName, String promoName, List<Particularity> particularities) {}
	
	// méthod ebaaaaaaad longue mais en gros j'explique dans les commentaires
	// import csv des étudiants
	// Format du client : Prénom;Nom;Groupe;Promotion;Particularité 1;Particularité 2 (autant de particularités que de colonnes)
	// La promotion est dans le fichier : on la retrouve par son nom, ou on la crée.
	// Le groupe aussi : il est créé dans la promotion de la ligne s'il n'existe nulle part, et refusé s'il est à une autre promotion.
	// Les particularités sont retrouvées par leur libellé dans la table particularity : en ajouter une ne change pas ce code.
	@PostMapping("/import")
	@Transactional
	public List<Student> importCsv(@RequestParam("file") MultipartFile file) throws IOException {

		String content = decode(file.getBytes());
		String[] lines = content.split("\\R", -1);
		List<Particularity> knownParticularities = particularityRepository.findAll();

		// 1. tout lire et valider avant d'écrire quoi que ce soit en base : une erreur ne laisse rien derrière elle
		List<CsvRow> rows = new ArrayList<>();
		// le nom de promo déjà rencontré pour chaque groupe du fichier : un groupe ne peut pas servir à deux promos
		Map<String, String> promoByGroup = new HashMap<>();
		for (int i = 1; i < lines.length; i++) { // lines[0] = l'en-tête, on la saute
			String line = lines[i];
			if (line.isBlank()) {
				continue; // lignes vides ignorées
			}
			int numeroLigne = i + 1;

			// split avec -1 sinon java jette les colonnes vides de la fin ("a;b;c;d;;" perdrait les dernières)
			String[] columns = line.split(";", -1);
			if (columns.length < 4) {
				throw new InvalidCsvException("Ligne " + numeroLigne + " : au moins 4 colonnes attendues (Prénom;Nom;Groupe;Promotion), "
						+ columns.length + " trouvées");
			}

			String firstName = columns[0].trim();
			String lastName = columns[1].trim();
			String groupName = columns[2].trim();
			String promoName = columns[3].trim();

			if (firstName.isEmpty() || lastName.isEmpty()) {
				throw new InvalidCsvException("Ligne " + numeroLigne + " : le prénom et le nom sont obligatoires");
			}
			if (groupName.isEmpty() || groupName.length() > StudentGroup.NAME_MAX_LENGTH) {
				throw new InvalidCsvException("Ligne " + numeroLigne + " : le groupe est obligatoire ("
						+ StudentGroup.NAME_MAX_LENGTH + " caractères maximum)");
			}
			if (promoName.isEmpty() || promoName.length() > PROMO_NAME_MAX_LENGTH) {
				throw new InvalidCsvException("Ligne " + numeroLigne + " : la promotion est obligatoire (" + PROMO_NAME_MAX_LENGTH + " caractères maximum)");
			}

			// le groupe appartient à une seule promo : celle qui l'a créé, ou celle qui l'utilise déjà dans ce fichier
			String groupKey = groupName.toLowerCase(Locale.ROOT);
			String expectedPromo = promoByGroup.putIfAbsent(groupKey, promoName);
			if (expectedPromo != null && !expectedPromo.equalsIgnoreCase(promoName)) {
				throw new InvalidCsvException("Ligne " + numeroLigne + " : le groupe " + groupName
						+ " est utilisé pour la promotion " + promoName + " alors qu'il l'est déjà pour " + expectedPromo + " dans ce fichier");
			}
			Optional<Promo> owner = groupService.ownerOf(groupName);
			if (owner.isPresent() && !owner.get().getName().equalsIgnoreCase(promoName)) {
				throw new InvalidCsvException("Ligne " + numeroLigne + " : le groupe " + groupName
						+ " appartient déjà à la promotion " + owner.get().getName());
			}

			// les colonnes suivantes sont des particularités ; une cellule vide est ignorée
			List<Particularity> particularities = new ArrayList<>();
			for (int j = 4; j < columns.length; j++) {
				String cell = columns[j].trim();
				if (cell.isEmpty()) {
					continue;
				}
				Particularity found = knownParticularities.stream()
						.filter(p -> p.matches(cell))
						.findFirst()
						.orElseThrow(() -> new InvalidCsvException("Ligne " + numeroLigne + " : particularité inconnue '" + cell + "'"));
				particularities.add(found);
			}

			rows.add(new CsvRow(firstName, lastName, groupName, promoName, particularities));
		}

		if (rows.isEmpty()) {
			throw new InvalidCsvException("Le fichier ne contient aucun étudiant");
		}

		// 2. tout est valide : on retrouve (ou on crée) chaque promotion et chaque groupe une seule fois, puis on crée les étudiants
		Map<String, Promo> promos = new HashMap<>();
		Map<String, StudentGroup> groups = new HashMap<>();
		List<Student> students = new ArrayList<>();
		for (CsvRow row : rows) {
			Promo promo = promos.computeIfAbsent(row.promoName().toLowerCase(Locale.ROOT),
					key -> promoRepository.findByNameIgnoreCase(row.promoName())
							.orElseGet(() -> promoRepository.save(new Promo(row.promoName()))));
			StudentGroup group = groups.computeIfAbsent(row.groupName().toLowerCase(Locale.ROOT),
					key -> groupService.attach(promo, row.groupName()));
			students.add(new Student(row.firstName(), row.lastName(), group, row.particularities(), promo));
		}

		// 3. enregistrer
		return studentRepository.saveAll(students);
	}
	// Méthode que j'ai récupéré sur internet par ce que j'ai rien compris
	// Excel sous Windows enregistre souvent en Windows-1252 : on essaie l'UTF-8 strict, sinon on retombe dessus.
	private static String decode(byte[] bytes) {
		String text;
		try {
			text = StandardCharsets.UTF_8.newDecoder()
					.onMalformedInput(CodingErrorAction.REPORT)
					.onUnmappableCharacter(CodingErrorAction.REPORT)
					.decode(ByteBuffer.wrap(bytes))
					.toString();
		} catch (CharacterCodingException e) {
			text = new String(bytes, Charset.forName("windows-1252"));
		}
		// le BOM que mettent certains éditeurs en début de fichier
		return text.startsWith("﻿") ? text.substring(1) : text;
	}
}
