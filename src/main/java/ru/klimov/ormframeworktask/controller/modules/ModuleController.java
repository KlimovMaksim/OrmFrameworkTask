package ru.klimov.ormframeworktask.controller.modules;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.klimov.ormframeworktask.dto.ModuleDto;
import ru.klimov.ormframeworktask.payload.ModulePayload;
import ru.klimov.ormframeworktask.service.ModuleService;

@RestController
@RequestMapping("/api/modules/{id}")
@RequiredArgsConstructor
public class ModuleController {

    private final ModuleService moduleService;

    @GetMapping
    public ResponseEntity<ModuleDto> getModuleById(@PathVariable("id") String id) {
        return ResponseEntity.ok(moduleService.getModuleById(id));
    }

    @PutMapping
    public ResponseEntity<ModuleDto> updateModule(@PathVariable("id") String id,
                                                  @RequestBody @Valid ModulePayload modulePayload,
                                                  BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(moduleService.updateModule(id, modulePayload));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteModule(@PathVariable("id") String id) {
        moduleService.deleteModule(id);
        return ResponseEntity.noContent().build();
    }
}
