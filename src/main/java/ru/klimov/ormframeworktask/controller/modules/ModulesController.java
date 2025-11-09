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

import java.util.List;

@RestController
@RequestMapping("/api/modules")
@RequiredArgsConstructor
public class ModulesController {

    private final ModuleService moduleService;

    @GetMapping
    public ResponseEntity<List<ModuleDto>> getAllModules() {
        return ResponseEntity.ok(moduleService.getAllModules());
    }

    @PostMapping
    public ResponseEntity<ModuleDto> createModule(@RequestBody @Valid ModulePayload modulePayload,
                                                  BindingResult bindingResult) throws BindException {
        if (bindingResult.hasErrors()) {
            throw new BindException(bindingResult);
        }
        return ResponseEntity.ok(moduleService.createModule(modulePayload));
    }
}
