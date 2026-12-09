package software.tnb.db.postgres.service;

import software.tnb.db.common.account.SQLAccount;
import software.tnb.db.common.service.SQL;
import software.tnb.db.postgres.account.PostgreSQLAccount;

import java.util.Map;

public abstract class PostgreSQL extends SQL {
    protected static final int PORT = 5432;

    @Override
    public String defaultImage() {
        return "registry.redhat.io/rhel10/postgresql-18:latest";
    }

    @Override
    protected Class<? extends SQLAccount> accountClass() {
        return PostgreSQLAccount.class;
    }

    @Override
    public String jdbcConnectionUrl() {
        return String.format("jdbc:postgresql://%s:%d/%s", host(), port(), account().database());
    }

    @Override
    public Map<java.lang.String, java.lang.String> containerEnvironment() {
        // POSTGRESQL_* variables are used by the Red Hat images, POSTGRES_* by the community images, each ignores the other
        return Map.of(
            "POSTGRESQL_DATABASE", account().database(),
            "POSTGRESQL_USER", account().username(),
            "POSTGRESQL_PASSWORD", account().password(),
            "POSTGRES_DB", account().database(),
            "POSTGRES_USER", account().username(),
            "POSTGRES_PASSWORD", account().password()
        );
    }

    /**
     * Check if the configured container image is a community image.
     *
     * @return true if the image is the community one (e.g. postgres:18.1) instead of the Red Hat one (e.g. rhel9/postgresql-13)
     */
    protected boolean isCommunityImage() {
        return !image().contains("redhat");
    }
}
