package nika.tax.reporter.web.controller.v2;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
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
 
import nika.tax.reporter.postgres.domain.CustomerDeposit;
import nika.tax.reporter.postgres.domain.v2.Customer;
import nika.tax.reporter.postgres.dto.v2.CustomerDepositFormV2;
import nika.tax.reporter.postgres.filter.v2.CustomerDepositFilterV2;
import nika.tax.reporter.postgres.mapper.v2.CustomerDepositMapperV2;
import nika.tax.reporter.postgres.repository.v2.CustomerRepositoryV2;
import nika.tax.reporter.postgres.service.v2.CustomerDepositServiceV2;
 

@Controller
@RequestMapping("/v2/deposits")
@RequiredArgsConstructor
public class CustomerDepositControllerV2 {

    private final CustomerDepositServiceV2 customerDepositService;
    private final CustomerRepositoryV2 customerRepository;

    @GetMapping
    public String list(
            @RequestParam Optional<String> q,
            @RequestParam Optional<String> status,
            @RequestParam Optional<LocalDate> dateFrom,
            @RequestParam Optional<LocalDate> dateTo,
            @RequestParam Optional<BigDecimal> minAmount,
            @RequestParam Optional<BigDecimal> maxAmount,
            @RequestParam(name = "customerId", required = false) List<UUID> customerIds,
            @PageableDefault(size = 50, sort = "dateTimeTransaction", direction = Sort.Direction.DESC) Pageable pageable,
            Model model) {

        CustomerDepositFilterV2 filter = buildFilter(q, status, dateFrom, dateTo, minAmount, maxAmount, customerIds);

        Page<CustomerDeposit> deposits = customerDepositService.search(filter, pageable);
        List<Customer> customers = customerRepository.findAll(Sort.by("clientName"));

        boolean hasActiveFilters = filter.getQ() != null && !filter.getQ().isBlank()
                || filter.getStatus() != null && !filter.getStatus().isBlank()
                || filter.getDateFrom() != null
                || filter.getDateTo() != null
                || filter.getMinAmount() != null
                || filter.getMaxAmount() != null
                || filter.getCustomerIds() != null && !filter.getCustomerIds().isEmpty();

        String sortProperty = pageable.getSort().stream()
                .findFirst().map(Sort.Order::getProperty).orElse("dateTimeTransaction");
        String sortDirection = pageable.getSort().stream()
                .findFirst().map(o -> o.getDirection().name().toLowerCase()).orElse("desc");

        model.addAttribute("deposits", deposits);
        model.addAttribute("pageSubtotal", customerDepositService.pageSubtotal(deposits));
        model.addAttribute("filter", filter);
        model.addAttribute("customers", customers);
        model.addAttribute("hasActiveFilters", hasActiveFilters);
        model.addAttribute("sortProperty", sortProperty);
        model.addAttribute("sortDirection", sortDirection);

        return "v2/deposits";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        addFormToModel(model, CustomerDepositFormV2.builder().build());
        model.addAttribute("isEdit", false);
        return "v2/deposit-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") CustomerDepositFormV2 form,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "v2/deposit-form";
        }
        CustomerDeposit saved = customerDepositService.create(form);
        redirectAttributes.addFlashAttribute("flashMessage", "Customer deposit created.");
        return "redirect:/v2/deposits/" + saved.getId();
    }

    @GetMapping("/{id}")
    public String view(@PathVariable UUID id, Model model) {
        model.addAttribute("deposit", customerDepositService.getOrThrow(id));
        return "v2/deposit-view";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable UUID id, Model model) {
        CustomerDeposit entity = customerDepositService.getOrThrow(id);
        addFormToModel(model, CustomerDepositMapperV2.toForm(entity));
        model.addAttribute("isEdit", true);
        return "v2/deposit-form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable UUID id,
                          @Valid @ModelAttribute("form") CustomerDepositFormV2 form,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            form.setId(id);
            model.addAttribute("isEdit", true);
            return "v2/deposit-form";
        }
        customerDepositService.update(id, form);
        redirectAttributes.addFlashAttribute("flashMessage", "Customer deposit updated.");
        return "redirect:/v2/deposits/" + id;
    }

    private void addFormToModel(Model model, CustomerDepositFormV2 form) {
        model.addAttribute("form", form);
        model.addAttribute(BindingResult.MODEL_KEY_PREFIX + "form", new BeanPropertyBindingResult(form, "form"));
    }

    private CustomerDepositFilterV2 buildFilter(
            Optional<String> q, Optional<String> status,
            Optional<LocalDate> dateFrom, Optional<LocalDate> dateTo,
            Optional<BigDecimal> minAmount, Optional<BigDecimal> maxAmount,
            List<UUID> customerIds) {
        return CustomerDepositFilterV2.builder()
                .q(q.orElse(null))
                .status(status.orElse(null))
                .dateFrom(dateFrom.orElse(null))
                .dateTo(dateTo.orElse(null))
                .minAmount(minAmount.orElse(null))
                .maxAmount(maxAmount.orElse(null))
                .customerIds(customerIds != null ? customerIds : List.of())
                .build();
    }
}
