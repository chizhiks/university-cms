package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ua.foxminded.chyzhov.universitycms.entity.ClassSession;
import ua.foxminded.chyzhov.universitycms.repository.ClassSessionRepository;
import ua.foxminded.chyzhov.universitycms.service.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/api/classsessions")
@AllArgsConstructor
public class ClassSessionController {

    private final ClassSessionRepository classSessionRepository;
    private final ClassSessionService classSessionService;
    private final SubjectService subjectService;
    private final TeacherService teacherService;
    private final GroupService groupService;
    private final RoomService roomService;

    @PostMapping
    public String createClassSession(@ModelAttribute ClassSession classSession,
                                     @RequestParam(value = "subjectId") int subjectId,
                                     @RequestParam(value = "teacherId") Long teacherId,
                                     @RequestParam(value = "groupId") int groupId,
                                     @RequestParam(value = "roomId") int roomId) {

        ClassSession savedSession = classSessionService.saveClassSession(classSession, subjectId, teacherId, groupId, roomId);

        return "redirect:/api/classsessions/" + savedSession.getSessionId();
    }

    @PutMapping("/{id}")
    public String updateClassSession(@PathVariable("id") int id, @ModelAttribute ClassSession classSession,
                                     @RequestParam(value = "subjectId") int subjectId,
                                     @RequestParam(value = "teacherId") Long teacherId,
                                     @RequestParam(value = "groupId") int groupId,
                                     @RequestParam(value = "roomId") int roomId) {

        classSessionService.updateClassSession(id, classSession, subjectId, teacherId, groupId, roomId);

        return "redirect:/api/classsessions/{id}";
    }

    @GetMapping
    @ResponseBody
    public List<Map<String, Object>> getClassSessions() {

        List<ClassSession> classSessions = classSessionRepository.findAll();
        List<Map<String, Object>> allEvents = new ArrayList<>();

        for (ClassSession classSession : classSessions) {

            if (classSession.isRecurring()) {

                allEvents.addAll(createRecurringEvents(classSession));

            } else {

                allEvents.add(createSingleEvent(classSession));
            }
        }

        return allEvents;
    }

    @GetMapping("/{id}")
    public String getClassSessionById(@PathVariable("id") int id, Model model) {

        return classSessionService.getClassSessionById(id).map(classSession -> {
                    model.addAttribute("classSession", classSession);
                    return "classSession/classSession";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public String deleteClassSession(@PathVariable("id") int id) {

        classSessionService.deleteClassSessionById(id);

        return "redirect:/api/schedule";
    }

    @GetMapping("/new")
    public String getCreateClassSessionForm(Model model) {
        model.addAttribute("classSession", new ClassSession());
        model.addAttribute("allSubjects", subjectService.getAllSubjects());
        model.addAttribute("allTeachers", teacherService.getAllTeachers());
        model.addAttribute("allGroups", groupService.getAllGroups());
        model.addAttribute("allRooms", roomService.getAllRooms());

        return "classSession/create";
    }

    @GetMapping("/{id}/edit")
    public String getEditClassSessionForm(@PathVariable("id") int id, Model model) {
        return classSessionService.getClassSessionById(id).map(classSession -> {
                    model.addAttribute("classSession", classSession);
                    model.addAttribute("allSubjects", subjectService.getAllSubjects());
                    model.addAttribute("allTeachers", teacherService.getAllTeachers());
                    model.addAttribute("allGroups", groupService.getAllGroups());
                    model.addAttribute("allRooms", roomService.getAllRooms());
                    return "classSession/edit";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}/delete")
    public String getDeleteClassSessionForm(@PathVariable("id") int id, Model model) {
        return classSessionService.getClassSessionById(id).map(classSession -> {
                    model.addAttribute("classSession", classSession);
                    return "classSession/delete";
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Map<String, Object> createSingleEvent(ClassSession classSession) {

        LocalDate eventDate = classSession.getDate();
        String startTime = eventDate + "T" + classSession.getStartTime();
        String endTime = eventDate + "T" + classSession.getEndTime();

        return Map.of(
                "id", classSession.getSessionId(),
                "title", classSession.getSubject().getSubjectName() + " (" + classSession.getSessionType() + ")",
                "sessionType", classSession.getSessionType(),
                "teacher", classSession.getTeacher().getPosition() + " " + classSession.getTeacher().getUser().getFirstName() + " " + classSession.getTeacher().getUser().getLastName(),
                "group", classSession.getGroup().getGroupName(),
                "room", classSession.getRoom().getRoomNumber(),
                "start", startTime,
                "end", endTime
        );
    }

    private List<Map<String, Object>> createRecurringEvents(ClassSession classSession) {

        List<Map<String, Object>> allEvents = new ArrayList<>();

        LocalDate startDate = classSession.getDate();
        LocalDate endDate = classSession.getEndDate();
        String reccurenceType = classSession.getRecurrenceType();
        int interval = classSession.getRecurrenceInterval();

        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {

            String startTime = currentDate + "T" + classSession.getStartTime();
            String endTime = currentDate + "T" + classSession.getEndTime();

            allEvents.add(Map.of(
                    "id", classSession.getSessionId(),
                    "title", classSession.getSubject().getSubjectName() + " (" + classSession.getSessionType() + ")",
                    "sessionType", classSession.getSessionType(),
                    "teacher", classSession.getTeacher().getPosition() + " " + classSession.getTeacher().getUser().getFirstName() + " " + classSession.getTeacher().getUser().getLastName(),
                    "group", classSession.getGroup().getGroupName(),
                    "room", classSession.getRoom().getRoomNumber(),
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