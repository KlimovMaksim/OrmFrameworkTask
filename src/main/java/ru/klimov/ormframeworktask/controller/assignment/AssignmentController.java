package ru.klimov.ormframeworktask.controller.assignment;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.AssignmentDto;
import ru.klimov.ormframeworktask.payload.AssignmentPayload;
import ru.klimov.ormframeworktask.service.AssignmentService;

@RestController
@RequestMapping("/api/assignments/{id}")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @GetMapping
    public ResponseEntity<AssignmentDto> getAssignmentById(@PathVariable("id") String id) {
        return ResponseEntity.ok(assignmentService.getById(id));
    }

    @PutMapping
    public ResponseEntity<AssignmentDto> updateAssignment(@PathVariable("id") String id,
                                                          @RequestBody @Valid AssignmentPayload assignmentPayload,
                                                          BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(assignmentService.update(id, assignmentPayload));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAssignment(@PathVariable("id") String id) {
        assignmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
