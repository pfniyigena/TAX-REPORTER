package nika.tax.reporter.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "help_ticket")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HelpTicket extends AbstractEntity{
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
    private ETicketType ticketType=ETicketType.SUPPORT;
    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_status")
    private ETicketStatus ticketStatus=ETicketStatus.PENDING;
    @ManyToOne
    @JoinColumn(name = "institution",nullable = true)
    private Institution institution;
}
