package nika.tax.reporter.postgres.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import nika.tax.reporter.postgres.domain.enums.ETicketStatus;
import nika.tax.reporter.postgres.domain.enums.ETicketType;

@Data
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true,callSuper=true)
@Entity
@Table(name = "help_ticket")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HelpTicket extends AbstractEntity{
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	@Column(name = "start_date")
    private LocalDateTime startDate;
    @Column(name = "end_date")
    private LocalDateTime endDate;
    @Column(name = "duration")
    private Long duration;
    @Column(name = "note")
    private String note;
    @Column(name = "comment")
    private String comment;
    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_type")
    @Builder.Default
    private ETicketType ticketType=ETicketType.SUPPORT;
    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_status")
    @Builder.Default
    private ETicketStatus ticketStatus=ETicketStatus.PENDING;
    @ManyToOne
    @JoinColumn(name = "institution",nullable = true)
    private Institution institution;
}
