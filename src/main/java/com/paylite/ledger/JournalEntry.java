package com.paylite.ledger;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.paylite.common.Money;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "journal_entries")
public class JournalEntry {

	@Id
	private UUID id;

	@Column(nullable = false)
	private String type;

	@Column(name = "reference_id", nullable = false)
	private UUID referenceId;

	@Column(nullable = false)
	private String description;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@OneToMany(mappedBy = "journalEntry", cascade = { CascadeType.PERSIST, CascadeType.MERGE })
	private List<LedgerEntry> lines = new ArrayList<>();

	protected JournalEntry() {

	}

	public JournalEntry(String type, UUID referenceId, String description, Instant now) {
		this.id = UUID.randomUUID();
		this.type = type;
		this.referenceId = referenceId;
		this.description = description;
		this.createdAt = now;
	}

	void addLine(UUID accountId, Direction direction, Money amount) {
		lines.add(new LedgerEntry(this, accountId, direction, amount, createdAt));
	}

	public UUID getId() {
		return id;
	}

	public List<LedgerEntry> getLines() {
		return List.copyOf(lines);
	}

}
