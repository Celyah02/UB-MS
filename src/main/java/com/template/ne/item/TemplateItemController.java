package com.template.ne.item;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.template.ne.common.dto.ApiMessageResponse;
import com.template.ne.item.dto.CreateItemRequest;
import com.template.ne.item.dto.ItemResponse;
import com.template.ne.item.dto.UpdateItemRequest;
import com.template.ne.user.AppUser;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/items")
@Tag(name = "Items", description = "Simple reusable CRUD template endpoints")
@SecurityRequirement(name = "bearerAuth")
public class TemplateItemController {

	private final TemplateItemService itemService;

	public TemplateItemController(TemplateItemService itemService) {
		this.itemService = itemService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Create item", description = "Any authenticated user can create a template item.")
	public ItemResponse create(
			@Valid @RequestBody CreateItemRequest request,
			@AuthenticationPrincipal AppUser currentUser) {
		return itemService.create(request, currentUser);
	}

	@GetMapping
	@Operation(summary = "List items", description = "Any authenticated user can read all template items.")
	public List<ItemResponse> findAll() {
		return itemService.findAll();
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get item by id", description = "Any authenticated user can read one template item.")
	public ItemResponse findById(@PathVariable Long id) {
		return itemService.findById(id);
	}

	@PutMapping("/{id}")
	@Operation(summary = "Update item", description = "Only admins can update template items.")
	public ItemResponse update(@PathVariable Long id, @Valid @RequestBody UpdateItemRequest request) {
		return itemService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete item", description = "Only admins can delete template items.")
	public ApiMessageResponse delete(@PathVariable Long id) {
		itemService.delete(id);
		return new ApiMessageResponse("Item has been successfully deleted");
	}
}
