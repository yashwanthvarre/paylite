package com.paylite.merchant;

import java.net.URI;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.paylite.merchant.MerchantDtos.CreateMerchantRequest;
import com.paylite.merchant.MerchantDtos.MerchantResponse;

@RestController
@RequestMapping("/api/v1/merchants")
public class MerchantController {

	private final MerchantService service;

	public MerchantController(MerchantService service) {
		this.service = service;
	}

	@PostMapping
	public ResponseEntity<MerchantResponse> create(@RequestBody CreateMerchantRequest request) {
		Merchant merchant = service.create(request.name(), request.email());
		return ResponseEntity.created(URI.create("/api/v1/merchants/" + merchant.getId()))
				.body(MerchantResponse.from(merchant));
	}

	@GetMapping("/{id}")

	public MerchantResponse get(@PathVariable UUID id) {
		return MerchantResponse.from(service.get(id));
	}

}
