package com.notesapp.secure_notes_app.service;

import com.notesapp.secure_notes_app.dto.NoteRequestDTO;
import com.notesapp.secure_notes_app.dto.NoteResponseDTO;

import java.util.List;

public interface NoteService {

    NoteResponseDTO createNote(Long userId, NoteRequestDTO noteRequestDTO);

    List<NoteResponseDTO> getAllNotesForUser(Long userId);

    // CHANGED: added isAdmin parameter so the service can decide whether
    // to enforce strict ownership or allow access to any note
    NoteResponseDTO getNoteById(Long userId, Long noteId, boolean isAdmin);

    NoteResponseDTO updateNote(Long userId, Long noteId, NoteRequestDTO noteRequestDTO, boolean isAdmin);

    void deleteNote(Long userId, Long noteId, boolean isAdmin);

    // NEW: admin-only method to view literally all notes across all users
    List<NoteResponseDTO> getAllNotesAdmin();
}