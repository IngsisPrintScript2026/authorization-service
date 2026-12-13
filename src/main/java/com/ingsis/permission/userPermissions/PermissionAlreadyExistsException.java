package com.ingsis.permission.userPermissions;

import java.util.UUID;

/** The user already has a permission on the snippet (it was shared with them, or they own it). */
public class PermissionAlreadyExistsException extends RuntimeException {

    public PermissionAlreadyExistsException(String userId, UUID snippetId) {
        super("User " + userId + " already has access to snippet " + snippetId);
    }
}
