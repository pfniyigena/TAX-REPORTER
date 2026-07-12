package nika.tax.reporter.web.controller.v2;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nika.tax.reporter.postgres.domain.TerminalMachine;
import nika.tax.reporter.postgres.dto.v2.TerminalMachineFormV2;
import nika.tax.reporter.postgres.mapper.v2.TerminalMachineMapperV2;
import nika.tax.reporter.postgres.repository.StampMachineRepository;
import nika.tax.reporter.postgres.service.v2.TerminalMachineServiceV2;

@Controller
@RequestMapping("/v2/machines")
@RequiredArgsConstructor
public class TerminalMachineControllerV2 {

    private final TerminalMachineServiceV2 terminalMachineServiceV2;
    private final StampMachineRepository stampMachineRepository;

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                        @PageableDefault(size = 25, sort = "posName") Pageable pageable,
                        Model model) {
        Page<TerminalMachine> machines = terminalMachineServiceV2.search(q, pageable);
        model.addAttribute("machines", machines);
        model.addAttribute("q", q);
        return "v2/machines/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        addFormToModel(model, TerminalMachineFormV2.builder().build());
        model.addAttribute("isEdit", false);
        model.addAttribute("stampMachines", stampMachineRepository.findAll(Sort.by("sdcId")));
        return "v2/machines/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") TerminalMachineFormV2 form,
                          BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("stampMachines", stampMachineRepository.findAll(Sort.by("sdcId")));
            return "v2/machines/form";
        }
        TerminalMachine saved = terminalMachineServiceV2.create(form);
        redirectAttributes.addFlashAttribute("flashMessage", "Terminal machine created.");
        return "redirect:/v2/machines/" + saved.getId() + "/edit";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable UUID id, Model model) {
        TerminalMachine entity = terminalMachineServiceV2.getOrThrow(id);
        addFormToModel(model, TerminalMachineMapperV2.toForm(entity));
        model.addAttribute("isEdit", true);
        model.addAttribute("stampMachines", stampMachineRepository.findAll(Sort.by("sdcId")));
        return "v2/machines/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable UUID id, @Valid @ModelAttribute("form") TerminalMachineFormV2 form,
                          BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            form.setId(id);
            model.addAttribute("isEdit", true);
            model.addAttribute("stampMachines", stampMachineRepository.findAll(Sort.by("sdcId")));
            return "v2/machines/form";
        }
        terminalMachineServiceV2.update(id, form);
        redirectAttributes.addFlashAttribute("flashMessage", "Terminal machine updated.");
        return "redirect:/v2/machines/" + id + "/edit";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        boolean deleted = terminalMachineServiceV2.delete(id);
        redirectAttributes.addFlashAttribute("flashMessage", deleted
                ? "Terminal machine deleted."
                : "Can't delete this machine — one or more transactions still reference it.");
        return "redirect:/v2/machines";
    }

    private void addFormToModel(Model model, TerminalMachineFormV2 form) {
        model.addAttribute("form", form);
        model.addAttribute(BindingResult.MODEL_KEY_PREFIX + "form", new BeanPropertyBindingResult(form, "form"));
    }
}
