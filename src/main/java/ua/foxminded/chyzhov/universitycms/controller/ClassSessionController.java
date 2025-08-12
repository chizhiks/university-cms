package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ua.foxminded.chyzhov.universitycms.entity.ClassSession;
import ua.foxminded.chyzhov.universitycms.repository.ClassSessionRepository;
import ua.foxminded.chyzhov.universitycms.service.ClassSessionService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/classsessions")
@AllArgsConstructor
public class ClassSessionController {

    private final ClassSessionRepository classSessionRepository;

    @GetMapping
    public List<Map<String, Object>> getClassSessions() {

        List<ClassSession> classSessions = classSessionRepository.findAll();
        List<Map<String, Object>> allEvents = new ArrayList<>();

        for (ClassSession classSession : classSessions) {

            if (classSession.getTimeSlot().isRecurring()) {

                allEvents.addAll(createRecurringEvents(classSession));

            } else {

                allEvents.add(createSingleEvent(classSession));
            }
        }

        return allEvents;
    }

    private Map<String, Object> createSingleEvent(ClassSession classSession) {

        LocalDate eventDate = classSession.getTimeSlot().getDate();
        String startTime = eventDate + "T" + classSession.getTimeSlot().getStartTime();
        String endTime = eventDate + "T" + classSession.getTimeSlot().getEndTime();

        return Map.of(
                "id", classSession.getSessionId(),
                "title", classSession.getSubject().getSubjectName() + " (" + classSession.getSessionType() + ")",
                "sessionType", classSession.getSessionType(),
                "teacher", classSession.getTeacher().getPosition() + " " + classSession.getTeacher().getUser().getFirstName() + " " + classSession.getTeacher().getUser().getLastName(),
                "start", startTime,
                "end", endTime
        );
    }

    private List<Map<String, Object>> createRecurringEvents(ClassSession classSession) {

        List<Map<String, Object>> allEvents = new ArrayList<>();

        LocalDate startDate = classSession.getTimeSlot().getDate();
        LocalDate endDate = classSession.getTimeSlot().getEndDate();
        String reccurenceType = classSession.getTimeSlot().getRecurrenceType();
        int interval = classSession.getTimeSlot().getRecurrenceInterval();

        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {

            String startTime = currentDate + "T" + classSession.getTimeSlot().getStartTime();
            String endTime = currentDate + "T" + classSession.getTimeSlot().getEndTime();

            allEvents.add(Map.of(
                    "id", classSession.getSessionId(),
                    "title", classSession.getSubject().getSubjectName() + " (" + classSession.getSessionType() + ")",
                    "sessionType", classSession.getSessionType(),
                    "teacher", classSession.getTeacher().getPosition() + " " + classSession.getTeacher().getUser().getFirstName() + " " + classSession.getTeacher().getUser().getLastName(),
                    "start", startTime,
                    "end", endTime
            ));

            currentDate = getNextDate(currentDate, reccurenceType, interval);
        }

        return allEvents;
    }

    private LocalDate getNextDate(LocalDate currentDate, String reccurenceType, int interval) {
        switch (reccurenceType.toUpperCase()) {
            case "DAILY":
                return currentDate.plusDays(interval);
            case "WEEKLY":
                return currentDate.plusWeeks(interval);
            case "MONTHLY":
                return currentDate.plusMonths(interval);
            case "YEARLY":
                return currentDate.plusYears(interval);
            default:
                return currentDate.plusWeeks(1);
        }
    }
}