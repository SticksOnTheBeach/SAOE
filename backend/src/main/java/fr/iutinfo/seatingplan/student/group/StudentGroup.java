package fr.iutinfo.seatingplan.student.group;

import com.fasterxml.jackson.annotation.JsonIgnore;

import fr.iutinfo.seatingplan.promo.Promo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Un groupe d'étudiants (G1A, TD3, "Groupe du matin"...), rattaché à une seule promotion.
 * C'est une donnée et non un enum : le client nomme ses groupes comme il veut, et renommer
 * une promotion ne touche pas ses groupes.
 * Le nom est unique dans toute l'application : un groupe appartient à la promotion qui l'a créé
 * et y reste jusqu'à sa suppression (ou celle de la promotion).
 */
@Entity
@Table(name = "student_group")
public class StudentGroup {

    public static final int NAME_MAX_LENGTH = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = NAME_MAX_LENGTH)
    private String name;

    // la promotion propriétaire : jamais null, et elle ne change pas
    @ManyToOne(optional = false)
    @JoinColumn(name = "promo_id", nullable = false)
    @JsonIgnore
    private Promo promo;

    protected StudentGroup() {}

    public StudentGroup(String name, Promo promo) {
        this.name = name;
        this.promo = promo;
    }

    public Long getId() { return this.id; }
    public String getName() { return this.name; }
    public Promo getPromo() { return this.promo; }

    // seul le nom est modifiable : les étudiants gardent leur groupe quand on le renomme
    public void setName(String name) { this.name = name; }
}
