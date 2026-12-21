package com.paylite.merchant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.paylite.common.ConflictException;
import com.paylite.common.NotFoundException;

/**
 * Unit test: no Spring, no database, no Docker.
 * The repository is a pretend one (a "mock") that answers whatever we tell it to.
 */
class MerchantServiceTest {

	private final MerchantRepository repo = mock(MerchantRepository.class);
	private final Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
	private final MerchantService service = new MerchantService(repo, clock);

	@Test
	void refusesDuplicateEmail() {
		when(repo.existsByEmail("riya@example.com")).thenReturn(true);

		assertThatThrownBy(() -> service.create("Riya Candles", "Riya@Example.com"))
			.isInstanceOf(ConflictException.class);

		verify(repo, never()).save(any());
	}

	@Test
	void createsActiveMerchantWithLowercaseEmailAndClockTime() {
		when(repo.existsByEmail("riya@example.com")).thenReturn(false);
		when(repo.save(any(Merchant.class))).thenAnswer(call -> call.getArgument(0));

		Merchant created = service.create("Riya Candles", "Riya@Example.com");

		assertThat(created.getId()).isNotNull();
		assertThat(created.getEmail()).isEqualTo("riya@example.com");
		assertThat(created.getStatus()).isEqualTo(MerchantStatus.ACTIVE);
		assertThat(created.getCreatedAt()).isEqualTo(Instant.parse("2026-01-01T00:00:00Z"));
	}

	@Test
	void unknownMerchantIsNotFound() {
		UUID id = UUID.randomUUID();
		when(repo.findById(id)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.get(id))
			.isInstanceOf(NotFoundException.class)
			.hasMessageContaining(id.toString());
	}
}
