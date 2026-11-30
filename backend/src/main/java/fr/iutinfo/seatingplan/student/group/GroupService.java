package fr.iutinfo.seatingplan.student.group;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import fr.iutinfo.seatingplan.promo.Promo;
import fr.iutinfo.seatingplan.student.StudentRepository;

/**
 * Toutes les règles des groupes sont ici : les contrôleurs ne font que les appeler.
 *
 * 1. un groupe appartient à UNE seule promotion : celle qui l'a créé, et il y reste
 *    jusqu'à sa suppression (ou celle de la promotion) ;
 * 2. un nom de groupe libre est créé dans la promotion qui le demande ;
 * 3. un nom déjà pris par une autre promotion est refusé (409) ;
 * 4. le nom est libre (50 caractères maximum) et unique dans toute l'application,
 *    comparé sans tenir compte de la casse.
 */
@Service
public class GroupService {

    private final StudentGroupRepository groupRepository;
    private final StudentRepository studentRepository;

    public GroupService(StudentGroupRepository groupRepository, StudentRepository studentRepository) {
        this.groupRepository = groupRepository;
        this.studentRepository = studentRepository;
    }

    /** La promotion à laquelle ce nom de groupe est rattaché, vide si le nom est libre. */
    public Optional<Promo> ownerOf(String name) {
        return groupRepository.findByNameIgnoreCase(clean(name)).map(StudentGroup::getPromo);
    }

    /**
     * Le groupe de cette promotion portant ce nom : il est retrouvé s'il existe déjà dans la promotion,
     * créé si le nom est libre, refusé (409) s'il appartient à une autre promotion.
     */
    public StudentGroup attach(Promo promo, String name) {
        String cleaned = clean(name);
        Optional<StudentGroup> existing = groupRepository.findByNameIgnoreCase(cleaned);
        if (existing.isPresent()) {
            StudentGroup group = existing.get();
            if (!belongsTo(group, promo)) {
                throw takenBy(group);
            }
            return group;
        }
        StudentGroup created = groupRepository.save(new StudentGroup(cleaned, promo));
        promo.addGroup(created);
        return created;
    }

    /** Crée un groupe dans cette promotion : 409 si le nom est déjà utilisé, où que ce soit. */
    public StudentGroup create(Promo promo, String name) {
        String cleaned = clean(name);
        Optional<StudentGroup> existing = groupRepository.findByNameIgnoreCase(cleaned);
        if (existing.isPresent()) {
            throw takenBy(existing.get());
        }
        StudentGroup created = groupRepository.save(new StudentGroup(cleaned, promo));
        promo.addGroup(created);
        return created;
    }

    /** Renomme un groupe de cette promotion ; ses étudiants le gardent. 409 si le nouveau nom est pris. */
    public StudentGroup rename(Promo promo, String name, String newName) {
        StudentGroup group = find(promo, name);
        String cleaned = clean(newName);
        if (groupRepository.existsByNameIgnoreCaseAndIdNot(cleaned, group.getId())) {
            throw takenBy(groupRepository.findByNameIgnoreCase(cleaned).orElseThrow());
        }
        group.setName(cleaned);
        return groupRepository.save(group);
    }

    /**
     * Supprime un groupe de cette promotion : son nom redevient libre pour n'importe quelle promotion.
     * 409 si le groupe a des étudiants, sauf withStudents : ils sont alors supprimés avec lui.
     */
    public void delete(Promo promo, String name, boolean withStudents) {
        StudentGroup group = find(promo, name);
        long studentCount = studentRepository.countByGroupId(group.getId());
        if (studentCount > 0) {
            if (!withStudents) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Le groupe " + group.getName() + " contient "
                        + studentCount + " étudiant(s) : confirmez la suppression pour les supprimer avec lui");
            }
            studentRepository.deleteByGroupId(group.getId());
        }
        promo.removeGroup(group);
        groupRepository.delete(group);
    }

    /** Le groupe de cette promotion portant ce nom : 404 s'il n'existe pas ou s'il est à une autre promotion. */
    public StudentGroup find(Promo promo, String name) {
        return groupRepository.findByPromoIdAndNameIgnoreCase(promo.getId(), clean(name))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "La promotion " + promo.getName() + " n'a pas de groupe nommé " + name));
    }

    /** Tous les groupes, toutes promotions confondues. */
    public List<StudentGroup> findAll() {
        return groupRepository.findAll();
    }

    // un nom de groupe : obligatoire, sans espaces autour, 50 caractères maximum
    private static String clean(String name) {
        String cleaned = (name == null) ? "" : name.trim();
        if (cleaned.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom du groupe est obligatoire");
        }
        if (cleaned.length() > StudentGroup.NAME_MAX_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le nom du groupe fait au plus " + StudentGroup.NAME_MAX_LENGTH + " caractères");
        }
        return cleaned;
    }

    // la promotion est toujours enregistrée avant qu'on lui rattache un groupe : son id est connu
    private static boolean belongsTo(StudentGroup group, Promo promo) {
        Long promoId = promo.getId();
        return promoId != null && Objects.equals(group.getPromo().getId(), promoId);
    }

    private static ResponseStatusException takenBy(StudentGroup group) {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Le groupe " + group.getName()
                + " appartient déjà à la promotion " + group.getPromo().getName());
    }
}
