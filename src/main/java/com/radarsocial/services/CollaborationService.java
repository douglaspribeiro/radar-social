package com.radarsocial.services;

import com.radarsocial.models.CollaborationComment;
import com.radarsocial.models.CollaborationCommentRequest;
import com.radarsocial.models.CollaborativeWorkItem;
import com.radarsocial.models.CollaborativeWorkItemRequest;
import com.radarsocial.models.WorkItemStatus;
import com.radarsocial.models.WorkspaceActivity;
import com.radarsocial.models.WorkspaceInviteRequest;
import com.radarsocial.models.WorkspaceMember;
import com.radarsocial.models.WorkspaceRole;
import com.radarsocial.repositories.CollaborationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.radarsocial.services.QuotaService.DEFAULT_ACCOUNT_ID;

@Service
public class CollaborationService {

    private static final String DEFAULT_ADMIN_EMAIL = "owner@radarsocial.local";

    private final CollaborationRepository repository;

    public CollaborationService(CollaborationRepository repository) {
        this.repository = repository;
    }

    public WorkspaceDashboard dashboard() {
        ensureDefaultAdmin();
        return new WorkspaceDashboard(
                repository.members(DEFAULT_ACCOUNT_ID),
                repository.comments(DEFAULT_ACCOUNT_ID),
                repository.workItems(DEFAULT_ACCOUNT_ID),
                repository.activity(DEFAULT_ACCOUNT_ID, 20)
        );
    }

    public WorkspaceMember invite(WorkspaceInviteRequest request, long actorMemberId) {
        requireAdmin(actorMemberId);
        WorkspaceMember member = repository.upsertMember(DEFAULT_ACCOUNT_ID, request.email(), request.displayName(), request.role());
        repository.recordActivity(DEFAULT_ACCOUNT_ID, actorMemberId, "MEMBER_INVITED", "Convite enviado para " + request.email());
        return member;
    }

    public CollaborationComment comment(CollaborationCommentRequest request) {
        requireMember(request.authorMemberId());
        CollaborationComment comment = repository.addComment(
                DEFAULT_ACCOUNT_ID,
                normalizeAnchor(request.anchorType()),
                request.anchorId(),
                request.parentCommentId(),
                request.authorMemberId(),
                request.body()
        );
        repository.recordActivity(DEFAULT_ACCOUNT_ID, request.authorMemberId(), "COMMENT_CREATED", "Comentario adicionado em " + comment.anchorType() + " #" + comment.anchorId());
        return comment;
    }

    public CollaborativeWorkItem assign(CollaborativeWorkItemRequest request, long actorMemberId) {
        requireMember(actorMemberId);
        requireMember(request.assigneeMemberId());
        CollaborativeWorkItem item = repository.createWorkItem(
                DEFAULT_ACCOUNT_ID,
                normalizeAnchor(request.anchorType()),
                request.anchorId(),
                request.assigneeMemberId(),
                request.title()
        );
        repository.recordActivity(DEFAULT_ACCOUNT_ID, actorMemberId, "ITEM_ASSIGNED", "Item atribuido: " + item.title());
        return item;
    }

    public CollaborativeWorkItem updateStatus(long itemId, WorkItemStatus status, long actorMemberId) {
        requireMember(actorMemberId);
        CollaborativeWorkItem item = repository.updateStatus(itemId, status);
        repository.recordActivity(DEFAULT_ACCOUNT_ID, actorMemberId, "ITEM_STATUS_CHANGED", "Status atualizado para " + status);
        return item;
    }

    public WorkspaceMember ensureDefaultAdmin() {
        return repository.findMemberByEmail(DEFAULT_ACCOUNT_ID, DEFAULT_ADMIN_EMAIL)
                .orElseGet(() -> repository.upsertMember(DEFAULT_ACCOUNT_ID, DEFAULT_ADMIN_EMAIL, "Owner", WorkspaceRole.ADMIN));
    }

    private void requireAdmin(long memberId) {
        WorkspaceMember member = requireMember(memberId);
        if (member.role() != WorkspaceRole.ADMIN) {
            throw new IllegalArgumentException("Apenas admins podem convidar membros");
        }
    }

    private WorkspaceMember requireMember(long memberId) {
        return repository.findMember(memberId)
                .filter(member -> member.accountId() == DEFAULT_ACCOUNT_ID)
                .orElseThrow(() -> new IllegalArgumentException("Membro do workspace nao encontrado"));
    }

    private String normalizeAnchor(String anchorType) {
        String normalized = anchorType == null ? "" : anchorType.trim().toUpperCase();
        if (!normalized.equals("ALERT") && !normalized.equals("POST")) {
            throw new IllegalArgumentException("Ancora deve ser ALERT ou POST");
        }
        return normalized;
    }

    public record WorkspaceDashboard(
            List<WorkspaceMember> members,
            List<CollaborationComment> comments,
            List<CollaborativeWorkItem> workItems,
            List<WorkspaceActivity> activity
    ) {
    }
}
