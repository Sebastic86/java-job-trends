package com.jobtrends.controller;

import com.jobtrends.model.Keyword;
import com.jobtrends.repository.KeywordRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/keywords")
public class KeywordController {

    private final KeywordRepository keywordRepository;

    public KeywordController(KeywordRepository keywordRepository) {
        this.keywordRepository = keywordRepository;
    }

    @GetMapping
    public String list(Model model) {
        List<Keyword> keywords = keywordRepository.findAllByOrderByNameAsc();
        model.addAttribute("keywords", keywords);
        model.addAttribute("newKeyword", new Keyword());
        return "keywords";
    }

    @PostMapping
    public String add(@Valid @ModelAttribute("newKeyword") Keyword newKeyword,
                      BindingResult bindingResult,
                      Model model,
                      RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            // Check for duplicate
            if (keywordRepository.findByNameIgnoreCase(newKeyword.getName().trim()).isPresent()) {
                bindingResult.rejectValue("name", "duplicate", "Keyword already exists.");
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("keywords", keywordRepository.findAllByOrderByNameAsc());
            return "keywords";
        }

        newKeyword.setName(newKeyword.getName().trim().toLowerCase());
        keywordRepository.save(newKeyword);
        redirectAttributes.addFlashAttribute("message", "Keyword '" + newKeyword.getName() + "' added.");
        return "redirect:/keywords";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        keywordRepository.findById(id).ifPresent(k -> {
            k.setActive(!k.isActive());
            keywordRepository.save(k);
            redirectAttributes.addFlashAttribute("message",
                    "Keyword '" + k.getName() + "' " + (k.isActive() ? "activated" : "deactivated") + ".");
        });
        return "redirect:/keywords";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        keywordRepository.findById(id).ifPresent(k -> {
            String name = k.getName();
            keywordRepository.delete(k);
            redirectAttributes.addFlashAttribute("message", "Keyword '" + name + "' deleted.");
        });
        return "redirect:/keywords";
    }
}
