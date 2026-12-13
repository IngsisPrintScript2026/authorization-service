package com.ingsis.permission.userPermissions;

import com.ingsis.permission.userPermissions.dto.AuthorizationActions;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.UUID;

/**
 * One permission per user and snippet: sharing twice is rejected (409), and the DB enforces it too.
 */
@Entity
@Table(
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uk_user_permissions_snippet_user",
                        columnNames = {"snippet_id", "user_id"}))
public class UserPermissions {
    @Id @GeneratedValue() private UUID id;

    private String userId;

    private UUID snippetId;

    @Enumerated(EnumType.STRING)
    private AuthorizationActions action;

    public UserPermissions(String userId, UUID snippetId, AuthorizationActions action) {
        this.userId = userId;
        this.snippetId = snippetId;
        this.action = action;
    }

    public UserPermissions() {}

    public String getUserId() {
        return userId;
    }

    public UUID getSnippetId() {
        return snippetId;
    }

    public void setAction(AuthorizationActions action) {
        this.action = action;
    }

    public AuthorizationActions getAction() {
        return action;
    }
}
