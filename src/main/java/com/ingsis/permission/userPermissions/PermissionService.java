package com.ingsis.permission.userPermissions;

import com.ingsis.permission.userPermissions.dto.AuthorizationActions;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PermissionService {

    private final PermissionRepository permissionRepository;

    public PermissionService(PermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    /**
     * A user has at most one permission per snippet: sharing again with someone who already has
     * access (or with the owner) is rejected instead of storing a duplicate row.
     */
    public String createPermissions(
            String userId, UUID snippetId, AuthorizationActions authorizationActions) {
        if (permissionRepository.existsBySnippetIdAndUserId(snippetId, userId)) {
            throw new PermissionAlreadyExistsException(userId, snippetId);
        }
        permissionRepository.save(new UserPermissions(userId, snippetId, authorizationActions));
        return "Permission created";
    }

    /** Changes the action of the user's permission on the snippet, or creates it if missing. */
    public String updatePermission(
            String userId, UUID snippetId, AuthorizationActions authorizationActions) {
        UserPermissions permission =
                permissionRepository
                        .findFirstBySnippetIdAndUserId(snippetId, userId)
                        .orElseGet(() -> new UserPermissions(userId, snippetId, null));
        permission.setAction(authorizationActions);
        permissionRepository.save(permission);
        return "Permission updated";
    }

    public List<UUID> getSnippets(String userId, AuthorizationActions authorizationActions) {
        return permissionRepository
                .findByUserIdAndAction(userId, authorizationActions.name())
                .stream()
                .map(UserPermissions::getSnippetId)
                .toList();
    }

    public String deletePermission(UUID snippetId, String userId) {
        permissionRepository.deleteBySnippetIdAndUserId(snippetId, userId);
        return "Permission deleted";
    }

    public String deleteSnippetPermission(UUID snippetId) {
        permissionRepository.deleteBySnippetId(snippetId);
        return "Snippet deleted";
    }

    public UserPermissions getUserIdBySnippetId(UUID snippetId) {
        return permissionRepository.findBySnippetId(snippetId);
    }
}
