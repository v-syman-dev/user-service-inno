package by.vladislav.user.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import by.vladislav.user.entity.dto.PaymentCardDto;
import by.vladislav.user.service.PaymentCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Card Management", description = "Operations for handling payment cards")
@RestController
@RequiredArgsConstructor
@RequestMapping("/cards")
public class PaymentCardController {

  private final PaymentCardService cardService;

  @Operation(summary = "Find card by id")
  @GetMapping("/{id}")
  public ResponseEntity<PaymentCardDto> findById(@PathVariable Long id) {
    return ResponseEntity.status(HttpStatus.FOUND).body(cardService.findById(id));
  }

  @Operation(summary = "Find all with page & filters")
  @GetMapping
  public ResponseEntity<Page<PaymentCardDto>> findAll(
      @RequestParam(required = false) Long userId,
      @PageableDefault(size = 20) Pageable pageable) {

    return ResponseEntity.status(200).body(cardService.findAll(userId, pageable));
  }

  @Operation(summary = "Update card details")
  @PutMapping("/{id}")
  public ResponseEntity<PaymentCardDto> update(@RequestBody PaymentCardDto dto, @PathVariable Long id) {
    return ResponseEntity.status(HttpStatus.OK).body(cardService.updateById(dto, id));
  }

  @Operation(summary = "Deactivate card")
  @PatchMapping("/{id}/deactivate")
  public ResponseEntity<Void> deactivate(@PathVariable Long id) {
    cardService.deactivateById(id);

    return ResponseEntity.ok().build();
  }

  @Operation(summary = "Activate card")
  @PatchMapping("/{id}/activate")
  public ResponseEntity<Void> activate(@PathVariable Long id) {
    cardService.activateById(id);

    return ResponseEntity.ok().build();
  }

  @Operation(summary = "Delete payment card")
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteById(@PathVariable Long id) {
    cardService.deleteById(id);

    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }
}
