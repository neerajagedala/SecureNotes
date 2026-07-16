package com.notesapp.secure_notes_app.serviceimpl;

import com.notesapp.secure_notes_app.dto.NoteRequestDTO;
import com.notesapp.secure_notes_app.dto.NoteResponseDTO;
import com.notesapp.secure_notes_app.entity.Note;
import com.notesapp.secure_notes_app.entity.User;
import com.notesapp.secure_notes_app.exception.ResourceNotFoundException;
import com.notesapp.secure_notes_app.exception.UnauthorizedAccessException;
import com.notesapp.secure_notes_app.repository.NoteRepository;
import com.notesapp.secure_notes_app.repository.UserRepository;
import com.notesapp.secure_notes_app.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    @Autowired
    public NoteServiceImpl(NoteRepository noteRepository, UserRepository userRepository) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
    }

    @Override
    public NoteResponseDTO createNote(Long userId, NoteRequestDTO noteRequestDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Note note = new Note();
        note.setTitle(noteRequestDTO.getTitle());
        note.setContent(noteRequestDTO.getContent());
        note.setUser(user);

        Note savedNote = noteRepository.save(note);

        return mapToResponseDTO(savedNote);
    }

    @Override
    public List<NoteResponseDTO> getAllNotesForUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }

        return noteRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public NoteResponseDTO getNoteById(Long userId, Long noteId, boolean isAdmin) {
        Note note = getNoteAndVerifyOwnership(userId, noteId, isAdmin);
        return mapToResponseDTO(note);
    }

    @Override
    public NoteResponseDTO updateNote(Long userId, Long noteId, NoteRequestDTO noteRequestDTO, boolean isAdmin) {
        Note note = getNoteAndVerifyOwnership(userId, noteId, isAdmin);

        note.setTitle(noteRequestDTO.getTitle());
        note.setContent(noteRequestDTO.getContent());

        Note updatedNote = noteRepository.save(note);

        return mapToResponseDTO(updatedNote);
    }

    @Override
    public void deleteNote(Long userId, Long noteId, boolean isAdmin) {
        Note note = getNoteAndVerifyOwnership(userId, noteId, isAdmin);
        noteRepository.delete(note);
    }

    // NEW: admin-only — returns every note in the system, no filtering at all
    @Override
    public List<NoteResponseDTO> getAllNotesAdmin() {
        return noteRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // CHANGED: now accepts isAdmin — if true, ownership check is skipped entirely
    private Note getNoteAndVerifyOwnership(Long userId, Long noteId, boolean isAdmin) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found with id: " + noteId));

        // NEW: admins bypass the ownership check completely
        if (isAdmin) {
            return note;
        }

        if (!note.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("This note does not belong to user with id: " + userId);
        }

        return note;
    }

    private NoteResponseDTO mapToResponseDTO(Note note) {
        return new NoteResponseDTO(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }
}