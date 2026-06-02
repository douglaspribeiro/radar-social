package com.radarsocial.controllers;

import com.radarsocial.models.NewCommentRequest;
import com.radarsocial.models.SentimentAlertPreferenceRequest;
import com.radarsocial.services.CommentDemandService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class CommentDemandController {

    private final CommentDemandService commentDemandService;

    public CommentDemandController(CommentDemandService commentDemandService) {
        this.commentDemandService = commentDemandService;
    }

    @GetMapping("/comments/demand")
    public String demand(Model model) {
        model.addAttribute("comments", commentDemandService.recent());
        model.addAttribute("ranking", commentDemandService.ranking());
        model.addAttribute("sentimentDistribution", commentDemandService.sentimentDistribution());
        model.addAttribute("negativeThemes", commentDemandService.negativeThemes());
        model.addAttribute("sentimentTrend", commentDemandService.sentimentTrend());
        model.addAttribute("sentimentHighlights", commentDemandService.weeklyHighlights());
        model.addAttribute("sentimentAlerts", commentDemandService.sentimentAlerts());
        model.addAttribute("sentimentPreference", commentDemandService.sentimentPreference());
        return "comments/demand";
    }

    @PostMapping("/api/comments")
    @ResponseBody
    public Object ingest(@Valid @RequestBody NewCommentRequest request) {
        return commentDemandService.ingest(request);
    }

    @PostMapping("/api/comments/sentiment-preference")
    @ResponseBody
    public Object updateSentimentPreference(@Valid @RequestBody SentimentAlertPreferenceRequest request) {
        return commentDemandService.updateSentimentPreference(request);
    }
}
