package nika.tax.reporter.postgres.mapper.v2;


import nika.tax.reporter.postgres.domain.v2.AppUser;
import nika.tax.reporter.postgres.dto.v2.AppUserFormV2;

public final class AppUserMapperV2 {

    private AppUserMapperV2() {
    }

    /** Password is intentionally left blank on the form — never send a hash (or anything) back to the browser. */
    public static AppUserFormV2 toForm(AppUser entity) {
        return AppUserFormV2.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .fullName(entity.getFullName())
                .role(entity.getRole())
                .enabled(entity.getEnabled())
                .build();
    }

    /** Does not touch password — AppUserService handles hashing/leaving it unchanged. */
    public static void applyToEntity(AppUserFormV2 form, AppUser entity) {
        entity.setUsername(form.getUsername() != null ? form.getUsername().trim() : null);
        entity.setFullName(blankToNull(form.getFullName()));
        entity.setRole(form.getRole());
        entity.setEnabled(form.getEnabled() != null ? form.getEnabled() : Boolean.TRUE);
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
