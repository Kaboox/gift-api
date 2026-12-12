package org.example.giftapi.Kid;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.giftapi.Kid.Model.CreateKidCommand;
import org.example.giftapi.Kid.Model.Kid;
import org.example.giftapi.Kid.Model.KidDTO;
import org.example.giftapi.Kid.Model.UpdateKidCommand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;


@RestController
@RequiredArgsConstructor
public class KidController {

    private final KidService kidService;

    @GetMapping("/api/v1/kids")
    public ResponseEntity<PagedModel<KidDTO>> getAllKids(@RequestParam(required = false)Map<String, String> searchCriteria, @PageableDefault(size = 10) Pageable pageable) {
        Page<KidDTO> page = kidService.getAllKids(searchCriteria ,pageable);
        return new ResponseEntity<>(new PagedModel<>(page), HttpStatus.OK);
    }

    @GetMapping("/api/v1/kids/{id}")
    public ResponseEntity<KidDTO> getKid(@PathVariable int id) {
        return new ResponseEntity<>(kidService.getKidById(id), HttpStatus.OK);
    }

    @PostMapping("/api/v1/kids")
    public ResponseEntity<KidDTO> createKid(@RequestBody @Valid CreateKidCommand command) {
        return new ResponseEntity<>(kidService.create(command), HttpStatus.CREATED);
    }

    @PutMapping("/api/v1/kids/{id}")
    public ResponseEntity<KidDTO> updateKid(@PathVariable int id, @RequestBody UpdateKidCommand command) {
        return new ResponseEntity<>(kidService.updateKid(id, command), HttpStatus.OK);
    }

    @DeleteMapping("/api/v1/kids/{id}")
    public ResponseEntity<String> deleteKid(@PathVariable int id) {
        kidService.deleteKid(id);
        return ResponseEntity.noContent().build();
    }


}
