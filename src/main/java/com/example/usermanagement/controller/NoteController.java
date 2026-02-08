package com.example.usermanagement.controller;

import com.example.usermanagement.dto.NoteCreateRequest;
import com.example.usermanagement.dto.NoteUpdateRequest;
import com.example.usermanagement.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * MVC controller for notes (Thymeleaf).
 * All operations are owner-only, enforced in the service/repository layer.
 */
@Controller
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping("/notes")
    public String notes(Model model) {
        model.addAttribute("notes", noteService.listMyNotes());

        if (!model.containsAttribute("noteCreateRequest")) {
            model.addAttribute("noteCreateRequest", new NoteCreateRequest());
        }

        if (!model.containsAttribute("noteUpdateRequest")) {
            model.addAttribute("noteUpdateRequest", new NoteUpdateRequest());
        }

        return "notes";
    }

    @PostMapping("/notes")
    public String createNote(
            @Valid @ModelAttribute("noteCreateRequest") NoteCreateRequest noteCreateRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("notes", noteService.listMyNotes());
            model.addAttribute("noteUpdateRequest", new NoteUpdateRequest());
            return "notes";
        }

        noteService.createMyNote(noteCreateRequest.getTitle(), noteCreateRequest.getContent());
        redirectAttributes.addFlashAttribute("successMessage", "Note created successfully.");
        return "redirect:/notes";
    }

    @PostMapping("/notes/{id}/update")
    public String updateNote(
            @PathVariable("id") Long noteId,
            @Valid @ModelAttribute("noteUpdateRequest") NoteUpdateRequest noteUpdateRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("notes", noteService.listMyNotes());
            model.addAttribute("noteCreateRequest", new NoteCreateRequest());
            return "notes";
        }

        boolean updated = noteService.updateMyNote(noteId, noteUpdateRequest.getTitle(), noteUpdateRequest.getContent());

        // Security UX: do not reveal whether the note exists (owner check acts like "not found").
        if (!updated) {
            redirectAttributes.addFlashAttribute("errorMessage", "Note not found.");
            return "redirect:/notes";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Note updated successfully.");
        return "redirect:/notes";
    }

    @PostMapping("/notes/{id}/delete")
    public String deleteNote(
            @PathVariable("id") Long noteId,
            RedirectAttributes redirectAttributes
    ) {
        boolean deleted = noteService.deleteMyNote(noteId);

        // Security UX: do not reveal whether the note exists (owner check acts like "not found").
        if (!deleted) {
            redirectAttributes.addFlashAttribute("errorMessage", "Note not found.");
            return "redirect:/notes";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Note deleted successfully.");
        return "redirect:/notes";
    }
}
