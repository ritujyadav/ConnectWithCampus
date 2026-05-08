package com.campusconnect.web.controller;

import com.campusconnect.web.entity.Issue;
import com.campusconnect.web.repository.IssueRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final IssueRepository issueRepository;

    public AdminController(IssueRepository issueRepository) {
        this.issueRepository = issueRepository;
    }

    /** Admin dashboard — all issues */
    @GetMapping
    public String adminDashboard(Model model,
                                  @RequestParam(required = false) String status,
                                  @RequestParam(required = false) String category) {
        List<Issue> issues;

        if (status != null && !status.isBlank()) {
            issues = issueRepository.findByStatusOrderByCreatedAtDesc(status.toUpperCase());
        } else if (category != null && !category.isBlank()) {
            issues = issueRepository.findByCategoryOrderByCreatedAtDesc(category);
        } else {
            issues = issueRepository.findAllByOrderByCreatedAtDesc();
        }

        long pending    = issueRepository.countByStatus("PENDING");
        long inProgress = issueRepository.countByStatus("IN_PROGRESS");
        long resolved   = issueRepository.countByStatus("RESOLVED");

        model.addAttribute("issues",      issues);
        model.addAttribute("pending",     pending);
        model.addAttribute("inProgress",  inProgress);
        model.addAttribute("resolved",    resolved);
        model.addAttribute("total",       issueRepository.count());
        model.addAttribute("filterStatus",   status);
        model.addAttribute("filterCategory", category);

        return "admin/dashboard";
    }

    /** Update issue status */
    @PostMapping("/issues/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam String status,
                               RedirectAttributes redirectAttributes) {

        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Issue not found: " + id));

        issue.setStatus(status.toUpperCase());
        issueRepository.save(issue);

        redirectAttributes.addFlashAttribute("success",
                "Issue #" + id + " status updated to " + status);
        return "redirect:/admin";
    }

    /** View single issue detail */
    @GetMapping("/issues/{id}")
    public String viewIssue(@PathVariable Long id, Model model) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Issue not found: " + id));
        model.addAttribute("issue", issue);
        return "admin/issue-detail";
    }
}
