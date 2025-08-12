package ua.foxminded.chyzhov.universitycms.entity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "time_slots", schema = "university")
@Data
public class TimeSlot {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "time_slot_id")
	private int timeSlotId;

	@Column(name = "day_of_week", nullable = false)
	private String dayOfWeek;

	@Column(name = "start_time", nullable = false)
	private LocalTime startTime;

	@Column(name = "end_time", nullable = false)
	private LocalTime endTime;

	@Column(name = "date", nullable = false)
	private LocalDate date;

	@Column(name = "is_recurring", nullable = false)
	private boolean isRecurring;

	@Column(name = "recurrence_type", nullable = false)
	private String recurrenceType;

	@Column(name = "recurrence_interval", nullable = false)
	private int recurrenceInterval;

	@Column(name = "end_date", nullable = false)
	private LocalDate endDate;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "schedule_id", nullable = false)
	private Schedule schedule;

	@OneToMany(mappedBy = "timeSlot", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	private List<ClassSession> classSessions;

}
