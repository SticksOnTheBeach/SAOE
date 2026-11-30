package fr.iutinfo.seatingplan.student.group;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import fr.iutinfo.seatingplan.promo.Promo;
import fr.iutinfo.seatingplan.student.StudentRepository;
import org.mockito.Mockito;

/**
 * Les règles des groupes, sans base de données : les deux repositories sont des mocks.
 */
class GroupServiceTest {

    private StudentGroupRepository groupRepository;
    private StudentRepository studentRepository;
    private GroupService groupService;

    private Promo but2;
    private Promo bts1;

    @BeforeEach
    void setUp() {
        groupRepository = Mockito.mock(StudentGroupRepository.class);
        studentRepository = Mockito.mock(StudentRepository.class);
        groupService = new GroupService(groupRepository, studentRepository);

        but2 = promo(1L, "BUT2");
        bts1 = promo(2L, "BTS1");

        // save rend le groupe qu'on lui donne, comme la vraie base (l'id est posé à la main quand le test en a besoin)
        when(groupRepository.save(any(StudentGroup.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void attachCreatesAGroupWhoseNameIsFree() {
        when(groupRepository.findByNameIgnoreCase("X1")).thenReturn(Optional.empty());

        StudentGroup group = groupService.attach(but2, "X1");

        assertThat(group.getName()).isEqualTo("X1");
        assertThat(group.getPromo()).isSameAs(but2);
        verify(groupRepository).save(group);
        // la promo renvoie le groupe créé dans la même requête
        assertThat(but2.getGroupNames()).containsExactly("X1");
    }

    @Test
    void attachReusesAGroupAlreadyInThePromo() {
        StudentGroup existing = group(10L, "X1", but2);
        // le nom est comparé sans tenir compte de la casse : "x1" désigne le groupe X1
        when(groupRepository.findByNameIgnoreCase("x1")).thenReturn(Optional.of(existing));

        StudentGroup group = groupService.attach(but2, " x1 ");

        assertThat(group).isSameAs(existing);
        assertThat(group.getName()).isEqualTo("X1");
        verify(groupRepository, never()).save(any(StudentGroup.class));
    }

    @Test
    void attachRefusesAGroupThatBelongsToAnotherPromo() {
        when(groupRepository.findByNameIgnoreCase("X1")).thenReturn(Optional.of(group(10L, "X1", but2)));

        assertThatThrownBy(() -> groupService.attach(bts1, "X1"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        verify(groupRepository, never()).save(any(StudentGroup.class));
    }

    @Test
    void createRefusesANameTakenByThePromoItself() {
        when(groupRepository.findByNameIgnoreCase("X1")).thenReturn(Optional.of(group(10L, "X1", but2)));

        assertThatThrownBy(() -> groupService.create(but2, "X1"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void renameKeepsTheSameGroup() {
        StudentGroup existing = group(10L, "X1", but2);
        but2.addGroup(existing);
        when(groupRepository.findByPromoIdAndNameIgnoreCase(1L, "X1")).thenReturn(Optional.of(existing));
        when(groupRepository.existsByNameIgnoreCaseAndIdNot("Y1", 10L)).thenReturn(false);

        StudentGroup renamed = groupService.rename(but2, "X1", " Y1 ");

        // le même groupe, donc les étudiants qui le pointent le gardent
        assertThat(renamed).isSameAs(existing);
        assertThat(renamed.getName()).isEqualTo("Y1");
        assertThat(but2.getGroupNames()).containsExactly("Y1");
    }

    @Test
    void renameRefusesANameAlreadyUsed() {
        StudentGroup existing = group(10L, "X1", but2);
        when(groupRepository.findByPromoIdAndNameIgnoreCase(1L, "X1")).thenReturn(Optional.of(existing));
        when(groupRepository.existsByNameIgnoreCaseAndIdNot("Y1", 10L)).thenReturn(true);
        when(groupRepository.findByNameIgnoreCase("Y1")).thenReturn(Optional.of(group(11L, "Y1", bts1)));

        assertThatThrownBy(() -> groupService.rename(but2, "X1", "Y1"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        assertThat(existing.getName()).isEqualTo("X1");
    }

    @Test
    void renameRefusesAGroupOfAnotherPromo() {
        when(groupRepository.findByPromoIdAndNameIgnoreCase(2L, "X1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.rename(bts1, "X1", "Y1"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void deleteRemovesAnEmptyGroup() {
        StudentGroup existing = group(10L, "X1", but2);
        but2.addGroup(existing);
        when(groupRepository.findByPromoIdAndNameIgnoreCase(1L, "X1")).thenReturn(Optional.of(existing));
        when(studentRepository.countByGroupId(10L)).thenReturn(0L);

        groupService.delete(but2, "X1", false);

        verify(studentRepository, never()).deleteByGroupId(any());
        verify(groupRepository).delete(existing);
        assertThat(but2.getGroupNames()).isEmpty();
    }

    @Test
    void deleteRefusesAGroupThatHasStudents() {
        StudentGroup existing = group(10L, "X1", but2);
        but2.addGroup(existing);
        when(groupRepository.findByPromoIdAndNameIgnoreCase(1L, "X1")).thenReturn(Optional.of(existing));
        when(studentRepository.countByGroupId(10L)).thenReturn(3L);

        assertThatThrownBy(() -> groupService.delete(but2, "X1", false))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        verify(groupRepository, never()).delete(any(StudentGroup.class));
        assertThat(but2.getGroupNames()).containsExactly("X1");
    }

    @Test
    void deleteWithStudentsRemovesTheStudentsThenTheGroup() {
        StudentGroup existing = group(10L, "X1", but2);
        but2.addGroup(existing);
        when(groupRepository.findByPromoIdAndNameIgnoreCase(1L, "X1")).thenReturn(Optional.of(existing));
        when(studentRepository.countByGroupId(10L)).thenReturn(3L);

        groupService.delete(but2, "X1", true);

        verify(studentRepository).deleteByGroupId(10L);
        verify(groupRepository).delete(existing);
        assertThat(but2.getGroupNames()).isEmpty();
    }

    @Test
    void ownerOfTellsWhichPromoHoldsAName() {
        when(groupRepository.findByNameIgnoreCase("X1")).thenReturn(Optional.of(group(10L, "X1", but2)));
        when(groupRepository.findByNameIgnoreCase("Z9")).thenReturn(Optional.empty());

        assertThat(groupService.ownerOf("X1")).contains(but2);
        assertThat(groupService.ownerOf("Z9")).isEmpty();
    }

    @Test
    void aGroupNameIsRequiredAndAtMostFiftyCharacters() {
        assertThatThrownBy(() -> groupService.attach(but2, "   "))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThatThrownBy(() -> groupService.attach(but2, "X".repeat(StudentGroup.NAME_MAX_LENGTH + 1)))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(error -> ((ResponseStatusException) error).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // l'id d'une entité est posé par la base : en test on l'écrit directement
    private static Promo promo(Long id, String name) {
        Promo promo = new Promo(name);
        ReflectionTestUtils.setField(promo, "id", id);
        return promo;
    }

    private static StudentGroup group(Long id, String name, Promo promo) {
        StudentGroup group = new StudentGroup(name, promo);
        ReflectionTestUtils.setField(group, "id", id);
        return group;
    }
}
