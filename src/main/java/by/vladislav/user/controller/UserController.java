package by.vladislav.user.controller;

import org.springframework.web.bind.annotation.RestController;

import by.vladislav.user.entity.dto.PaymentCardDto;
import by.vladislav.user.entity.dto.UserDto;
import by.vladislav.user.service.PaymentCardService;
import by.vladislav.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;

@Tag(name = "User Management", description = "Operations for handling users")
@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {
  private final UserService userService;
  private final PaymentCardService cardService;

  @Operation(summary = "Find user by id")
  @GetMapping("/{id}")
  public ResponseEntity<UserDto> findById(@PathVariable Long id) {
    return ResponseEntity.status(HttpStatus.OK).body(userService.findById(id));
  }

  @Operation(summary = "Create a new user")
  @PostMapping
  public ResponseEntity<UserDto> create(@RequestBody UserDto dto) {
    return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(dto));
  }

  @Operation(summary = "Add card")
  @PostMapping("/{userId}/cards")
  public ResponseEntity<PaymentCardDto> create(@RequestBody PaymentCardDto dto, @PathVariable Long userId) {
    return ResponseEntity.status(HttpStatus.CREATED).body(cardService.create(dto, userId));
  }

  @Operation(summary = "Find all with pageable & filters")
  @GetMapping
  public ResponseEntity<Page<UserDto>> findAll(
      @RequestParam(required = false) String name,
      @RequestParam(required = false) String surname,
      @ParameterObject
      @PageableDefault(
          page = 0,
          size = 20,
          sort = "createdAt",
          direction = Sort.Direction.DESC
      ) Pageable pageable) {

    return ResponseEntity.status(200).body(userService.findAll(name, surname, pageable));
  }

  @Operation(summary = "Update an existing user")
  @PutMapping("/{id}")
  public ResponseEntity<UserDto> update(@RequestBody UserDto dto, @PathVariable Long id) {
    return ResponseEntity.status(HttpStatus.OK).body(userService.updateById(dto, id));
  }

  @Operation(summary = "Deactivate user")
  @PatchMapping("/{id}/deactivate")
  public ResponseEntity<Void> deactivate(@PathVariable Long id) {
    userService.deactivateById(id);
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "Activate user")
  @PatchMapping("/{id}/activate")
  public ResponseEntity<Void> activate(@PathVariable Long id) {
    userService.activateById(id);
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "Delete user and all associated cards")
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteById(@PathVariable Long id){
    userService.deleteById(id);

    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }

}
