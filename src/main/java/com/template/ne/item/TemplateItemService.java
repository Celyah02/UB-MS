package com.template.ne.item;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.template.ne.common.exception.ResourceNotFoundException;
import com.template.ne.item.dto.CreateItemRequest;
import com.template.ne.item.dto.ItemResponse;
import com.template.ne.item.dto.UpdateItemRequest;
import com.template.ne.user.AppUser;

@Service
public class TemplateItemService {

	private final TemplateItemRepository itemRepository;

	public TemplateItemService(TemplateItemRepository itemRepository) {
		this.itemRepository = itemRepository;
	}

	@Transactional
	public ItemResponse create(CreateItemRequest request, AppUser currentUser) {
		TemplateItem item = new TemplateItem(request.title(), request.description(), currentUser);
		return toResponse(itemRepository.save(item));
	}

	@Transactional(readOnly = true)
	public List<ItemResponse> findAll() {
		return itemRepository.findAll()
				.stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public ItemResponse findById(Long id) {
		return toResponse(findItem(id));
	}

	@Transactional
	public ItemResponse update(Long id, UpdateItemRequest request) {
		TemplateItem item = findItem(id);
		item.update(request.title(), request.description());
		return toResponse(item);
	}

	@Transactional
	public void delete(Long id) {
		TemplateItem item = findItem(id);
		itemRepository.delete(item);
	}

	private TemplateItem findItem(Long id) {
		return itemRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Item not found"));
	}

	private ItemResponse toResponse(TemplateItem item) {
		return new ItemResponse(
				item.getId(),
				item.getTitle(),
				item.getDescription(),
				item.getCreatedBy().getEmail(),
				item.getCreatedAt(),
				item.getUpdatedAt());
	}
}
