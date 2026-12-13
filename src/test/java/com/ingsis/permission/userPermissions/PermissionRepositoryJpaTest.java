package com.ingsis.permission.userPermissions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ingsis.permission.userPermissions.dto.AuthorizationActions;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

/** The queries that keep one permission per user and snippet, against a real (H2) database. */
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class PermissionRepositoryJpaTest {

    @Autowired private PermissionRepository repository;

    @Test
    void knowsWhetherAUserAlreadyHasAccessToASnippet() {
        UUID snippet = UUID.randomUUID();
        repository.save(new UserPermissions("owner", snippet, AuthorizationActions.ALL));

        assertThat(repository.existsBySnippetIdAndUserId(snippet, "owner")).isTrue();
        assertThat(repository.existsBySnippetIdAndUserId(snippet, "other")).isFalse();
        assertThat(repository.existsBySnippetIdAndUserId(UUID.randomUUID(), "owner")).isFalse();
    }

    @Test
    void sharingTwiceKeepsASingleRow() {
        PermissionService service = new PermissionService(repository);
        UUID snippet = UUID.randomUUID();
        service.createPermissions("pepe", snippet, AuthorizationActions.READ);

        assertThatThrownBy(
                        () -> service.createPermissions("pepe", snippet, AuthorizationActions.READ))
                .isInstanceOf(PermissionAlreadyExistsException.class);
        service.updatePermission("pepe", snippet, AuthorizationActions.ALL);

        assertThat(repository.findAll())
                .singleElement()
                .extracting(UserPermissions::getAction)
                .isEqualTo(AuthorizationActions.ALL);
    }

    @Test
    void theDatabaseRejectsASecondRowForTheSameUserAndSnippet() {
        UUID snippet = UUID.randomUUID();
        repository.saveAndFlush(new UserPermissions("pepe", snippet, AuthorizationActions.READ));

        assertThatThrownBy(
                        () ->
                                repository.saveAndFlush(
                                        new UserPermissions(
                                                "pepe", snippet, AuthorizationActions.READ)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
