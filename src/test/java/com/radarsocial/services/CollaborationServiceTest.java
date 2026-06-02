package com.radarsocial.services;

import com.radarsocial.models.CollaborationCommentRequest;
import com.radarsocial.models.CollaborativeWorkItemRequest;
import com.radarsocial.models.WorkItemStatus;
import com.radarsocial.models.WorkspaceInviteRequest;
import com.radarsocial.models.WorkspaceRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@SpringBootTest
class CollaborationServiceTest {

    @Autowired
    private CollaborationService collaborationService;

    @Test
    void managesMembersCommentsAssignmentsAndActivity() {
        var admin = collaborationService.ensureDefaultAdmin();
        var member = collaborationService.invite(
                new WorkspaceInviteRequest("analyst@example.com", "Analyst", WorkspaceRole.MEMBER),
                admin.id()
        );

        var comment = collaborationService.comment(new CollaborationCommentRequest(
                "ALERT",
                1L,
                null,
                member.id(),
                "Verificar resposta do concorrente"
        ));
        var item = collaborationService.assign(new CollaborativeWorkItemRequest(
                "POST",
                2L,
                member.id(),
                "Preparar analise"
        ), admin.id());
        var updated = collaborationService.updateStatus(item.id(), WorkItemStatus.ANALYZING, member.id());

        var dashboard = collaborationService.dashboard();

        assertThat(dashboard.members()).hasSize(2);
        assertThat(comment.anchorType()).isEqualTo("ALERT");
        assertThat(updated.status()).isEqualTo(WorkItemStatus.ANALYZING);
        assertThat(dashboard.activity()).hasSize(4);
    }
}
