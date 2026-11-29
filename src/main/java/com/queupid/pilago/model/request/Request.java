package com.queupid.pilago.model.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import com.queupid.pilago.exception.InvalidStatusTransitionException;
import com.queupid.pilago.exception.ReturnNoteRequiredException;
import com.queupid.pilago.model.document.Document;
import com.queupid.pilago.model.document.DocumentType;
import com.queupid.pilago.model.document.Payable;
import com.queupid.pilago.model.document.Purpose;
import com.queupid.pilago.model.person.PriorityGroup;
import com.queupid.pilago.model.person.Resident;
import com.queupid.pilago.model.person.StaffMember;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;

/**
 * One ticket: links a resident to a document and tracks it from Waiting to Released.
 *
 * <p>Encapsulation: there is no {@code setStatus} or {@code setPaid}. The status changes only through
 * {@link #updateStatus}, which checks {@link RequestStatus#canTransitionTo}, and payment only
 * through {@link #markAsPaid}.
 */
@Entity
@Table(name = "document_request",
        uniqueConstraints = @UniqueConstraint(name = "uk_ticket_per_day", columnNames = { "ticket_date", "ticket_number" }))
public class Request implements Payable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Secret part of the resident's ticket link {@code /ticket/{token}}. */
    @Column(nullable = false, unique = true)
    private UUID token;

    /** e.g. {@code S-004}. Unique per day only. */
    @Column(name = "ticket_number", nullable = false)
    private String ticketNumber;

    @Column(name = "ticket_date", nullable = false)
    private LocalDate ticketDate;

    /** The shared daily counter behind the ticket number (4 in S-004). */
    private int dailySequence;

    @ManyToOne(optional = false, cascade = CascadeType.ALL)
    private Resident resident;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType documentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Purpose purpose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    private boolean paid;
    private BigDecimal amountPaid;

    @Enumerated(EnumType.STRING)
    private HoldReason holdReason;
    private String holdNote;

    /** True while the request is on hold because the captain sent it back. Wrapper type: older rows have no value. */
    private Boolean returnedByCaptain;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime calledAt;

    // Who did each step, linked to their staff account (so the Staff ID stays known even if a name
    // changes). Null for steps done by the sample day. After a captain return the request goes through
    // call and forward again, and the second round replaces the first.
    @ManyToOne
    private StaffMember calledBy;
    @ManyToOne
    private StaffMember paymentReceivedBy;
    private LocalDateTime paidAt;
    /** Who last took back a payment recorded by mistake, and when (see {@link #undoPayment}). */
    @ManyToOne
    private StaffMember paymentUndoneBy;
    private LocalDateTime paymentUndoneAt;
    @ManyToOne
    private StaffMember forwardedBy;
    private LocalDateTime forwardedAt;
    @ManyToOne
    private StaffMember returnedBy;
    private LocalDateTime returnedAt;
    @ManyToOne
    private StaffMember signedBy;
    private LocalDateTime signedAt;
    @ManyToOne
    private StaffMember releasedBy;
    private LocalDateTime releasedAt;

    @Transient
    private Document document;

    /** For JPA only. */
    protected Request() {
    }

    public Request(Resident resident, DocumentType documentType, Purpose purpose,
            LocalDate ticketDate, int dailySequence, LocalDateTime createdAt) {
        this.resident = Objects.requireNonNull(resident, "resident");
        this.documentType = Objects.requireNonNull(documentType, "documentType");
        this.purpose = Objects.requireNonNull(purpose, "purpose");
        this.ticketDate = Objects.requireNonNull(ticketDate, "ticketDate");
        this.dailySequence = dailySequence;
        this.ticketNumber = resident.getPriorityGroup().ticketNumber(dailySequence);
        this.token = UUID.randomUUID();
        this.status = RequestStatus.WAITING;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    /**
     * Moves the request to {@code next}.
     *
     * @throws InvalidStatusTransitionException if the move is not allowed, e.g. RELEASED → WAITING
     */
    public void updateStatus(RequestStatus next, LocalDateTime now) {
        if (!status.canTransitionTo(next)) {
            throw new InvalidStatusTransitionException(ticketNumber, status, next);
        }
        if (next == RequestStatus.FOR_SIGNATURE && !paid && !isFree()) {
            throw new InvalidStatusTransitionException(ticketNumber, status, next, "fee not paid yet");
        }
        if (next == RequestStatus.PROCESSING) {
            calledAt = now;
        }
        if (status == RequestStatus.ON_HOLD) {
            holdReason = null;
            holdNote = null;
            returnedByCaptain = null;
        }
        status = next;
        updatedAt = now;
    }

    /** The secretary calls this ticket to the counter: WAITING → PROCESSING. */
    public void call(StaffMember by, LocalDateTime now) {
        updateStatus(RequestStatus.PROCESSING, now);
        calledBy = by;
    }

    /** The secretary sends it to the captain: PROCESSING → FOR_SIGNATURE (the fee must be paid). */
    public void forwardToCaptain(StaffMember by, LocalDateTime now) {
        updateStatus(RequestStatus.FOR_SIGNATURE, now);
        forwardedBy = by;
        forwardedAt = now;
    }

    /** The captain signs: FOR_SIGNATURE → READY. */
    public void sign(StaffMember by, LocalDateTime now) {
        updateStatus(RequestStatus.READY, now);
        signedBy = by;
        signedAt = now;
    }

    /** The resident picks up the document: READY → RELEASED. */
    public void release(StaffMember by, LocalDateTime now) {
        updateStatus(RequestStatus.RELEASED, now);
        releasedBy = by;
        releasedAt = now;
    }

    /** Puts the request on hold and remembers why. */
    public void putOnHold(HoldReason reason, String note, LocalDateTime now) {
        updateStatus(RequestStatus.ON_HOLD, now);
        this.holdReason = Objects.requireNonNull(reason, "reason");
        this.holdNote = note == null || note.isBlank() ? null : note.strip();
    }

    /**
     * The captain sends the request back to the secretary instead of signing it: FOR_SIGNATURE → ON_HOLD.
     * The secretary then uses "Verify and return to queue", so the resident is called again at their old
     * place in line. A payment already recorded stays recorded.
     *
     * @throws InvalidStatusTransitionException if the request is not waiting for the captain's signature
     * @throws IllegalArgumentException if the reason is not one of {@link HoldReason#returnReasons()}
     * @throws ReturnNoteRequiredException if the reason is OTHER and there is no note
     */
    public void returnToSecretary(HoldReason reason, String note, LocalDateTime now) {
        returnToSecretary(reason, note, null, now);
    }

    /** Same as {@link #returnToSecretary(HoldReason, String, LocalDateTime)}, remembering which captain did it. */
    public void returnToSecretary(HoldReason reason, String note, StaffMember by, LocalDateTime now) {
        if (status != RequestStatus.FOR_SIGNATURE) {
            throw new InvalidStatusTransitionException(ticketNumber, status, RequestStatus.ON_HOLD,
                    "only requests waiting for the captain's signature can be returned");
        }
        if (!HoldReason.returnReasons().contains(reason)) {
            throw new IllegalArgumentException("Not a reason the captain can return with: " + reason);
        }
        if (reason == HoldReason.OTHER && (note == null || note.isBlank())) {
            throw new ReturnNoteRequiredException(ticketNumber);
        }
        putOnHold(reason, note, now);
        returnedByCaptain = true;
        returnedBy = by;
        returnedAt = now;
    }

    /** Records that the resident paid the full fee at the counter. */
    public void markAsPaid(LocalDateTime now) {
        markAsPaid(null, now);
    }

    /** Records the payment and who received it. Paying twice does nothing (the first record stays). */
    public void markAsPaid(StaffMember receivedBy, LocalDateTime now) {
        if (paid) {
            return;
        }
        this.paid = true;
        this.amountPaid = computeFee();
        this.paymentReceivedBy = receivedBy;
        this.paidAt = now;
        this.updatedAt = now;
    }

    /**
     * Takes back a payment recorded by mistake. Allowed only while the ticket is still at the counter
     * (PROCESSING), so a request that already went to the captain can never lose its payment. The request
     * remembers who undid it and when. Undoing when nothing was paid does nothing.
     *
     * @throws InvalidStatusTransitionException if the ticket is not at the counter
     */
    public void undoPayment(StaffMember by, LocalDateTime now) {
        if (status != RequestStatus.PROCESSING) {
            throw new InvalidStatusTransitionException(ticketNumber, status, status,
                    "a payment can only be undone while the ticket is at the counter");
        }
        if (!paid) {
            return;
        }
        this.paid = false;
        this.amountPaid = null;
        this.paymentReceivedBy = null;
        this.paidAt = null;
        this.paymentUndoneBy = by;
        this.paymentUndoneAt = now;
        this.updatedAt = now;
    }

    /** The document object, rebuilt from the stored type and purpose. */
    public Document getDocument() {
        if (document == null) {
            document = documentType.create(purpose);
        }
        return document;
    }

    @Override
    public BigDecimal computeFee() {
        return getDocument().computeFee();
    }

    /** Same as {@link #computeFee()}, for templates: {@code ${request.fee}}. */
    public BigDecimal getFee() {
        return computeFee();
    }

    public PriorityGroup getPriorityGroup() {
        return resident.getPriorityGroup();
    }

    public boolean isPriority() {
        return getPriorityGroup().isPriority();
    }

    public Long getId() {
        return id;
    }

    public UUID getToken() {
        return token;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public LocalDate getTicketDate() {
        return ticketDate;
    }

    public int getDailySequence() {
        return dailySequence;
    }

    public Resident getResident() {
        return resident;
    }

    public DocumentType getDocumentType() {
        return documentType;
    }

    public Purpose getPurpose() {
        return purpose;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public boolean isPaid() {
        return paid;
    }

    /** What was paid; {@code null} until {@link #markAsPaid} is called. */
    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    /** {@code null} unless the request is on hold. */
    public HoldReason getHoldReason() {
        return holdReason;
    }

    /** Secretary's note for the hold, or {@code null}. */
    public String getHoldNote() {
        return holdNote;
    }

    /** True while the request is on hold because the captain sent it back to the secretary. */
    public boolean isReturnedByCaptain() {
        return Boolean.TRUE.equals(returnedByCaptain);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /** When the secretary called this ticket; {@code null} if not yet called. */
    public LocalDateTime getCalledAt() {
        return calledAt;
    }

    /** Who called this ticket to the counter; {@code null} if not called or called by the sample day. */
    public StaffMember getCalledBy() {
        return calledBy;
    }

    /** Who received the payment. */
    public StaffMember getPaymentReceivedBy() {
        return paymentReceivedBy;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    /** Who last undid a payment recorded by mistake; {@code null} if that never happened. */
    public StaffMember getPaymentUndoneBy() {
        return paymentUndoneBy;
    }

    public LocalDateTime getPaymentUndoneAt() {
        return paymentUndoneAt;
    }

    public StaffMember getForwardedBy() {
        return forwardedBy;
    }

    public LocalDateTime getForwardedAt() {
        return forwardedAt;
    }

    /** The captain who last sent this request back to the secretary. */
    public StaffMember getReturnedBy() {
        return returnedBy;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public StaffMember getSignedBy() {
        return signedBy;
    }

    public LocalDateTime getSignedAt() {
        return signedAt;
    }

    /** Who handed the document to the resident. */
    public StaffMember getReleasedBy() {
        return releasedBy;
    }

    public LocalDateTime getReleasedAt() {
        return releasedAt;
    }

    @Override
    public String toString() {
        return ticketNumber + " " + status + " " + documentType;
    }
}
