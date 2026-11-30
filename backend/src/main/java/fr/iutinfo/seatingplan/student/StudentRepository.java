package fr.iutinfo.seatingplan.student;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, String> {
	List<Student> findByPromoId(Long promoId);
	List<Student> findByLastNameIgnoreCase(String lastName);
	List<Student> findByFirstName(String firstName);
	long countByPromoId(Long promoId);
	void deleteByPromoId(Long promoId);

	// les étudiants d'un groupe : pour savoir si on peut le supprimer, et pour les supprimer avec lui
	long countByGroupId(Long groupId);
	void deleteByGroupId(Long groupId);
}
