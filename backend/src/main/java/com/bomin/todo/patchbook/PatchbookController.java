package com.bomin.todo.patchbook;

import com.bomin.todo.patchbook.dto.PatchbookDetailResponse;
import com.bomin.todo.patchbook.dto.PatchbookListItem;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@Profile({"local", "dev"})
@ConditionalOnProperty(prefix = "patchbook", name = "enabled", havingValue = "true")
@RestController
@RequestMapping("/__patchbook")
public class PatchbookController {
    private final PatchbookService service;

    public PatchbookController(PatchbookService service) {
        this.service = service;
    }

    @GetMapping("/patches")
    public List<PatchbookListItem> list() {
        try {
            // [PATCH:insurance-premium-period-sheet] list patch manifests for closed-network handoff
            return service.listPatches();
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to read patchbook", ex);
        }
    }

    @GetMapping("/patches/{slug}")
    public PatchbookDetailResponse detail(@PathVariable String slug) {
        try {
            // [PATCH:insurance-premium-period-sheet] read patch detail content
            return service.getDetail(slug);
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to read patch", ex);
        }
    }
}
