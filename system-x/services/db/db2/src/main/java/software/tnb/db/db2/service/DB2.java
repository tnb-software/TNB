package software.tnb.db.db2.service;

import software.tnb.db.common.account.SQLAccount;
import software.tnb.db.common.service.SQL;
import software.tnb.db.db2.account.DB2Account;

import java.nio.file.Path;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class DB2 extends SQL {
    protected static final int PORT = 50000;
    // The driver reports the version as SQL<version 2 digits><release 2 digits><modification 1 digit><fixpack>, e.g. SQL120140 for 12.1.4.0
    private static final Pattern PRODUCT_VERSION = Pattern.compile("SQL(\\d{2})(\\d{2})(\\d)(\\d+)?");
    private static final Pattern DRIVER_JAR = Pattern.compile("jcc-(.+)\\.jar");

    @Override
    protected Class<? extends SQLAccount> accountClass() {
        return DB2Account.class;
    }

    @Override
    public String jdbcConnectionUrl() {
        return String.format("jdbc:db2://%s:%d/%s", host(), port(), account().database());
    }

    @Override
    public Map<String, String> containerEnvironment() {
        return Map.of(
            "LICENSE", "accept",
            "DB2INST1_PASSWORD", account().password(),
            "DBNAME", account().database(),
            "PERSISTENT_HOME", "false",
            "ARCHIVE_LOGS", "false",
            "AUTOCONFIG", "false"
        );
    }

    @Override
    protected String parseDatabaseVersion(String productVersion) {
        Matcher m = PRODUCT_VERSION.matcher(productVersion);
        if (m.matches()) {
            return Integer.parseInt(m.group(1)) + "." + Integer.parseInt(m.group(2)) + "." + m.group(3)
                + (m.group(4) != null ? "." + m.group(4) : "");
        }
        return super.parseDatabaseVersion(productVersion);
    }

    /**
     * The driver reports its internal JCC version (e.g. 4.38.7), while the product is versioned after the artifact (e.g. 12.1.5.0),
     * so both are reported.
     */
    @Override
    public String driverVersion() {
        String jccVersion = super.driverVersion();
        String artifactVersion = driverArtifactVersion();
        if (artifactVersion == null) {
            return jccVersion;
        }
        return jccVersion == null ? artifactVersion : artifactVersion + " / JCC " + jccVersion;
    }

    private static String driverArtifactVersion() {
        try {
            String jar = Path.of(com.ibm.db2.jcc.DB2Driver.class.getProtectionDomain().getCodeSource().getLocation().toURI())
                .getFileName().toString();
            Matcher m = DRIVER_JAR.matcher(jar);
            return m.matches() ? m.group(1) : null;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String defaultImage() {
        return "icr.io/db2_community/db2:12.1.4.0";
    }

    @Override
    public int port() {
        return PORT;
    }
}
