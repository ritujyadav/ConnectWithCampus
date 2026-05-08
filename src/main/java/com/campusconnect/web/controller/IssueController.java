package com.campusconnect.web.controller;

import com.campusconnect.web.entity.Issue;
import com.campusconnect.web.entity.User;
import com.campusconnect.web.repository.IssueRepository;
import com.campusconnect.web.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class IssueController {

    private final IssueRepository issueRepository;
    private final UserRepository userRepository;

    public IssueController(IssueRepository issueRepository, UserRepository userRepository) {
        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        List<Issue> userIssues = issueRepository.findByUserOrderByCreatedAtDesc(user);
        
        long pending = userIssues.stream().filter(i -> i.getStatus().equals("PENDING")).count();
        long resolved = userIssues.stream().filter(i -> i.getStatus().equals("RESOLVED")).count();

        model.addAttribute("username", user.getUsername());
        model.addAttribute("pendingCount", pending);
        model.addAttribute("resolvedCount", resolved);
        model.addAttribute("totalCount", userIssues.size());
        return "dashboard";
    }

    @GetMapping("/issues/new")
    public String newIssueForm(Model model) {
        model.addAttribute("issue", new Issue());
        return "raise-issue";
    }

    @PostMapping("/issues/new")
    public String submitIssue(@ModelAttribute Issue issue, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        issue.setUser(user);
        issue.setStatus("PENDING");
        issueRepository.save(issue);
        return "redirect:/issues/my";
    }

    @GetMapping("/issues/my")
    public String myIssues(Authentication authentication, Model model) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        model.addAttribute("issues", issueRepository.findByUserOrderByCreatedAtDesc(user));
        return "my-issues";
    }
}
