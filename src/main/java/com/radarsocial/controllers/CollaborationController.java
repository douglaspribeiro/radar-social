package com.radarsocial.controllers;

import com.radarsocial.models.CollaborationCommentRequest;
import com.radarsocial.models.CollaborativeWorkItemRequest;
import com.radarsocial.models.WorkItemStatusRequest;
import com.radarsocial.models.WorkspaceInviteRequest;
import com.radarsocial.services.CollaborationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class CollaborationController {

    private final CollaborationService collaborationService;

    public CollaborationController(CollaborationService collaborationService) {
        this.collaborationService = collaborationService;
    }

    @GetMapping("/team")
    public String team(Model model) {
        model.addAttribute("dashboard", collaborationService.dashboard());
        return "team/index";
    }

    @PostMapping("/api/team/members")
    @ResponseBody
    public Object invite(@RequestParam long actorMemberId, @Valid @RequestBody WorkspaceInviteRequest request) {
        try {
            return collaborationService.invite(request, actorMemberId);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, exception.getMessage());
        }
    }

    @PostMapping("/api/team/comments")
    @ResponseBody
    public Object comment(@Valid @RequestBody CollaborationCommentRequest request) {
        try {
            return collaborationService.comment(request);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    @PostMapping("/api/team/items")
    @ResponseBody
    public Object assign(@RequestParam long actorMemberId, @Valid @RequestBody CollaborativeWorkItemRequest request) {
        try {
            return collaborationService.assign(request, actorMemberId);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    @PostMapping("/api/team/items/{itemId}/status")
    @ResponseBody
    public Object updateStatus(@PathVariable long itemId, @Valid @RequestBody WorkItemStatusRequest request) {
        try {
            return collaborationService.updateStatus(itemId, request.status(), request.actorMemberId());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }
}
