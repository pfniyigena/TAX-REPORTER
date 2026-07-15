package nika.tax.reporter.web.controller.v2;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nika.tax.reporter.postgres.domain.v2.AppUser;
import nika.tax.reporter.postgres.dto.v2.AppUserFormV2;
import nika.tax.reporter.postgres.exception.v2.DuplicateValueException;
import nika.tax.reporter.postgres.exception.v2.InvalidPasswordException;
import nika.tax.reporter.postgres.mapper.v2.AppUserMapperV2;
import nika.tax.reporter.postgres.repository.v2.CustomerRepositoryV2;
import nika.tax.reporter.postgres.service.v2.AppUserService;


@Controller
@RequestMapping("/v2/users")
@RequiredArgsConstructor
@Slf4j
public class UserControllerV2 {

    private final AppUserService appUserService;
    private final CustomerRepositoryV2 customerRepository;

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                        @PageableDefault(size = 25, sort = "username") Pageable pageable,
                        Model model) {
        Page<AppUser> users = appUserService.search(q, pageable);
        model.addAttribute("users", users);
        model.addAttribute("q", q);
        return "v2/users/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        addFormToModel(model, AppUserFormV2.builder().role("ROLE_ANALYST").build());
        model.addAttribute("isEdit", false);
        model.addAttribute("customers", customerRepository.findAll(Sort.by("clientName")));
        return "v2/users/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") AppUserFormV2 form,
                          BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("customers", customerRepository.findAll(Sort.by("clientName")));
            return "v2/users/form";
        }
        try {
            appUserService.create(form);
            redirectAttributes.addFlashAttribute("flashMessage", "User created.");
            return "redirect:/v2/users";
        } catch (DuplicateValueException e) {
            bindingResult.addError(new FieldError("form", "username", e.getMessage()));
        } catch (InvalidPasswordException e) {
            bindingResult.addError(new FieldError("form", "password", e.getMessage()));
        }
        model.addAttribute("isEdit", false);
        model.addAttribute("customers", customerRepository.findAll(Sort.by("clientName")));
        return "v2/users/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable UUID id, Model model) {
    	AppUser entity = appUserService.getOrThrowWithAccessibleCustomers(id);  // was getOrThrow(id)
    	log.info("Editing user with id {} and accessible customers {}", id, entity.getAccessibleCustomers().size());
        addFormToModel(model, AppUserMapperV2.toForm(entity));
        model.addAttribute("isEdit", true);
        model.addAttribute("customers", customerRepository.findAll(Sort.by("clientName")));
        return "v2/users/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable UUID id, @Valid @ModelAttribute("form") AppUserFormV2 form,
                          BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            form.setId(id);
            model.addAttribute("isEdit", true);
            model.addAttribute("customers", customerRepository.findAll(Sort.by("clientName")));
            return "v2/users/form";
        }
        try {
            appUserService.update(id, form);
            redirectAttributes.addFlashAttribute("flashMessage", "User updated.");
            return "redirect:/v2/users";
        } catch (DuplicateValueException e) {
            bindingResult.addError(new FieldError("form", "username", e.getMessage()));
        } catch (InvalidPasswordException e) {
            bindingResult.addError(new FieldError("form", "password", e.getMessage()));
        }
        form.setId(id);
        model.addAttribute("isEdit", true);
        model.addAttribute("customers", customerRepository.findAll(Sort.by("clientName")));
        return "v2/users/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable UUID id, Authentication authentication, RedirectAttributes redirectAttributes) {
        String refusalReason = appUserService.delete(id, authentication.getName());
        redirectAttributes.addFlashAttribute("flashMessage", refusalReason != null ? refusalReason : "User deleted.");
        return "redirect:/v2/users";
    }

    private void addFormToModel(Model model, AppUserFormV2 form) {
        model.addAttribute("form", form);
        model.addAttribute(BindingResult.MODEL_KEY_PREFIX + "form", new BeanPropertyBindingResult(form, "form"));
    }
}

