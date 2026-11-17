package com.ingsis.permission.userPermissions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ingsis.permission.userPermissions.dto.AuthorizationActions;
import com.ingsis.permission.userPermissions.dto.CreatePermission;
import com.ingsis.permission.userPermissions.dto.FilterDTO;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Each endpoint delegates to PermissionService and returns its result with 200. */
class PermissionControllerTest {

    private final PermissionService service = mock(PermissionService.class);
    private final PermissionController controller = new PermissionController(service);
    private final UUID snippet = UUID.randomUUID();

    @Test
    void createAndUpdateStoreThePermission() {
        CreatePermission request = new CreatePermission("ana", snippet, AuthorizationActions.ALL);
        when(service.createPermissions("ana", snippet, AuthorizationActions.ALL)).thenReturn("ok");

        assertEquals("ok", controller.create(null, request).getBody());
        assertEquals("ok", controller.update(null, request).getBody());
    }

    @Test
    void listsTheSnippetsOfAUserForAnAction() {
        when(service.getSnippets("ana", AuthorizationActions.READ)).thenReturn(List.of(snippet));

        assertEquals(
                List.of(snippet),
                controller
                        .getSnippetsId(null, "ana", new FilterDTO(AuthorizationActions.READ))
                        .getBody());
    }

    @Test
    void deletesOnePermissionOrAllOfASnippet() {
        when(service.deletePermission(snippet, "ana")).thenReturn("deleted");
        when(service.deleteSnippetPermission(snippet)).thenReturn("all deleted");

        assertEquals("deleted", controller.delete(null, "ana", snippet).getBody());
        assertEquals("all deleted", controller.deleteSnippet(null, snippet).getBody());
        verify(service).deleteSnippetPermission(snippet);
    }

    @Test
    void returnsTheOwnerOfASnippet() {
        UserPermissions owner = mock(UserPermissions.class);
        when(owner.getUserId()).thenReturn("ana");
        when(service.getUserIdBySnippetId(snippet)).thenReturn(owner);

        assertEquals("ana", controller.getUserId(null, snippet).getBody());
    }
}
