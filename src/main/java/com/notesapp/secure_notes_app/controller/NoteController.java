package com.notesapp.secure_notes_app.controller;

import com.notesapp.secure_notes_app.config.UserPrincipal;
import com.notesapp.secure_notes_app.dto.NoteRequestDTO;
import com.notesapp.secure_notes_app.dto.NoteResponseDTO;
import com.notesapp.secure_notes_app.entity.Role;
import com.notesapp.secure_notes_app.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    @Autowired
    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @PostMapping
    public ResponseEntity<NoteResponseDTO> createNote(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody NoteRequestDTO noteRequestDTO) {

        Long userId = currentUser.getUser().getId();
        NoteResponseDTO createdNote = noteService.createNote(userId, noteRequestDTO);
        return new ResponseEntity<>(createdNote, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<NoteResponseDTO>> getAllNotesForUser(
            @AuthenticationPrincipal UserPrincipal currentUser) {

        Long userId = currentUser.getUser().getId();
        List<NoteResponseDTO> notes = noteService.getAllNotesForUser(userId);
        return new ResponseEntity<>(notes, HttpStatus.OK);
    }

    // NEW: admin-only endpoint — returns every note in the system,
    // across all users. Note the distinct path "/all" to avoid clashing
    // with the plain GET /api/notes above (which returns only your own notes)
    @GetMapping("/all")
    public ResponseEntity<List<NoteResponseDTO>> getAllNotesAdmin() {
        List<NoteResponseDTO> notes = noteService.getAllNotesAdmin();
        return new ResponseEntity<>(notes, HttpStatus.OK);
    }

    @GetMapping("/{noteId}")
    public ResponseEntity<NoteResponseDTO> getNoteById(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long noteId) {

        Long userId = currentUser.getUser().getId();
        // NEW: determine if the current user is an admin
        boolean isAdmin = currentUser.getUser().getRole() == Role.ADMIN;

        NoteResponseDTO note = noteService.getNoteById(userId, noteId, isAdmin);
        return new ResponseEntity<>(note, HttpStatus.OK);
    }

    @PutMapping("/{noteId}")
    public ResponseEntity<NoteResponseDTO> updateNote(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long noteId,
            @Valid @RequestBody NoteRequestDTO noteRequestDTO) {

        Long userId = currentUser.getUser().getId();
        boolean isAdmin = currentUser.getUser().getRole() == Role.ADMIN;

        NoteResponseDTO updatedNote = noteService.updateNote(userId, noteId, noteRequestDTO, isAdmin);
        return new ResponseEntity<>(updatedNote, HttpStatus.OK);
    }

    @DeleteMapping("/{noteId}")
    public ResponseEntity<Void> deleteNote(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long noteId) {

        Long userId = currentUser.getUser().getId();
        boolean isAdmin = currentUser.getUser().getRole() == Role.ADMIN;

        noteService.deleteNote(userId, noteId, isAdmin);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}