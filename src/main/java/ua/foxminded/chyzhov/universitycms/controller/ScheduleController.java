package ua.foxminded.chyzhov.universitycms.controller;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ua.foxminded.chyzhov.universitycms.repository.ClassSessionRepository;
import ua.foxminded.chyzhov.universitycms.repository.ScheduleRepository;

@Controller
@RequestMapping("/api/schedule")
@AllArgsConstructor
public class ScheduleController {

    private final ScheduleRepository scheduleRepository;
    private final ClassSessionRepository classSessionRepository;

    @GetMapping
    public String getSchedule(Model model) {

        model.addAttribute("schedules", scheduleRepository.findAll());
        model.addAttribute("classSessions", classSessionRepository.findAll());

        return "schedule/schedule";
    }


}
