package fr.iutinfo.seatingplan.student;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import fr.iutinfo.seatingplan.promo.Promo;
import fr.iutinfo.seatingplan.room.SeatEquipment;
import fr.iutinfo.seatingplan.student.group.StudentGroup;
import fr.iutinfo.seatingplan.student.particularity.Particularity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;

@Entity
public class Student {
    @Id
    @GeneratedValue(strategy=GenerationType.UUID)
    private String id; // en gros l'id est généré automatiquement, par rapport à l'ordre dans lequel celui est incrémenter dans la bdd
    private String firstName;
    private String lastName;
    
    // Tiers temps : information sur l'étudiant, pas un besoin de place (la place n'a rien à fournir).
    // default false : sans ça, Hibernate ne peut pas ajouter la colonne NOT NULL à une table qui contient déjà des étudiants.
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean extraTime = false;
    
    @ManyToOne
    @JoinColumn(name = "promo_id")
    private Promo promo;

    // Le groupe de l'étudiant (null = aucun) : une entité, pas un enum, pour que le client
    // nomme ses groupes comme il veut. La colonne s'appelle group_id ("group" est un mot réservé en SQL).
    // Le front ne voit que son nom (getGroupName), jamais la relation.
    @ManyToOne
    @JoinColumn(name = "group_id")
    @JsonIgnore
    private StudentGroup group;

    
    // Les particularités de l'étudiant (vide = aucune).
    // SUBSELECT : une seule requête pour charger les particularités de tous les étudiants d'une liste.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "student_particularities",
    joinColumns = @JoinColumn(name = "student_id"),
    inverseJoinColumns = @JoinColumn(name = "particularity_id"))
	@Fetch(FetchMode.SUBSELECT)
	private Set<Particularity> particularities = new LinkedHashSet<>();  
    
    protected Student() {}
    
    public Student(String firstName, String lastName, StudentGroup group, Collection<Particularity> particularities, Promo promo) {
    	
        this.firstName = firstName;
        this.lastName = lastName;
        this.group = group;
        setParticularities(particularities);
        this.promo = promo;
    }
    
    public boolean isExtraTime() { return this.extraTime; }
    public void setExtraTime(boolean extraTime) { this.extraTime = extraTime; }
    public String getId() { return this.id; }
    public String getFirstName() { return this.firstName; }
    public String getLastName() { return this.lastName; }
    @JsonIgnore
    public StudentGroup getGroup() { return this.group; }

    // le nom du groupe, null si l'étudiant n'en a pas : c'est ce que le front lit et écrit
    @JsonProperty("groupName")
    public String getGroupName() { return (this.group == null) ? null : this.group.getName(); }
    public Promo getPromo() { return this.promo; }
    
    public Set<Particularity> getParticularities() { 
    	return Collections.unmodifiableSet(this.particularities);
    }
    
    // En gros c'est ce que la place doit avoir pour cet étudiant, déduit de ses particularités (on gère les différents cas et contraintes avec timefold)
    // Calculé, pas stocké : @JsonIgnore pour ne pas l'envoyer au front.
    @JsonIgnore
    public List<SeatEquipment> getRequiredEquipment() {
        return this.particularities.stream()
                .map(Particularity::getRequiredEquipment)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }
    
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setGroup(StudentGroup group) {
    	this.group = group;
    }
    
    // utilisé par le PUT : on remplace les besoins de l'étudiant sans le recréer
    public void setParticularities(Collection<Particularity> particularities) {
        // copie d'abord (on peut nous renvoyer notre propre collection) ; un Set ignore les doublons :
        // le client peut écrire la même particularité dans deux colonnes
        Set<Particularity> wanted = (particularities == null)
                ? new LinkedHashSet<>()
                : new LinkedHashSet<>(particularities);
        this.particularities.clear();
        this.particularities.addAll(wanted);
    }
    
    

    // est ce que l'étudiant a besoin de cet équipement là ?
    public boolean needs(SeatEquipment e) {
    	return getRequiredEquipment().contains(e);
    }
    
    
    
}
