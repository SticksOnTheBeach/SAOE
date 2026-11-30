package fr.iutinfo.seatingplan.student.group;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentGroupRepository extends JpaRepository<StudentGroup, Long> {

    // le nom d'un groupe est unique dans toute l'application, sans tenir compte de la casse
    Optional<StudentGroup> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);

    // pour renommer un groupe : le nom doit être libre, sans compter le groupe lui-même
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<StudentGroup> findByPromoId(Long promoId);
    Optional<StudentGroup> findByPromoIdAndNameIgnoreCase(Long promoId, String name);
}
