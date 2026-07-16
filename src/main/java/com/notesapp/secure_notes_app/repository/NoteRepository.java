package com.notesapp.secure_notes_app.repository;

import com.notesapp.secure_notes_app.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    List<Note> findByUserId(Long userId);

    // NEW: no filtering needed for admin "view all notes" — findAll() from
    // JpaRepository already does this, so no new method is actually required here.
    // (Left as a comment to explain why — see note below)
}