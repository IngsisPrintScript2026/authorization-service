package com.ingsis.permission.userPermissions;

import java.util.UUID;

public class PermissionAlreadyExistsException extends RuntimeException {

    public PermissionAlreadyExistsException(String userId, UUID snippetId) {
        super("User " + userId + " already has access to snippet " + snippetId);
    }
}
