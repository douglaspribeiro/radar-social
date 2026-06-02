package com.radarsocial.repositories;

import com.radarsocial.models.CollaborationComment;
import com.radarsocial.models.CollaborativeWorkItem;
import com.radarsocial.models.WorkItemStatus;
import com.radarsocial.models.WorkspaceActivity;
import com.radarsocial.models.WorkspaceMember;
import com.radarsocial.models.WorkspaceRole;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class CollaborationRepository {

    private final JdbcClient jdbcClient;

    public CollaborationRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public WorkspaceMember upsertMember(long accountId, String email, String displayName, WorkspaceRole role) {
        Optional<WorkspaceMember> existing = findMemberByEmail(accountId, email);
        if (existing.isPresent()) {
            jdbcClient.sql("""
                            update workspace_members
                            set display_name = :displayName, role = :role
                            where id = :id
                            """)
                    .param("displayName", displayName)
                    .param("role", role.name())
                    .param("id", existing.get().id())
                    .update();
            return findMember(existing.get().id()).orElseThrow();
        }
        jdbcClient.sql("""
                        insert into workspace_members (account_id, email, display_name, role, joined_at)
                        values (:accountId, :email, :displayName, :role, current_timestamp)
                        """)
                .param("accountId", accountId)
                .param("email", email)
                .param("displayName", displayName)
                .param("role", role.name())
                .update();
        return findMemberByEmail(accountId, email).orElseThrow();
    }

    public Optional<WorkspaceMember> findMember(long id) {
        return jdbcClient.sql("select * from workspace_members where id = :id")
                .param("id", id)
                .query(this::mapMember)
                .optional();
    }

    public Optional<WorkspaceMember> findMemberByEmail(long accountId, String email) {
        return jdbcClient.sql("select * from workspace_members where account_id = :accountId and email = :email")
                .param("accountId", accountId)
                .param("email", email)
                .query(this::mapMember)
                .optional();
    }

    public List<WorkspaceMember> members(long accountId) {
        return jdbcClient.sql("select * from workspace_members where account_id = :accountId order by role, display_name")
                .param("accountId", accountId)
                .query(this::mapMember)
                .list();
    }

    public CollaborationComment addComment(long accountId, String anchorType, long anchorId, Long parentCommentId, long authorMemberId, String body) {
        jdbcClient.sql("""
                        insert into collaboration_comments (
                            account_id, anchor_type, anchor_id, parent_comment_id, author_member_id, body
                        )
                        values (:accountId, :anchorType, :anchorId, :parentCommentId, :authorMemberId, :body)
                        """)
                .param("accountId", accountId)
                .param("anchorType", anchorType)
                .param("anchorId", anchorId)
                .param("parentCommentId", parentCommentId)
                .param("authorMemberId", authorMemberId)
                .param("body", body)
                .update();
        return jdbcClient.sql("select * from collaboration_comments where account_id = :accountId order by id desc limit 1")
                .param("accountId", accountId)
                .query(this::mapComment)
                .single();
    }

    public List<CollaborationComment> comments(long accountId) {
        return jdbcClient.sql("select * from collaboration_comments where account_id = :accountId order by created_at desc")
                .param("accountId", accountId)
                .query(this::mapComment)
                .list();
    }

    public CollaborativeWorkItem createWorkItem(long accountId, String anchorType, long anchorId, long assigneeMemberId, String title) {
        jdbcClient.sql("""
                        insert into collaborative_work_items (
                            account_id, anchor_type, anchor_id, assignee_member_id, title, status
                        )
                        values (:accountId, :anchorType, :anchorId, :assigneeMemberId, :title, :status)
                        """)
                .param("accountId", accountId)
                .param("anchorType", anchorType)
                .param("anchorId", anchorId)
                .param("assigneeMemberId", assigneeMemberId)
                .param("title", title)
                .param("status", WorkItemStatus.TODO.name())
                .update();
        return jdbcClient.sql("select * from collaborative_work_items where account_id = :accountId order by id desc limit 1")
                .param("accountId", accountId)
                .query(this::mapWorkItem)
                .single();
    }

    public CollaborativeWorkItem updateStatus(long itemId, WorkItemStatus status) {
        jdbcClient.sql("""
                        update collaborative_work_items
                        set status = :status, updated_at = current_timestamp
                        where id = :itemId
                        """)
                .param("status", status.name())
                .param("itemId", itemId)
                .update();
        return jdbcClient.sql("select * from collaborative_work_items where id = :itemId")
                .param("itemId", itemId)
                .query(this::mapWorkItem)
                .single();
    }

    public List<CollaborativeWorkItem> workItems(long accountId) {
        return jdbcClient.sql("select * from collaborative_work_items where account_id = :accountId order by updated_at desc")
                .param("accountId", accountId)
                .query(this::mapWorkItem)
                .list();
    }

    public WorkspaceActivity recordActivity(long accountId, long actorMemberId, String eventType, String description) {
        jdbcClient.sql("""
                        insert into workspace_activity (account_id, actor_member_id, event_type, description)
                        values (:accountId, :actorMemberId, :eventType, :description)
                        """)
                .param("accountId", accountId)
                .param("actorMemberId", actorMemberId)
                .param("eventType", eventType)
                .param("description", description)
                .update();
        return jdbcClient.sql("select * from workspace_activity where account_id = :accountId order by id desc limit 1")
                .param("accountId", accountId)
                .query(this::mapActivity)
                .single();
    }

    public List<WorkspaceActivity> activity(long accountId, int limit) {
        return jdbcClient.sql("select * from workspace_activity where account_id = :accountId order by created_at desc limit :limit")
                .param("accountId", accountId)
                .param("limit", limit)
                .query(this::mapActivity)
                .list();
    }

    private WorkspaceMember mapMember(ResultSet rs, int rowNum) throws SQLException {
        return new WorkspaceMember(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getString("email"),
                rs.getString("display_name"),
                WorkspaceRole.valueOf(rs.getString("role")),
                rs.getObject("invited_at", OffsetDateTime.class),
                rs.getObject("joined_at", OffsetDateTime.class)
        );
    }

    private CollaborationComment mapComment(ResultSet rs, int rowNum) throws SQLException {
        long parentId = rs.getLong("parent_comment_id");
        return new CollaborationComment(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getString("anchor_type"),
                rs.getLong("anchor_id"),
                rs.wasNull() ? null : parentId,
                rs.getLong("author_member_id"),
                rs.getString("body"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }

    private CollaborativeWorkItem mapWorkItem(ResultSet rs, int rowNum) throws SQLException {
        return new CollaborativeWorkItem(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getString("anchor_type"),
                rs.getLong("anchor_id"),
                rs.getLong("assignee_member_id"),
                rs.getString("title"),
                WorkItemStatus.valueOf(rs.getString("status")),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("updated_at", OffsetDateTime.class)
        );
    }

    private WorkspaceActivity mapActivity(ResultSet rs, int rowNum) throws SQLException {
        return new WorkspaceActivity(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getLong("actor_member_id"),
                rs.getString("event_type"),
                rs.getString("description"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }
}
