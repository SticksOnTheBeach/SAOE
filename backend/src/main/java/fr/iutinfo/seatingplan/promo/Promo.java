package fr.iutinfo.seatingplan.promo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import fr.iutinfo.seatingplan.student.group.StudentGroup;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Promo {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String name;   // libre : "BUT1", "BTS2", "Licence pro"...

    /**
     * Les groupes de la promotion. Le nom de la promotion n'a aucun lien avec les leurs :
     * la renommer ne touche pas ses groupes, la supprimer les supprime (CascadeType.REMOVE),
     * et leurs noms redeviennent alors libres pour une autre promotion.
     * SUBSELECT : une seule requête pour charger les groupes de toutes les promotions d'une liste.
     */
    @OneToMany(mappedBy = "promo", cascade = CascadeType.REMOVE, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @JsonIgnore
    private List<StudentGroup> groups = new ArrayList<>();

    protected Promo() {}

    public Promo(String name) {
        this.name = name;
    }

    public Long getId() { return this.id; }
    public String getName() { return this.name; }
    public void setName(String name) { this.name = name; }

    @JsonIgnore
    public List<StudentGroup> getGroups() {
        return Collections.unmodifiableList(this.groups);
    }

    // ce que le front lit : les noms des groupes, triés sans tenir compte de la casse
    @JsonProperty("groups")
    public List<String> getGroupNames() {
        return this.groups.stream()
                .map(StudentGroup::getName)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    // la liste chargée par Hibernate n'est pas au courant des groupes créés dans la requête en cours :
    // addGroup/removeGroup la tiennent à jour pour que la réponse soit complète
    public void addGroup(StudentGroup group) {
        if (!this.groups.contains(group)) {
            this.groups.add(group);
        }
    }

    public void removeGroup(StudentGroup group) {
        this.groups.remove(group);
    }
}
