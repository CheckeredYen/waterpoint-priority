package ke.ac.strathmore.waterpoint.controller;

import ke.ac.strathmore.waterpoint.service.PriorityItem;
import ke.ac.strathmore.waterpoint.service.PriorityService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class QueueController {

    private static final int ROWS_SHOWN = 100;

    private final PriorityService priorityService;

    public QueueController(PriorityService priorityService) {
        this.priorityService = priorityService;
    }

    @GetMapping("/queue")
    public String queue(Model model) {
        List<PriorityItem> queue = priorityService.rankedQueue();
        int shown = Math.min(ROWS_SHOWN, queue.size());

        model.addAttribute("items", queue.subList(0, shown));
        model.addAttribute("shown", shown);
        model.addAttribute("total", queue.size());
        return "queue";
    }
    @GetMapping("/points/{id}")
    public String details(@PathVariable Long id, Model model) {
        List<PriorityItem> queue = priorityService.rankedQueue();

        for (int i = 0; i < queue.size(); i++) {
            PriorityItem item = queue.get(i);
            if (item.getWaterPoint().getId().equals(id)) {
                model.addAttribute("item", item);
                model.addAttribute("rank", i + 1);
                model.addAttribute("total", queue.size());
                model.addAttribute("wR", PriorityService.RISK_WEIGHT);
                model.addAttribute("wN", PriorityService.POPULATION_WEIGHT);
                model.addAttribute("wD", PriorityService.DOWNTIME_WEIGHT);
                model.addAttribute("wA", PriorityService.ACCESS_WEIGHT);
                return "details";
            }
        }
        return "redirect:/queue";
    }

}